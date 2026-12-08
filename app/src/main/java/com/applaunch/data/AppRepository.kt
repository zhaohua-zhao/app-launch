package com.applaunch.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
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
    private val usageStore = AppUsageStore(context)
    private val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager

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

    /** 记录一次从本启动器发起的应用启动，作为未授予使用权限时的降级数据 */
    fun recordLaunch(packageName: String) {
        usageStore.recordLaunch(packageName)
    }

    /** 是否已获得系统「使用情况访问权限」 */
    @Suppress("DEPRECATION")
    fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return false
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    /**
     * 加载近 30 天使用过的应用，并按使用次数降序排列。
     * 优先使用系统使用记录；无权限时使用本地启动记录。
     */
    suspend fun loadRecentApps(installedApps: List<AppInfo>): RecentAppsResult =
        withContext(Dispatchers.IO) {
            val granted = hasUsageAccess()
            val usage: Map<String, Pair<Int, Long>> =
                if (granted) querySystemUsage() else usageStore.getRecentRecords()

            val appsByPackage = installedApps.associateBy { it.packageName }
            val recentApps = usage.mapNotNull { (packageName, stat) ->
                appsByPackage[packageName]?.let { app ->
                    RecentAppInfo(app = app, useCount = stat.first, lastUsed = stat.second)
                }
            }.sortedWith(
                compareByDescending<RecentAppInfo> { it.useCount }
                    .thenByDescending { it.lastUsed }
                    .thenBy { it.app.pinyin }
                    .thenBy { it.app.appName }
            )

            RecentAppsResult(apps = recentApps, usageAccessGranted = granted)
        }

    /**
     * 从系统使用事件中统计近 30 天每个应用进入前台的次数。
     * 次数即“打开次数”，作为使用频率的排序依据。
     */
    @Suppress("DEPRECATION")
    private fun querySystemUsage(): Map<String, Pair<Int, Long>> {
        val manager = usageStatsManager ?: return emptyMap()
        val now = System.currentTimeMillis()
        val start = now - 30L * 24 * 60 * 60 * 1000
        val result = mutableMapOf<String, Pair<Int, Long>>()

        try {
            val events = manager.queryEvents(start, now) ?: return emptyMap()
            val event = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val isLaunch = event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                    (Build.VERSION.SDK_INT < Build.VERSION_CODES.P &&
                        event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND)
                if (!isLaunch) continue

                val packageName = event.packageName ?: continue
                val previous = result[packageName] ?: (0 to 0L)
                result[packageName] =
                    (previous.first + 1) to maxOf(previous.second, event.timeStamp)
            }
        } catch (e: SecurityException) {
            // 权限被撤销时返回空结果，由 UI 提示授权
        }
        return result
    }
}
