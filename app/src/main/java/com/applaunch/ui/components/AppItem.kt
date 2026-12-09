package com.applaunch.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.applaunch.ui.theme.Glass

/**
 * 应用列表项：轻描边卡片 + 图标 + 应用名称
 * 单击启动应用，长按弹出快捷菜单
 * 图标异步加载，首次显示占位符，加载完成后更新
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppItem(
    appName: String,
    packageName: String,
    initialIcon: Drawable?,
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
    val cardShape = RoundedCornerShape(14.dp)

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 3.dp)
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
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            // 应用图标
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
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
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // 应用名称
            Text(
                text = appName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        menu()
    }
}
