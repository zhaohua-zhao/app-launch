package com.applaunch.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.applaunch.ui.AppLauncherLayout
import com.applaunch.ui.RailTier
import com.applaunch.ui.theme.AppShapes
import com.applaunch.ui.theme.LocalAppColors
import kotlin.math.abs

/**
 * 双侧字母检索滑轨（40dp 容器 = 32dp 视觉轨 + 8dp 沟槽）。
 *
 * 手势契约：
 * - DOWN x ∈ [0, hitStart) 立即 consume，整段手势归滑轨（Pager 不参与）。
 * - DOWN x ∈ [hitStart, railWidth) 为沟槽，不消费，交 Pager / 内容。
 * - 拖拽中仅竖直主导（|dy| >= 1.2|dx|）才更新 preview；水平主导不提交。
 * - UP 且竖直锁定、letter 非空时只提交一次 onCommit；CANCEL / 协程取消不提交。
 * - 任何路径退出都回调 onPressChange(false)，气泡显隐由外部按压状态派生。
 *
 * 命中映射始终按全 27 字母均分轨高（上下 8dp 死区），与 Tier 的显示方式解耦。
 */
@Composable
fun AlphabetIndexBar(
    letters: List<String>,
    selected: String?,
    enabled: Boolean,
    slot: Dp,
    tier: RailTier,
    onPreview: (String?) -> Unit,
    onCommit: (String) -> Unit,
    onPressChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    // 手势协程不随重组重启，用 updatedState 保证循环里拿到最新 lambda / 字母表
    val currentOnPreview by rememberUpdatedState(onPreview)
    val currentOnCommit by rememberUpdatedState(onCommit)
    val currentOnPressChange by rememberUpdatedState(onPressChange)
    val currentLetters by rememberUpdatedState(letters)

    // 禁用态完全不注册 pointerInput：视觉存在，但绝不消费任何事件
    val gestureModifier = if (enabled) {
        Modifier.pointerInput(slot, tier, enabled) {
            val hitStartPx = AppLauncherLayout.hitStart.toPx()
            val deadZonePx = AppLauncherLayout.railInset.toPx()
            val hysteresisPx = AppLauncherLayout.hysteresis(slot).toPx()
            val railHeightPx = size.height.toFloat()

            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)

                // 沟槽：不消费，让 HorizontalPager / 内容层接管
                if (down.position.x >= hitStartPx) return@awaitEachGesture

                // 命中区：立即 consume，此后整段手势（含横滑）都归滑轨
                down.consume()

                val startX = down.position.x
                val startY = down.position.y
                val count = currentLetters.size
                var verticalLocked = false
                var currentIndex = AppLauncherLayout.letterIndex(
                    down.position.y, railHeightPx, deadZonePx, count
                )
                var letter: String? = currentLetters.getOrNull(currentIndex)
                var shouldCommit = false

                try {
                    // DOWN：按下状态 + 首个预览
                    currentOnPressChange(true)
                    currentOnPreview(letter)

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change = event.changes.firstOrNull() ?: break
                        change.consume()

                        val dx = change.position.x - startX
                        val dy = change.position.y - startY
                        if (abs(dy) >= 1.2f * abs(dx)) verticalLocked = true

                        // MOVE：仅在竖直锁定且仍按下时更新高亮 / 气泡，绝不滚动列表
                        if (verticalLocked && change.pressed && count > 0) {
                            val next = AppLauncherLayout.letterIndexHysteretic(
                                change.position.y,
                                railHeightPx,
                                deadZonePx,
                                count,
                                currentIndex,
                                hysteresisPx
                            )
                            if (next != currentIndex) {
                                currentIndex = next
                                letter = currentLetters.getOrNull(next)
                                currentOnPreview(letter)
                            }
                        }

                        // UP：只有正常抬手（previousPressed）且竖直锁定才允许提交
                        if (!change.pressed) {
                            shouldCommit = change.previousPressed && verticalLocked
                            break
                        }
                    }
                } finally {
                    // DOWN / MOVE / UP / CANCEL 任何退出路径都收起气泡
                    currentOnPressChange(false)
                }

                // 抬手后一次性提交；CANCEL 时协程取消，不会走到这里
                if (shouldCommit) letter?.let { currentOnCommit(it) }
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier.then(gestureModifier),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(AppLauncherLayout.hitStart)   // 32dp 视觉轨，居中于 40dp 容器
                .fillMaxHeight()
                .clip(RoundedCornerShape(AppShapes.medium))
                .background(colors.cardAlt)
                .padding(vertical = AppLauncherLayout.railInset), // 上下各 8dp 死区
            verticalArrangement = if (tier == RailTier.A) Arrangement.Center else Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            letters.forEach { letter ->
                val isSelected = enabled && letter == selected
                if (tier == RailTier.A) {
                    // 槽高固定 slot(20dp)，不随字号变化
                    Box(
                        modifier = Modifier
                            .width(AppLauncherLayout.hitStart)
                            .height(slot)
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = colors.outlineStrong,
                                        shape = RoundedCornerShape(AppShapes.small)
                                    )
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letter,
                            fontSize = if (isSelected) 12.sp else 11.sp,
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                            color = when {
                                !enabled -> colors.disabled
                                isSelected -> colors.textPrimary
                                else -> colors.textSecondary
                            }
                        )
                    }
                } else {
                    // Tier B：27 个 3dp 圆点均分全高，无文字标签
                    Box(
                        modifier = Modifier
                            .size(AppLauncherLayout.dotSize)
                            .clip(CircleShape)
                            .background(
                                when {
                                    !enabled -> colors.disabled
                                    isSelected -> colors.outlineStrong
                                    else -> colors.textSecondary
                                }
                            )
                    )
                }
            }
        }
    }
}
