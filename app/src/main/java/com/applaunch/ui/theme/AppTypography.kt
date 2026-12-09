package com.applaunch.ui.theme

import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * 6 级字阶。字重只用 400 / 500 / 600；关闭 includeFontPadding 以获得可预测的行高；
 * 全部启用等宽数字（tnum），避免计数 / 时间类文本跳动。
 *
 * 用最朴素的 TextStyle(...) 定义，不引入实验性 API。
 */
object AppTypography {

    /** 关闭 Android 平台默认的字体内边距，统一行盒表现 */
    private val noFontPadding = PlatformTextStyle(includeFontPadding = false)

    /** 22sp / 600：页面主标题 */
    val display: TextStyle = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        platformStyle = noFontPadding,
        fontFeatureSettings = "tnum"
    )

    /** 16sp / 600：区块标题 */
    val title: TextStyle = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        platformStyle = noFontPadding,
        fontFeatureSettings = "tnum"
    )

    /** 14sp / 500：次级标题、设置项主文案 */
    val subtitle: TextStyle = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        platformStyle = noFontPadding,
        fontFeatureSettings = "tnum"
    )

    /** 14sp / 400：正文 */
    val body: TextStyle = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        platformStyle = noFontPadding,
        fontFeatureSettings = "tnum"
    )

    /** 12sp / 500：标签、副标题 */
    val label: TextStyle = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        platformStyle = noFontPadding,
        fontFeatureSettings = "tnum"
    )

    /** 11sp / 400：辅助说明、脚注 */
    val caption: TextStyle = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Normal,
        platformStyle = noFontPadding,
        fontFeatureSettings = "tnum"
    )
}
