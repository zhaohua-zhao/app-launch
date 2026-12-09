package com.applaunch.data

import android.content.Context
import android.content.SharedPreferences
import com.applaunch.ui.theme.AccentTone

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
 * 用户设置：显示模式、是否显示应用名称、强调色档等
 */
class AppSettings(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_DISPLAY_MODE = "display_mode"
        private const val KEY_SHOW_NAME = "show_app_name"
        private const val KEY_SHOW_HEADER = "show_section_header"

        /** 2.0 起的新 key */
        const val KEY_ACCENT_ID = "accent_id"
        /** 1.0.x 遗留的 14 套配色 key，只读不回写 */
        const val KEY_LEGACY_PALETTE = "palette_id"
        const val KEY_DYNAMIC_BG = "dynamic_background"

        /** 14 个旧配色 id → 3 档强调色，仅在读取旧 key 时用于换算 */
        internal val LegacyAccent: Map<String, String> = mapOf(
            "deep_sea" to AccentTone.StillWater.id,
            "ocean_trench" to AccentTone.StillWater.id,
            "nordic" to AccentTone.StillWater.id,
            "tropical" to AccentTone.StillWater.id,
            "classic" to AccentTone.StillWater.id,
            "mint" to AccentTone.StillWater.id,
            "forest" to AccentTone.StillWater.id,
            "coral_coast" to AccentTone.FarMountain.id,
            "sakura" to AccentTone.FarMountain.id,
            "sunset" to AccentTone.FarMountain.id,
            "lavender" to AccentTone.FarMountain.id,
            "burgundy" to AccentTone.FarMountain.id,
            "graphite" to AccentTone.Graphite.id,
            "morandi" to AccentTone.Graphite.id
        )
    }

    /**
     * 当前强调色档 id。
     * 读取优先级：新 key → 旧 key 按 [LegacyAccent] 换算 → 默认档。
     * setter 只写新 key，旧 key 保持只读，避免污染旧版本可能读取的数据。
     */
    var accentId: String
        get() = prefs.getString(KEY_ACCENT_ID, null)
            ?: prefs.getString(KEY_LEGACY_PALETTE, null)?.let { LegacyAccent[it] }
            ?: AccentTone.Default.id
        set(value) = prefs.edit().putString(KEY_ACCENT_ID, value).apply()

    /** 兼容别名，防止遗漏的旧调用点编译失败；请统一改用 [accentId] */
    @Deprecated("改用 accentId", ReplaceWith("accentId"))
    var paletteId: String
        get() = accentId
        set(value) { accentId = value }

    /**
     * 动态背景开关。P0 只做持久化存储，不接任何 UI（P2 才接入）。
     */
    var dynamicBackground: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC_BG, false)
        set(value) = prefs.edit().putBoolean(KEY_DYNAMIC_BG, value).apply()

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
