package com.applaunch.ui.theme

/**
 * 动效时长 token（单位：毫秒），供 P1 / P2 接入。
 * 减少动效开启时，所有时长统一降到 [Instant]。
 */
object AppMotion {

    /** 0ms：无动画，或系统要求减少动效时的兜底 */
    const val Instant = 0

    /** 100ms：按压反馈、色点 / 选中态切换 */
    const val Fast = 100

    /** 180ms：常规状态过渡、菜单展开收起 */
    const val Normal = 180

    /** 300ms：落位 / 沉降类动效 */
    const val Settle = 300
}
