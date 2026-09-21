package com.applaunch.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

/**
 * 应用列表本地缓存
 * 将应用基本信息（包名、名称、拼音）序列化为 JSON 存储，下次启动秒显
 */
class AppCache(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("app_cache", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_APPS = "cached_apps"
    }

    /**
     * 读取缓存的应用列表（不含图标）
     */
    fun loadApps(): List<AppInfoSerializable> {
        val json = prefs.getString(KEY_APPS, null) ?: return emptyList()
        return try {
            val array = JSONArray(json)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                AppInfoSerializable(
                    appName = obj.getString("name"),
                    packageName = obj.getString("pkg"),
                    firstLetter = obj.getString("letter"),
                    pinyin = obj.getString("pinyin")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * 保存应用列表到缓存
     */
    fun saveApps(apps: List<AppInfo>) {
        val array = JSONArray()
        apps.forEach { app ->
            val obj = org.json.JSONObject().apply {
                put("name", app.appName)
                put("pkg", app.packageName)
                put("letter", app.firstLetter)
                put("pinyin", app.pinyin)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_APPS, array.toString()).apply()
    }

    /**
     * 清除缓存
     */
    fun clear() {
        prefs.edit().remove(KEY_APPS).apply()
    }
}
