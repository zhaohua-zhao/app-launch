package com.applaunch.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.applaunch.ui.theme.Glass

/**
 * 网格模式应用项：轻描边卡片 + 图标在上，名称在下
 * 单击启动应用，长按弹出快捷菜单
 * @param showName 是否显示应用名称
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppGridItem(
    appName: String,
    packageName: String,
    initialIcon: Drawable?,
    showName: Boolean,
    onLoadIcon: suspend (String) -> Drawable?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    menu: @Composable () -> Unit = {}
) {
    var icon by remember(packageName) { mutableStateOf(initialIcon) }

    LaunchedEffect(packageName) {
        if (icon == null) {
            icon = onLoadIcon(packageName)
        }
    }

    val isDark = isSystemInDarkTheme()
    val cardShape = RoundedCornerShape(16.dp)

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .padding(horizontal = 5.dp, vertical = 5.dp)
                .shadow(elevation = 2.dp, shape = cardShape, ambientColor = Glass.Shadow, spotColor = Glass.Shadow)
                .clip(cardShape)
                .background(Glass.surfaceColor(isDark, 0.9f))
                .border(
                    width = 1.dp,
                    color = Glass.borderColor(isDark),
                    shape = cardShape
                )
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 应用图标
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Glass.surfaceColor(isDark, 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                val currentIcon = icon
                if (currentIcon != null) {
                    val bitmap = remember(currentIcon) { drawableToBitmap(currentIcon) }
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = appName,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(11.dp))
                    )
                }
            }

            // 应用名称（可配置隐藏）
            if (showName) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = appName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
        menu()
    }
}
