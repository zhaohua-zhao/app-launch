package com.applaunch.data

/**
 * 近期应用信息：在应用信息基础上附带近 30 天的使用次数与最近使用时间
 */
data class RecentAppInfo(
    val app: AppInfo,
    val useCount: Int,
    val lastUsed: Long
)

/**
 * 近期应用加载结果
 * @param usageAccessGranted 是否已获得系统使用记录权限
 */
data class RecentAppsResult(
    val apps: List<RecentAppInfo>,
    val usageAccessGranted: Boolean
)
