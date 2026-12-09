package com.applaunch.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.invisibleToUser
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.applaunch.ui.theme.AppShapes
import com.applaunch.ui.theme.AppTypography
import com.applaunch.ui.theme.LocalAppColors

/**
 * 字母检索气泡：88dp 方形、28dp 圆角、内容区几何中心。
 * 显隐完全由外部按压状态派生，组件内部无任何 delay / 定时器 / 无限动画。
 * 纯视觉提示，对无障碍服务隐藏（invisibleToUser）。
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LetterBubble(
    letter: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Box(
        modifier = modifier
            .size(88.dp)
            .background(colors.accent.primary, RoundedCornerShape(AppShapes.panel))
            .semantics { invisibleToUser() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            style = AppTypography.display,
            color = colors.accent.onPrimary
        )
    }
}
