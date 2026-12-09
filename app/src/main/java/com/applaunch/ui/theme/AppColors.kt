package com.applaunch.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * 单个明暗模式下的 4 个强调色值。
 * 彩色仅出现在选中态、色点、指示器、气泡等少数位置，界面其余部分一律走中性体系。
 */
data class AccentColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color
)

/**
 * 三档强调色。中性体系（见 [AppColors]）在三档之间完全共享，
 * 只有这 4 个彩色值随档位变化。
 *
 * 生成规则：
 * - 浅色：onPrimary 用白；primaryContainer = 主色约 12% 混入白；onPrimaryContainer = 同色相深一档。
 * - 深色：onPrimary 用深底 #0E1116；primaryContainer = 主色约 24% 混入 #12161C；
 *   onPrimaryContainer = 主色向白提亮一档。
 */
enum class AccentTone(
    val id: String,
    val label: String,
    val light: AccentColors,
    val dark: AccentColors
) {
    StillWater(
        id = "still_water",
        label = "静水青",
        light = AccentColors(
            primary = Color(0xFF0B6A7C),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFE2EDEF),
            onPrimaryContainer = Color(0xFF084C59)
        ),
        dark = AccentColors(
            primary = Color(0xFF7FB6C6),
            onPrimary = Color(0xFF0E1116),
            primaryContainer = Color(0xFF2C3C45),
            onPrimaryContainer = Color(0xFF9FC8D4)
        )
    ),
    FarMountain(
        id = "far_mountain",
        label = "远山蓝",
        light = AccentColors(
            primary = Color(0xFF3A5A8C),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFE7EBF1),
            onPrimaryContainer = Color(0xFF2B4164)
        ),
        dark = AccentColors(
            primary = Color(0xFF8AA6D6),
            onPrimary = Color(0xFF0E1116),
            primaryContainer = Color(0xFF2F3949),
            onPrimaryContainer = Color(0xFFA7BCE0)
        )
    ),
    Graphite(
        id = "graphite",
        label = "石墨墨",
        light = AccentColors(
            primary = Color(0xFF37414E),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFE7E8EA),
            onPrimaryContainer = Color(0xFF262E38)
        ),
        dark = AccentColors(
            primary = Color(0xFFB8C0CC),
            onPrimary = Color(0xFF0E1116),
            primaryContainer = Color(0xFF3A3F46),
            onPrimaryContainer = Color(0xFFCAD0D9)
        )
    );

    companion object {
        /** 用 getter 读取，规避 enum 常量与 companion 初始化顺序的边界情况 */
        val Default: AccentTone get() = StillWater

        /** 未知 / 空 id 一律回退默认档。用 values() 而非 entries，规避 Kotlin 版本差异。 */
        fun of(id: String?): AccentTone = values().firstOrNull { it.id == id } ?: Default
    }
}

/**
 * 中性体系 + 当前档位的强调色，是全应用配色的权威单一数据源。
 * 浅 / 深各一套中性值，3 档 accent 完全共享同一套中性值，绝不随 accent 变化。
 * 所有文字色在对应底色上均满足 ≥ 4.5:1。
 */
data class AppColors(
    val bgStart: Color,
    val bgMid: Color,
    val bgEnd: Color,
    val card: Color,
    val cardAlt: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val outline: Color,
    val outlineVariant: Color,
    val outlineStrong: Color,
    val tertiary: Color,
    val disabled: Color,
    val accent: AccentColors,
    val isDark: Boolean
)

/** 生成指定明暗模式与强调色档位下的完整配色。 */
fun appColors(dark: Boolean, tone: AccentTone): AppColors = if (dark) {
    AppColors(
        bgStart = Color(0xFF0E1116),
        bgMid = Color(0xFF12161C),
        bgEnd = Color(0xFF161B22),
        card = Color(0xFF1A2029),
        cardAlt = Color(0xFF232A34),
        textPrimary = Color(0xFFE8ECF1),
        textSecondary = Color(0xFFA8B4C2),
        outline = Color(0xFF3A4350),
        outlineVariant = Color(0xFF2A323C),
        outlineStrong = Color(0xFF7A8896),
        tertiary = Color(0xFF9EABB9),
        disabled = Color(0xFF8794A4),
        accent = tone.dark,
        isDark = true
    )
} else {
    AppColors(
        bgStart = Color(0xFFF8F9FB),
        bgMid = Color(0xFFF4F6F8),
        bgEnd = Color(0xFFEFF2F5),
        card = Color(0xFFFFFFFF),
        cardAlt = Color(0xFFF0F2F5),
        textPrimary = Color(0xFF1A2028),
        textSecondary = Color(0xFF4A5563),
        outline = Color(0xFFC9D0D9),
        outlineVariant = Color(0xFFE3E7EC),
        outlineStrong = Color(0xFF8A94A3),
        tertiary = Color(0xFF525E6D),
        disabled = Color(0xFF727F8D),
        accent = tone.light,
        isDark = false
    )
}

/** 新 token 层入口。默认值取浅色 + 默认档，保证未显式提供时也有合法值。 */
val LocalAppColors = staticCompositionLocalOf<AppColors> { appColors(false, AccentTone.Default) }

/** 减少动效开关，P2 才在动效处接入；默认 false。 */
val LocalReduceMotion = staticCompositionLocalOf { false }
