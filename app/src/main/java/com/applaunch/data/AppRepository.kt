package com.applaunch.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.applaunch.util.PinyinUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 应用仓库：负责异步读取本机已安装应用并按拼音排序
 */
class AppRepository(private val context: Context) {

    /**
     * 异步获取所有已安装应用（包含第三方 + 系统应用）
     * @return 按拼音首字母 A-Z 排序后的应用列表，非字母非汉字归入 # 分组
     */
    suspend fun loadInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = android.content.Intent(android.content.Intent.ACTION_MAIN, null)
            .addCategory(android.content.Intent.CATEGORY_LAUNCHER)

        // 通过 LAUNCHER 类别查询所有可启动应用
        val resolveInfos = pm.queryIntentActivities(intent, 0)

        val appList = mutableListOf<AppInfo>()
        val seenPackages = mutableSetOf<String>()

        for (resolveInfo in resolveInfos) {
            val activityInfo = resolveInfo.activityInfo ?: continue
            val packageName = activityInfo.packageName
            // 去重：同一包名只取一个启动入口
            if (packageName in seenPackages) continue
            seenPackages.add(packageName)

            try {
                val appName = resolveInfo.loadLabel(pm).toString().ifEmpty { packageName }
                val icon = resolveInfo.loadIcon(pm)
                val pinyin = PinyinUtil.toPinyin(appName)
                val firstLetter = PinyinUtil.getFirstLetter(pinyin)
                appList.add(
                    AppInfo(
                        appName = appName,
                        packageName = packageName,
                        icon = icon,
                        firstLetter = firstLetter,
                        pinyin = pinyin
                    )
                )
            } catch (e: Exception) {
                // 单个应用解析失败跳过，不影响整体列表
                continue
            }
        }

        // 排序：先按首字母分组（# 在最后），再按完整拼音排序
        appList.sortedWith(compareBy<AppInfo> {
            if (it.firstLetter == "#") 1 else 0
        }.thenBy { it.firstLetter }.thenBy { it.pinyin }.thenBy { it.appName })
    }

    /**
     * 通过包名启动应用
     */
    fun launchApp(packageName: String): Boolean {
        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                context.startActivity(launchIntent)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}
