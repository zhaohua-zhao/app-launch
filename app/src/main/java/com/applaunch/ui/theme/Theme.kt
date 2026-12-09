package com.applaunch.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

/**
 * 应用主题：Material3 浅色/深色自适应。
 * @param palette 当前选中的海洋配色方案，由用户设置项决定
 */
@Composable
fun AppLauncherTheme(
    palette: OceanPalette = OceanPalettes.all.first(),
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) palette.dark else palette.light

    // surfaceTint 置透明，避免 Material3 弹层被主色染上一层薄雾，保持配色干净
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            primaryContainer = colors.primaryContainer,
            onPrimaryContainer = colors.onPrimaryContainer,
            secondary = colors.primary,
            onSecondary = colors.onPrimary,
            background = colors.bgMid,
            onBackground = colors.textPrimary,
            surface = colors.card,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.cardAlt,
            onSurfaceVariant = colors.textSecondary,
            surfaceTint = Color.Transparent,
            outline = colors.outline,
            outlineVariant = colors.outlineVariant
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            primaryContainer = colors.primaryContainer,
            onPrimaryContainer = colors.onPrimaryContainer,
            secondary = colors.primary,
            onSecondary = colors.onPrimary,
            background = colors.bgMid,
            onBackground = colors.textPrimary,
            surface = colors.card,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.cardAlt,
            onSurfaceVariant = colors.textSecondary,
            surfaceTint = Color.Transparent,
            outline = colors.outline,
            outlineVariant = colors.outlineVariant
        )
    }

    CompositionLocalProvider(
        LocalOceanPalette provides palette,
        LocalPaletteColors provides colors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
