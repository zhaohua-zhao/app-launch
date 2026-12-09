package com.applaunch.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.applaunch.data.AppShortcutInfo
import com.applaunch.ui.theme.Glass
import kotlin.math.roundToInt

/**
 * 应用长按快捷菜单。
 *
 * 使用 Popup 而非 DropdownMenu，这样菜单会锚定在调用它的应用项布局上，
 * 出现在被长按的应用附近，而不是固定在窗口左上角。
 * 菜单顶部展示该应用自身的 shortcuts（应用快捷方式），点击可直接跳转。
 *
 * @param expanded 是否显示菜单，由父级根据当前长按的应用判断
 * @param offset 相对应用项左上角的偏移，列表项与网格项可分别调整
 */
@Composable
fun AppActionMenu(
    appName: String,
    packageName: String,
    expanded: Boolean,
    shortcuts: List<AppShortcutInfo>,
    isShortcutsLoading: Boolean,
    onShortcutClick: (AppShortcutInfo) -> Unit,
    onDismiss: () -> Unit,
    onLaunch: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onShare: () -> Unit,
    onCopyPackage: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(8.dp, 8.dp)
) {
    if (!expanded) return

    val density = LocalDensity.current
    val pxOffset = with(density) {
        IntOffset(offset.x.toPx().roundToInt(), offset.y.toPx().roundToInt())
    }

    Popup(
        alignment = Alignment.TopStart,
        offset = pxOffset,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true)
    ) {
        val isDark = isSystemInDarkTheme()
        val menuShape = RoundedCornerShape(20.dp)
        val dividerColor = Glass.dividerColor(isDark)
        Box(
            modifier = modifier
                .width(210.dp)
                .shadow(elevation = 10.dp, shape = menuShape, ambientColor = Glass.Shadow, spotColor = Glass.Shadow)
                .clip(menuShape)
                .background(Glass.surfaceColor(isDark, 1f))
                .border(1.dp, Glass.borderColor(isDark), menuShape)
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                Text(
                    text = appName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
                Divider(color = dividerColor, thickness = 0.5.dp)

                // 应用自身的 shortcuts 区域
                when {
                    isShortcutsLoading -> {
                        DropdownMenuItem(
                            text = {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            },
                            onClick = {},
                            enabled = false
                        )
                    }
                    shortcuts.isNotEmpty() -> {
                        shortcuts.forEach { shortcut ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        shortcut.label,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    val icon = shortcut.icon
                                    if (icon != null) {
                                        val bitmap = remember(shortcut.id) { drawableToBitmap(icon) }
                                        Image(
                                            bitmap = bitmap.asImageBitmap(),
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                },
                                onClick = { onShortcutClick(shortcut) }
                            )
                        }
                        Divider(color = dividerColor, thickness = 0.5.dp)
                    }
                }

                DropdownMenuItem(
                    text = { Text("打开应用", fontSize = 14.sp) },
                    onClick = onLaunch
                )
                DropdownMenuItem(
                    text = { Text("应用信息", fontSize = 14.sp) },
                    onClick = onAppInfo
                )
                DropdownMenuItem(
                    text = { Text("卸载应用", fontSize = 14.sp) },
                    onClick = onUninstall
                )
                Divider(color = dividerColor, thickness = 0.5.dp)
                DropdownMenuItem(
                    text = { Text("分享应用", fontSize = 14.sp) },
                    onClick = onShare
                )
                DropdownMenuItem(
                    text = { Text("复制包名", fontSize = 14.sp) },
                    onClick = onCopyPackage
                )
            }
        }
    }
}
