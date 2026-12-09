package com.applaunch.data

import android.content.Context
import android.content.SharedPreferences

/**
 * 应用列表显示模式
 */
enum class DisplayMode {
    /** 列表模式：一行一个应用 */
    LIST,

    /** 网格模式：一行多个图标，名称在图标下方 */
    GRID
}

/**
 * 用户设置：显示模式、是否显示应用名称等
 */
class AppSettings(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_DISPLAY_MODE = "display_mode"
        private const val KEY_SHOW_NAME = "show_app_name"
        private const val KEY_SHOW_HEADER = "show_section_header"
        private const val KEY_PALETTE_ID = "palette_id"
    }

    /**
     * 当前海洋配色方案 ID，默认「深海沉静」
     */
    var paletteId: String
        get() = prefs.getString(KEY_PALETTE_ID, "deep_sea") ?: "deep_sea"
        set(value) = prefs.edit().putString(KEY_PALETTE_ID, value).apply()

    /**
     * 当前显示模式，默认列表模式
     */
    var displayMode: DisplayMode
        get() = try {
            DisplayMode.valueOf(prefs.getString(KEY_DISPLAY_MODE, DisplayMode.LIST.name)!!)
        } catch (e: Exception) {
            DisplayMode.LIST
        }
        set(value) = prefs.edit().putString(KEY_DISPLAY_MODE, value.name).apply()

    /**
     * 网格模式下是否在图标下方显示应用名称，默认显示
     */
    var showAppName: Boolean
        get() = prefs.getBoolean(KEY_SHOW_NAME, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_NAME, value).apply()

    /**
     * 是否在列表中显示字母分组行（横向分割条），默认显示
     */
    var showSectionHeader: Boolean
        get() = prefs.getBoolean(KEY_SHOW_HEADER, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_HEADER, value).apply()
}
