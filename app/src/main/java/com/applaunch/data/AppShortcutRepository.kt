package com.applaunch.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.content.res.XmlResourceParser
import android.graphics.drawable.Drawable
import android.os.Process
import kotlinx.coroutines.Dispatchers
import org.xmlpull.v1.XmlPullParser
import kotlinx.coroutines.withContext

/**
 * 应用快捷方式仓库：读取每个应用自身提供的 shortcuts。
 *
 * 数据来源优先级：
 * 1. LauncherApps.getShortcuts —— 仅当本应用是默认桌面时可用，可拿到动态/固定 shortcut；
 * 2. manifest 静态 shortcuts —— 解析 launcher Activity 的 `android.app.shortcuts` xml 资源，
 *    无需桌面权限，覆盖大多数应用自带的静态快捷方式。
 */
class AppShortcutRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager
    private val launcherApps: LauncherApps? =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps

    /** 是否具备读取系统 shortcut 信息的权限（即本应用为默认桌面/语音服务） */
    fun hasShortcutHostPermission(): Boolean = try {
        launcherApps?.hasShortcutHostPermission() == true
    } catch (e: Exception) {
        false
    }

    /**
     * 加载指定应用的 shortcuts，按 系统 API → manifest 静态 顺序，结果去重。
     */
    suspend fun loadShortcuts(packageName: String): List<AppShortcutInfo> =
        withContext(Dispatchers.IO) {
            val result = mutableListOf<AppShortcutInfo>()
            loadFromLauncherApps(packageName)?.let { result.addAll(it) }
            val existingIds = result.map { it.id }.toSet()
            loadFromManifest(packageName)
                .filterNot { it.id in existingIds }
                .let { result.addAll(it) }
            result
        }

    /** 通过 LauncherApps 读取（需要桌面权限，含动态/固定 shortcut） */
    private fun loadFromLauncherApps(packageName: String): List<AppShortcutInfo>? {
        val apps = launcherApps ?: return null
        if (!hasShortcutHostPermission()) return null
        return try {
            val query = LauncherApps.ShortcutQuery()
                .setPackage(packageName)
                .setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST
                )
            val shortcuts = apps.getShortcuts(query, Process.myUserHandle()) ?: return null
            shortcuts.filter { it.isEnabled }.mapNotNull { shortcut ->
                val label = (shortcut.shortLabel ?: shortcut.longLabel ?: "") .toString()
                if (label.isEmpty()) return@mapNotNull null
                val icon = try {
                    apps.getShortcutIconDrawable(shortcut, 0)
                } catch (e: Exception) {
                    null
                }
                val intent = try {
                    shortcut.intent ?: shortcut.intents?.firstOrNull()
                } catch (e: Exception) {
                    null
                }
                AppShortcutInfo(
                    id = shortcut.id,
                    label = label,
                    icon = icon,
                    packageName = packageName,
                    intent = intent,
                    fromLauncherApps = true
                )
            }
        } catch (e: Exception) {
            null
        }
    }

    /** 解析 manifest 中声明的静态 shortcuts */
    private fun loadFromManifest(packageName: String): List<AppShortcutInfo> {
        val activityInfo = try {
            pm.getActivityInfo(
                ComponentName(packageName, resolveLauncherActivity(packageName) ?: return emptyList()),
                PackageManager.GET_META_DATA
            )
        } catch (e: Exception) {
            return emptyList()
        }
        val resId = activityInfo.metaData?.getInt(META_SHORTCUTS) ?: return emptyList()
        if (resId == 0) return emptyList()

        return try {
            val parser = pm.getXml(packageName, resId, activityInfo.applicationInfo) ?: return emptyList()
            val result = mutableListOf<AppShortcutInfo>()
            val ns = "http://schemas.android.com/apk/res/android"

            try {
                var event = parser.eventType
                while (event != XmlPullParser.END_DOCUMENT) {
                    if (event == XmlPullParser.START_TAG && parser.name == TAG_SHORTCUT) {
                        val enabled = parser.getAttributeBooleanValue(ns, ATTR_ENABLED, true)
                        if (enabled) {
                            parseShortcut(parser, ns, packageName, activityInfo)?.let { result.add(it) }
                        }
                    }
                    event = parser.next()
                }
            } finally {
                parser.close()
            }
            result
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** 解析单个 <shortcut> 节点，返回 null 表示无有效标签 */
    private fun parseShortcut(
        parser: XmlResourceParser,
        ns: String,
        packageName: String,
        activityInfo: ActivityInfo
    ): AppShortcutInfo? {
        val id = parser.getAttributeValue(ns, ATTR_ID) ?: return null
        val label = resolveText(parser, ns, ATTR_SHORT_LABEL, packageName, activityInfo)
            .ifEmpty { resolveText(parser, ns, ATTR_LONG_LABEL, packageName, activityInfo) }
            .ifEmpty { id }
        val iconRes = parser.getAttributeResourceValue(ns, ATTR_ICON, 0)
        val icon: Drawable? = if (iconRes != 0) {
            try {
                pm.getDrawable(packageName, iconRes, activityInfo.applicationInfo)?.constantState?.newDrawable()
            } catch (e: Exception) {
                null
            }
        } else null

        var intent: Intent? = null
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == TAG_INTENT) {
                intent = parseIntent(parser, ns, packageName)
                break
            }
            if (event == XmlPullParser.END_TAG && parser.name == TAG_SHORTCUT) break
            event = parser.next()
        }

        return AppShortcutInfo(
            id = id,
            label = label,
            icon = icon,
            packageName = packageName,
            intent = intent
        )
    }

    /** 解析 <intent> 节点为 Intent */
    private fun parseIntent(parser: XmlResourceParser, ns: String, packageName: String): Intent? {
        val action = parser.getAttributeValue(ns, ATTR_ACTION)
        val targetPackage = parser.getAttributeValue(ns, ATTR_TARGET_PACKAGE) ?: packageName
        val targetClass = parser.getAttributeValue(ns, ATTR_TARGET_CLASS)
        val data = parser.getAttributeValue(ns, ATTR_DATA)
        val type = parser.getAttributeValue(ns, ATTR_TYPE)
        val flagsStr = parser.getAttributeValue(ns, ATTR_FLAGS)

        if (action.isNullOrEmpty() && targetClass.isNullOrEmpty()) return null

        val intent = Intent()
        action?.let { intent.action = it }
        if (!targetClass.isNullOrEmpty()) {
            val cls = if (targetClass.startsWith(".")) targetPackage + targetClass else targetClass
            intent.component = ComponentName(targetPackage, cls)
        } else {
            intent.setPackage(targetPackage)
        }
        data?.let { intent.data = android.net.Uri.parse(it) }
        type?.let { intent.type = it }
        if (!flagsStr.isNullOrEmpty()) {
            try {
                intent.flags = java.lang.Integer.decode(flagsStr)
            } catch (e: Exception) {
                // 忽略非法 flags
            }
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return intent
    }

    /** 读取字符串属性：优先资源引用，其次字面量 */
    private fun resolveText(
        parser: XmlResourceParser,
        ns: String,
        attr: String,
        packageName: String,
        activityInfo: ActivityInfo
    ): String {
        val resId = parser.getAttributeResourceValue(ns, attr, 0)
        if (resId != 0) {
            try {
                return pm.getText(packageName, resId, activityInfo.applicationInfo)?.toString() ?: ""
            } catch (e: Exception) {
                // 资源不可读时退回字面量
            }
        }
        return parser.getAttributeValue(ns, attr) ?: ""
    }

    /** 取应用 launcher Activity 类名 */
    private fun resolveLauncherActivity(packageName: String): String? {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val infos = try {
            pm.queryIntentActivities(intent, 0)
        } catch (e: Exception) {
            return null
        }
        return infos.firstOrNull { it.activityInfo.packageName == packageName }
            ?.activityInfo?.name
    }

    /**
     * 启动快捷方式。
     * 优先用解析出的 Intent；系统 shortcut 无 Intent 时（非桌面权限下常见）用包名 + id 通过 LauncherApps 启动。
     */
    fun launchShortcut(shortcut: AppShortcutInfo): Boolean {
        shortcut.intent?.let { intent ->
            try {
                context.startActivity(intent)
                return true
            } catch (e: Exception) {
                // Intent 启动失败，继续尝试系统方式
            }
        }
        if (shortcut.fromLauncherApps && launcherApps != null && hasShortcutHostPermission()) {
            return try {
                launcherApps.startShortcut(
                    shortcut.packageName,
                    shortcut.id,
                    null,
                    null,
                    Process.myUserHandle()
                )
                true
            } catch (e: Exception) {
                false
            }
        }
        return false
    }

    private companion object {
        const val META_SHORTCUTS = "android.app.shortcuts"
        const val TAG_SHORTCUT = "shortcut"
        const val TAG_INTENT = "intent"
        const val ATTR_ID = "shortcutId"
        const val ATTR_ENABLED = "enabled"
        const val ATTR_SHORT_LABEL = "shortcutShortLabel"
        const val ATTR_LONG_LABEL = "shortcutLongLabel"
        const val ATTR_ICON = "icon"
        const val ATTR_ACTION = "action"
        const val ATTR_TARGET_PACKAGE = "targetPackage"
        const val ATTR_TARGET_CLASS = "targetClass"
        const val ATTR_DATA = "data"
        const val ATTR_TYPE = "type"
        const val ATTR_FLAGS = "flags"
    }
}
