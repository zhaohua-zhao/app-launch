package com.applaunch.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.applaunch.util.rememberReduceMotion

/**
 * 应用主题：Material3 浅色/深色自适应。
 * 签名与 1.0.x 保持一致，MainActivity 调用点无需改动。
 * @param palette 当前选中的强调色档，由用户设置项决定
 */
@Composable
fun AppLauncherTheme(
    palette: OceanPalette = OceanPalettes.all.first(),
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // 权威 token 层：中性体系 + 当前档位的 4 个强调色
    val app = appColors(darkTheme, AccentTone.of(palette.id))
    // 兼容旧组件（Glass / OceanDecorations / 各页面）的 PaletteColors，与 app 同源
    val colors = app.toPaletteColors()
    // 只读取系统开关并挂到 CompositionLocal，P2 才在动效处真正接入
    val reduceMotion = rememberReduceMotion()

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
        LocalPaletteColors provides colors,
        LocalAppColors provides app,
        LocalReduceMotion provides reduceMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
