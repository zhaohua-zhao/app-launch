package com.applaunch.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.sin

/**
 * 海洋元素背景装饰：底部海浪、上升气泡、水下光束与游动小鱼剪影。
 * 纯装饰层，不拦截点击；应置于渐变背景之上、应用内容之下。
 */
@Composable
fun OceanDecorations(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "oceanDecor")

    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val bubblePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubblePhase"
    )
    val fishPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fishPhase"
    )

    // 装饰色基于当前配色方案的主色派生，切换方案时整体协调；保持低对比度不干扰文字
    val accent = LocalPaletteColors.current.primary
    val waveBack = accent.copy(alpha = if (isDark) 0.18f else 0.12f)
    val waveMid = accent.copy(alpha = if (isDark) 0.14f else 0.09f)
    val waveFront = accent.copy(alpha = if (isDark) 0.10f else 0.06f)
    val bubbleColor = if (isDark) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.55f)
    val bubbleStroke = accent.copy(alpha = if (isDark) 0.18f else 0.25f)
    val rayColor = if (isDark) accent.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.18f)
    val fishColor = accent.copy(alpha = if (isDark) 0.14f else 0.12f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 水下光束：从上方斜射的半透明光带
        val ray = Path().apply {
            moveTo(w * 0.04f, 0f)
            lineTo(w * 0.30f, 0f)
            lineTo(w * 0.62f, h)
            lineTo(w * 0.36f, h)
            close()
        }
        drawPath(ray, rayColor)
        val ray2 = Path().apply {
            moveTo(w * 0.46f, 0f)
            lineTo(w * 0.56f, 0f)
            lineTo(w * 0.80f, h)
            lineTo(w * 0.70f, h)
            close()
        }
        drawPath(ray2, rayColor.copy(alpha = rayColor.alpha * 0.7f))

        // 气泡：不同大小与横向位置，循环上升
        val bubbles = listOf(
            Triple(0.12f, 22f, 0f),
            Triple(0.28f, 12f, 0.33f),
            Triple(0.44f, 28f, 0.66f),
            Triple(0.63f, 16f, 0.15f),
            Triple(0.78f, 24f, 0.50f),
            Triple(0.90f, 10f, 0.82f)
        )
        bubbles.forEach { (xRatio, radiusBase, offset) ->
            val p = (bubblePhase + offset) % 1f
            val y = h * (1f - p)
            val x = w * xRatio + (sin(p.toDouble() * 6.0 * PI) * 12.0).toFloat()
            val alphaFactor = sin(p.toDouble() * PI).toFloat().coerceIn(0f, 1f)
            drawCircle(
                color = bubbleColor.copy(alpha = bubbleColor.alpha * alphaFactor),
                radius = radiusBase,
                center = Offset(x, y)
            )
            drawCircle(
                color = bubbleStroke.copy(alpha = bubbleStroke.alpha * alphaFactor),
                radius = radiusBase,
                center = Offset(x, y),
                style = Stroke(width = 1.5f)
            )
        }

        // 游动的小鱼剪影
        drawFish(
            x = w * (fishPhase * 1.3f - 0.15f),
            y = h * 0.30f,
            scale = 1f,
            color = fishColor
        )
        drawFish(
            x = w * (1.15f - fishPhase * 1.3f),
            y = h * 0.52f,
            scale = 0.7f,
            color = fishColor.copy(alpha = fishColor.alpha * 0.8f)
        )

        // 底部三层海浪
        drawWave(h * 0.90f, 18f, w * 0.55f, wavePhase, waveBack)
        drawWave(h * 0.94f, 14f, w * 0.42f, -wavePhase, waveMid)
        drawWave(h * 0.98f, 10f, w * 0.33f, wavePhase * 1.4f, waveFront)
    }
}

/** 绘制一条正弦波并填充至画布底部 */
private fun DrawScope.drawWave(
    y: Float,
    amplitude: Float,
    waveLength: Float,
    phase: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(0f, y)
        var x = 0f
        while (x <= size.width + 12f) {
            val waveY = y + amplitude * sin((x / waveLength + phase).toDouble() * 2.0 * PI).toFloat()
            lineTo(x, waveY)
            x += 12f
        }
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(path, color)
}

/** 绘制小鱼剪影（椭圆身体 + 三角尾巴） */
private fun DrawScope.drawFish(x: Float, y: Float, scale: Float, color: Color) {
    val bodyW = 26f * scale
    val bodyH = 13f * scale
    drawOval(color, topLeft = Offset(x - bodyW / 2, y - bodyH / 2), size = Size(bodyW, bodyH))
    val tail = Path().apply {
        moveTo(x - bodyW / 2, y)
        lineTo(x - bodyW / 2 - 12f * scale, y - 9f * scale)
        lineTo(x - bodyW / 2 - 12f * scale, y + 9f * scale)
        close()
    }
    drawPath(tail, color)
}
