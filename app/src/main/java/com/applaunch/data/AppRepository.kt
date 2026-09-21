package com.applaunch.data

import android.content.Context
import android.content.Intent
import com.applaunch.util.PinyinUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 应用仓库：负责异步读取本机已安装应用并按拼音排序
 * 采用「缓存优先 + 后台刷新」策略，启动时秒显缓存列表
 */
class AppRepository(private val context: Context) {

    private val cache = AppCache(context)
    private val pm = context.packageManager

    /**
     * 读取缓存的应用列表（快速，不含图标）
     */
    suspend fun loadCachedApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        cache.loadApps().map { it.toAppInfo(icon = null) }
    }

    /**
     * 从系统重新扫描已安装应用，返回最新列表并更新缓存
     */
    suspend fun loadInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN, null)
            .addCategory(Intent.CATEGORY_LAUNCHER)

        val resolveInfos = pm.queryIntentActivities(intent, 0)
        val appList = mutableListOf<AppInfo>()
        val seenPackages = mutableSetOf<String>()

        for (resolveInfo in resolveInfos) {
            val activityInfo = resolveInfo.activityInfo ?: continue
            val packageName = activityInfo.packageName
            if (packageName in seenPackages) continue
            seenPackages.add(packageName)

            try {
                val appName = resolveInfo.loadLabel(pm).toString().ifEmpty { packageName }
                val pinyin = PinyinUtil.toPinyin(appName)
                val firstLetter = PinyinUtil.getFirstLetter(pinyin)
                appList.add(
                    AppInfo(
                        appName = appName,
                        packageName = packageName,
                        icon = null, // 图标异步加载，先不阻塞
                        firstLetter = firstLetter,
                        pinyin = pinyin
                    )
                )
            } catch (e: Exception) {
                continue
            }
        }

        // 排序
        val sorted = appList.sortedWith(compareBy<AppInfo> {
            if (it.firstLetter == "#") 1 else 0
        }.thenBy { it.firstLetter }.thenBy { it.pinyin }.thenBy { it.appName })

        // 更新缓存
        cache.saveApps(sorted)
        sorted
    }

    /**
     * 异步加载单个应用图标
     */
    suspend fun loadIcon(packageName: String): android.graphics.drawable.Drawable? =
        withContext(Dispatchers.IO) {
            try {
                pm.getApplicationIcon(packageName)
            } catch (e: Exception) {
                null
            }
        }

    /**
     * 通过包名启动应用
     */
    fun launchApp(packageName: String): Boolean {
        return try {
            val launchIntent = pm.getLaunchIntentForPackage(packageName)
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
