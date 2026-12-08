package com.applaunch.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * 本地启动记录存储。
 * 当系统使用记录权限未授予时，用本启动器内的点击记录作为近期应用的降级数据源。
 * 仅保留最近 30 天的记录。
 */
class AppUsageStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("app_usage", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_RECORDS = "launch_timestamps"
        private const val RETENTION_DAYS = 30L
        private const val DAY_MS = 24L * 60 * 60 * 1000
    }

    /** 记录一次应用启动 */
    fun recordLaunch(packageName: String) {
        val now = System.currentTimeMillis()
        val cutoff = now - RETENTION_DAYS * DAY_MS
        val root = readRoot()

        val timestamps = root.optJSONArray(packageName) ?: JSONArray()
        val kept = JSONArray()
        for (i in 0 until timestamps.length()) {
            val time = timestamps.optLong(i)
            if (time >= cutoff) kept.put(time)
        }
        kept.put(now)
        root.put(packageName, kept)

        prefs.edit().putString(KEY_RECORDS, root.toString()).apply()
    }

    /**
     * 读取近 30 天的启动记录。
     * @return 包名 -> (启动次数, 最近一次启动时间)
     */
    fun getRecentRecords(): Map<String, Pair<Int, Long>> {
        val now = System.currentTimeMillis()
        val cutoff = now - RETENTION_DAYS * DAY_MS
        val root = readRoot()
        val result = mutableMapOf<String, Pair<Int, Long>>()

        val keys = root.keys()
        while (keys.hasNext()) {
            val packageName = keys.next()
            val timestamps = root.optJSONArray(packageName) ?: continue
            var count = 0
            var lastUsed = 0L
            for (i in 0 until timestamps.length()) {
                val time = timestamps.optLong(i)
                if (time >= cutoff) {
                    count++
                    if (time > lastUsed) lastUsed = time
                }
            }
            if (count > 0) result[packageName] = count to lastUsed
        }
        return result
    }

    private fun readRoot(): JSONObject = try {
        JSONObject(prefs.getString(KEY_RECORDS, null) ?: "{}")
    } catch (e: Exception) {
        JSONObject()
    }
}
