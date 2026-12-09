package com.applaunch.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * 单个明暗模式下的完整配色。
 * 字段名与数量与 1.0.x 完全一致，供 Glass.kt / OceanDecorations.kt / Theme.kt 等旧组件继续消费。
 * 色值不再硬编码，统一由 [AppColors] / [AccentTone] 派生。
 */
data class PaletteColors(
    val bgStart: Color,
    val bgMid: Color,
    val bgEnd: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val card: Color,
    val cardAlt: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val outline: Color,
    val outlineVariant: Color
)

/** 一套可切换的强调色档（含浅色与深色两套），category 保留以兼容旧调用点 */
data class OceanPalette(
    val id: String,
    val name: String,
    val light: PaletteColors,
    val dark: PaletteColors,
    val category: String = "强调色"
)

/**
 * 由权威 token 层 [AppColors] 派生出兼容旧组件的 [PaletteColors]。
 * 中性字段取自 app，4 个 accent 字段取自 app.accent；不重复硬编码色值。
 * 声明为 internal 以便 Theme.kt 复用同一份数据，保证新旧两套 Local 完全一致。
 * 用扩展函数而非与 data class 同名的伪构造函数，规避重载解析上的不确定性。
 */
internal fun AppColors.toPaletteColors(): PaletteColors = PaletteColors(
    bgStart = bgStart,
    bgMid = bgMid,
    bgEnd = bgEnd,
    primary = accent.primary,
    onPrimary = accent.onPrimary,
    primaryContainer = accent.primaryContainer,
    onPrimaryContainer = accent.onPrimaryContainer,
    card = card,
    cardAlt = cardAlt,
    textPrimary = textPrimary,
    textSecondary = textSecondary,
    outline = outline,
    outlineVariant = outlineVariant
)

/**
 * 内置强调色档库：1 套中性体系 + 3 档 accent。
 * 3 套的中性字段完全相同，只有 4 个 accent 字段不同。
 */
object OceanPalettes {

    const val DEFAULT_ID = "still_water"

    /** 由 AccentTone 生成一套浅 / 深配色 */
    private fun fromTone(tone: AccentTone): OceanPalette = OceanPalette(
        id = tone.id,
        name = tone.label,
        light = appColors(dark = false, tone = tone).toPaletteColors(),
        dark = appColors(dark = true, tone = tone).toPaletteColors()
    )

    /** 3 档，顺序即设置子菜单顺序 */
    val all: List<OceanPalette> = AccentTone.values().map { fromTone(it) }

    /** 兼容旧调用点：不再按系列分组，统一返回单组 */
    val grouped: List<Pair<String, List<OceanPalette>>> = listOf("强调色" to all)

    /** 未知 id 回退默认档 */
    fun byId(id: String): OceanPalette = all.firstOrNull { it.id == id } ?: all.first()
}

/** 当前选中的强调色档 */
val LocalOceanPalette = compositionLocalOf<OceanPalette> { OceanPalettes.all.first() }

/** 当前明暗模式下的具体配色 */
val LocalPaletteColors = compositionLocalOf<PaletteColors> { OceanPalettes.all.first().light }
