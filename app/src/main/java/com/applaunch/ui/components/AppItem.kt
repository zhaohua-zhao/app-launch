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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.applaunch.ui.theme.AppMotion
import com.applaunch.ui.theme.AppShapes
import com.applaunch.ui.theme.LocalAppColors
import com.applaunch.ui.theme.LocalReduceMotion

/**
 * 应用列表项：扁平描边卡片 + 统一 AppIcon + 应用名称。
 * 单击启动应用，长按弹出快捷菜单；参数签名与 1.0.x 完全一致，调用点零改动。
 *
 * P2：按压时 0.98 缩放 + 主色 8% 瞬时叠色；减少动效时只保留叠色、不缩放。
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
    val colors = LocalAppColors.current
    val cardShape = RoundedCornerShape(AppShapes.medium)

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduce = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduce) 0.98f else 1f,
        animationSpec = tween(if (reduce) AppMotion.Instant else AppMotion.Fast),
        label = "pressScale"
    )

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 3.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .heightIn(min = 64.dp)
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
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            AppIcon(
                appName = appName,
                packageName = packageName,
                initialIcon = initialIcon,
                onLoadIcon = onLoadIcon,
                size = 40.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = appName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        menu()
    }
}
