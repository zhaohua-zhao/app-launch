package com.applaunch.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 滑轨显示档位：
 * A = 长轨，27 个 20dp 字母槽居中排布；
 * B = 短轨降级，27 个 3dp 圆点均分全高、无文字标签。
 */
enum class RailTier { A, B }

/**
 * 双侧骨架的纯数值层：常量 + 纯函数，不含任何 Composable / Context 依赖，可直接单测。
 *
 * 关键不变量：命中映射始终按全 27 字母均分轨高（上下各 8dp 死区），
 * 与 Tier 的显示方式完全解耦 —— 显示可以居中或退化成圆点，命中永远一致。
 */
object AppLauncherLayout {

    /** 双侧滑轨合计预留宽度 */
    val reservedTotal: Dp = 80.dp

    /** 单侧 rail 容器宽 = 视觉轨 32dp + 沟槽 8dp */
    val railWidth: Dp = 40.dp

    /** 命中区右边界（每侧局部坐标）：[0,32) 命中，[32,40) 归内容 / 分页 */
    val hitStart: Dp = 32.dp

    /** 沟槽宽度 */
    val gutter: Dp = 8.dp

    /** 轨上下各 8dp 死区 */
    val railInset: Dp = 8.dp

    /** Tier A 单个字母槽高 */
    val slotA: Dp = 20.dp

    /** 网格最小单元 */
    val minCell: Dp = 72.dp

    /** Tier A 满高：27 × 20dp */
    val tierAFullHeight: Dp = 540.dp

    /** 字母总数：A~Z + # */
    const val letterCount: Int = 27

    /** Tier B 圆点直径 */
    val dotSize: Dp = 3.dp

    /** 内容区宽度 = 浮窗宽 - 双侧预留。maxWidth 已是浮窗宽，不再乘 0.9。 */
    fun contentWidth(windowWidth: Dp): Dp = windowWidth - reservedTotal

    /** 冻结公式：(Wc.value + 8) / 80 取整后钳到 [2,6] */
    fun gridColumns(windowWidth: Dp): Int =
        (((contentWidth(windowWidth).value + 8f) / 80f).toInt()).coerceIn(2, 6)

    /** 去掉上下 8dp 死区后能否容纳 27 × 20dp 的 Tier A */
    fun railTier(railHeight: Dp): RailTier =
        if (railHeight - 16.dp >= tierAFullHeight) RailTier.A else RailTier.B

    /** 单槽高度：A 固定 20dp；B 为去掉死区后的 27 等分（下界 1dp 防极小窗口出现负 Dp） */
    fun railSlot(tier: RailTier, railHeight: Dp): Dp =
        if (tier == RailTier.A) slotA
        else ((railHeight - 16.dp) / 27f).coerceAtLeast(1.dp)

    /** 字母切换迟滞：不超过 8dp，且不超过半个槽 */
    fun hysteresis(slot: Dp): Dp = minOf(8.dp, slot / 2f)

    /**
     * y(px) → 字母下标。命中区 = [deadZonePx, railHeightPx - deadZonePx)，按 count 均分。
     * 与显示 Tier 完全解耦。
     */
    fun letterIndex(
        yPx: Float,
        railHeightPx: Float,
        deadZonePx: Float,
        count: Int = letterCount
    ): Int {
        if (count <= 0) return 0
        val usable = (railHeightPx - 2f * deadZonePx).coerceAtLeast(1f)
        val t = ((yPx - deadZonePx) / usable).coerceIn(0f, 0.9999f)
        return (t * count).toInt().coerceIn(0, count - 1)
    }

    /**
     * 带迟滞的下标：只有 y 越出「当前槽中心 ±(半槽 + 迟滞)」才允许切换，
     * 避免在槽边界附近抖动导致 onPreview 反复触发。
     */
    fun letterIndexHysteretic(
        yPx: Float,
        railHeightPx: Float,
        deadZonePx: Float,
        count: Int,
        currentIndex: Int,
        hysteresisPx: Float
    ): Int {
        if (count <= 0) return 0
        val usable = (railHeightPx - 2f * deadZonePx).coerceAtLeast(1f)
        val slotPx = usable / count
        val center = deadZonePx + (currentIndex + 0.5f) * slotPx
        val threshold = slotPx / 2f + hysteresisPx
        return if (kotlin.math.abs(yPx - center) <= threshold) currentIndex
        else letterIndex(yPx, railHeightPx, deadZonePx, count)
    }
}
