package com.applaunch.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.sin

/**
 * 海洋元素背景装饰：仅一条静态底部曲线。
 *
 * P2 起彻底静态化：删除了无限循环的海浪 / 上升气泡 / 水下光束 / 游动小鱼，
 * 无循环动画、无定时器、无重组重启动画。
 * 颜色只从当前强调色派生且 alpha ≤ 0.05，纯装饰、不拦截点击，
 * 置于渐变背景之上、应用内容之下。
 */
@Composable
fun OceanDecorations(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    // 强调色派生的极淡曲线；浅深都保持极低对比，不干扰前景文字
    val accent = LocalAppColors.current.accent.primary
    val curveColor = accent.copy(alpha = if (isDark) 0.05f else 0.04f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val baseY = h * 0.92f
        val amplitude = 14f
        val waveLength = (w * 0.55f).coerceAtLeast(1f)

        val path = Path().apply {
            moveTo(0f, baseY)
            var x = 0f
            while (x <= w + 12f) {
                val y = baseY + amplitude * sin((x / waveLength).toDouble() * 2.0 * PI).toFloat()
                lineTo(x, y)
                x += 12f
            }
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path, curveColor)
    }
}
