package com.applaunch.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp

/**
 * 统一应用图标：把原来散落在列表卡片 / 网格卡片里的
 * 「LaunchedEffect + onLoadIcon + drawableToBitmap + Image」抽到一处。
 *
 * 支持三档尺寸：40dp（列表卡片）/ 48dp（网格卡片）/ 20dp（紧凑位）。
 * squircle 用 RoundedCornerShape(percent = 24)，零第三方依赖。
 * 图标不设置 contentDescription：应用名已由卡片上的 Text 提供，避免读屏重复播报。
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun AppIcon(
    appName: String,
    packageName: String,
    initialIcon: Drawable?,
    onLoadIcon: suspend (String) -> Drawable?,
    size: Dp,
    modifier: Modifier = Modifier
) {
    var icon by remember(packageName) { mutableStateOf(initialIcon) }

    LaunchedEffect(packageName) {
        if (icon == null) {
            icon = onLoadIcon(packageName)
        }
    }

    val shape = RoundedCornerShape(percent = 24)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape),
        contentAlignment = Alignment.Center
    ) {
        val currentIcon = icon
        if (currentIcon != null) {
            val bitmap = remember(currentIcon) { drawableToBitmap(currentIcon) }
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.size(size)
            )
        }
    }
}
