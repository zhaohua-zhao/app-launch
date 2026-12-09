package com.applaunch.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.applaunch.data.AppShortcutInfo
import com.applaunch.ui.theme.AppShapes
import com.applaunch.ui.theme.LocalAppColors
import kotlin.math.roundToInt

/**
 * 应用长按快捷菜单。
 *
 * 使用 Popup 而非 DropdownMenu，这样菜单会锚定在调用它的应用项布局上，
 * 出现在被长按的应用附近，而不是固定在窗口左上角。
 * 菜单顶部展示该应用自身的 shortcuts（应用快捷方式），点击可直接跳转。
 *
 * P2：216dp 宽、深色零阴影、颜色统一读 LocalAppColors；
 * shortcuts 加载态改为两行静态骨架，空态补一条禁用项，菜单项统一 minHeight 48dp。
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
        val colors = LocalAppColors.current
        val menuShape = RoundedCornerShape(AppShapes.extraLarge)
        val itemShape = RoundedCornerShape(AppShapes.small)
        // 深色完全不画 shadow：直接不挂 shadow modifier，而不是 elevation = 0
        val shadowModifier = if (colors.isDark) {
            Modifier
        } else {
            Modifier.shadow(elevation = 6.dp, shape = menuShape)
        }
        val itemHeight = Modifier.heightIn(min = 48.dp)

        Box(
            modifier = modifier
                .width(216.dp)
                .then(shadowModifier)
                .clip(menuShape)
                .background(colors.card)
                .border(1.dp, colors.outlineVariant, menuShape)
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                Text(
                    text = appName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.accent.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .semantics { heading() }
                )
                Divider(color = colors.outlineVariant, thickness = 0.5.dp)

                // 应用自身的 shortcuts 区域
                when {
                    isShortcutsLoading -> {
                        // 两行静态骨架：cardAlt 填充、small 圆角、固定高度、无 shimmer / 无动画
                        repeat(2) {
                            DropdownMenuItem(
                                text = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(14.dp)
                                            .clip(itemShape)
                                            .background(colors.cardAlt)
                                    )
                                },
                                onClick = {},
                                enabled = false,
                                modifier = itemHeight
                            )
                        }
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
                                onClick = { onShortcutClick(shortcut) },
                                modifier = itemHeight
                            )
                        }
                        Divider(color = colors.outlineVariant, thickness = 0.5.dp)
                    }
                    else -> {
                        // 加载完成但无 shortcuts：显示禁用占位，区域不再凭空消失
                        DropdownMenuItem(
                            text = { Text("无快捷操作", fontSize = 14.sp) },
                            onClick = {},
                            enabled = false,
                            modifier = itemHeight
                        )
                        Divider(color = colors.outlineVariant, thickness = 0.5.dp)
                    }
                }

                DropdownMenuItem(
                    text = { Text("打开应用", fontSize = 14.sp) },
                    onClick = onLaunch,
                    modifier = itemHeight
                )
                DropdownMenuItem(
                    text = { Text("应用信息", fontSize = 14.sp) },
                    onClick = onAppInfo,
                    modifier = itemHeight
                )
                DropdownMenuItem(
                    text = { Text("卸载应用", fontSize = 14.sp) },
                    onClick = onUninstall,
                    modifier = itemHeight
                )
                Divider(color = colors.outlineVariant, thickness = 0.5.dp)
                DropdownMenuItem(
                    text = { Text("分享应用", fontSize = 14.sp) },
                    onClick = onShare,
                    modifier = itemHeight
                )
                DropdownMenuItem(
                    text = { Text("复制包名", fontSize = 14.sp) },
                    onClick = onCopyPackage,
                    modifier = itemHeight
                )
            }
        }
    }
}
