package com.applaunch.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.applaunch.ui.AppLauncherLayout
import com.applaunch.ui.theme.AppMotion
import com.applaunch.ui.theme.AppShapes
import com.applaunch.ui.theme.LocalAppColors
import com.applaunch.ui.theme.LocalReduceMotion

/**
 * 网格模式应用项：扁平描边卡片 + 统一 AppIcon（图标在上，名称在下）。
 * 单击启动应用，长按弹出快捷菜单；参数签名与 1.0.x 完全一致。
 *
 * P2：按压时 0.98 缩放 + 主色 8% 瞬时叠色；减少动效时只保留叠色、不缩放。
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
    val colors = LocalAppColors.current
    val cardShape = RoundedCornerShape(AppShapes.large)

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduce = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduce) 0.98f else 1f,
        animationSpec = tween(if (reduce) AppMotion.Instant else AppMotion.Fast),
        label = "pressScale"
    )

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .widthIn(min = AppLauncherLayout.minCell)
                .heightIn(min = if (showName) 88.dp else 72.dp)
                .padding(horizontal = 5.dp, vertical = 5.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(cardShape)
                .background(colors.card)
                .background(
                    if (pressed) colors.accent.primary.copy(alpha = 0.08f)
                    else Color.Transparent
                )
                .border(width = 1.dp, color = colors.outlineVariant, shape = cardShape)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClickLabel = "打开",
                    onLongClickLabel = "显示操作菜单",
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .semantics { contentDescription = appName }
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppIcon(
                appName = appName,
                packageName = packageName,
                initialIcon = initialIcon,
                onLoadIcon = onLoadIcon,
                size = 48.dp
            )

            if (showName) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = appName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
        menu()
    }
}
