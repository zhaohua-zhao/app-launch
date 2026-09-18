package com.applaunch.data

import android.graphics.drawable.Drawable

/**
 * 应用信息数据模型
 * @param appName 应用名称
 * @param packageName 包名
 * @param icon 应用图标
 * @param firstLetter 拼音首字母（A-Z 或 #）
 * @param pinyin 应用名称完整拼音（用于排序）
 */
data class AppInfo(
    val appName: String,
    val packageName: String,
    val icon: Drawable?,
    val firstLetter: String,
    val pinyin: String
)
