package com.applaunch.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 6 级圆角 token（单位 dp）。用于统一卡片、菜单、胶囊与浮窗根圆角。
 * 直接作为 Dp 使用，便于按需包成 RoundedCornerShape(...)。
 */
object AppShapes {

    /** 8dp：小标签、色点容器 */
    val small: Dp = 8.dp

    /** 12dp：列表项、菜单项 */
    val medium: Dp = 12.dp

    /** 16dp：卡片 */
    val large: Dp = 16.dp

    /** 20dp：页面指示器胶囊 */
    val extraLarge: Dp = 20.dp

    /** 24dp：大卡片、气泡 */
    val sheet: Dp = 24.dp

    /** 28dp：浮窗根圆角（P0 起 MainActivity 使用） */
    val panel: Dp = 28.dp
}
