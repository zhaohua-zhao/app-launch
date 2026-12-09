package com.applaunch.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * 卡片与背景样式。所有颜色取自当前选中的海洋配色方案（CompositionLocal），
 * 切换配色后全界面自动生效。
 */
object Glass {

    /** 当前明暗模式下的背景渐变 brush */
    @Composable
    fun backgroundBrush(isDark: Boolean): Brush {
        val colors = LocalPaletteColors.current
        return Brush.linearGradient(listOf(colors.bgStart, colors.bgMid, colors.bgEnd))
    }

    /**
     * 实色卡片。level >= 0.8 用主卡片色，否则用次级（图标托底/分组）色。
     * 浅色模式主卡片保留极轻透光，让背景渐变与海洋装饰不被完全挡住。
     */
    @Composable
    fun surfaceColor(isDark: Boolean, level: Float): Color {
        val colors = LocalPaletteColors.current
        val base = if (level >= 0.8f) colors.card else colors.cardAlt
        return if (level >= 0.8f && !isDark) base.copy(alpha = 0.95f) else base
    }

    /** 细描边：取自当前配色的 outlineVariant，深色模式适当降低强度 */
    @Composable
    fun borderColor(isDark: Boolean): Color {
        val colors = LocalPaletteColors.current
        return colors.outlineVariant.copy(alpha = if (isDark) 0.55f else 0.75f)
    }

    /** 菜单与弹层内的分割线 */
    @Composable
    fun dividerColor(isDark: Boolean): Color {
        val colors = LocalPaletteColors.current
        return colors.outlineVariant.copy(alpha = if (isDark) 0.5f else 0.7f)
    }

    /** 选中态底色：比实心主色柔和，文字用 onPrimaryContainer 保证对比度 */
    @Composable
    fun selectedContainer(): Color = LocalPaletteColors.current.primaryContainer

    /** 柔和中性阴影：各处统一降低 elevation，消除列表厚重感 */
    val Shadow = Color(0x1A000000)
}
