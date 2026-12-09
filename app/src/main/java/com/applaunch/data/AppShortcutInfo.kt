package com.applaunch.data

import android.content.Intent
import android.graphics.drawable.Drawable

/**
 * 应用快捷方式信息：统一表示系统 ShortcutManager 的 shortcut 与 manifest 静态 shortcut。
 *
 * @param id 唯一标识（manifest shortcut 的 shortcutId，或系统 shortcut 的 id）
 * @param label 显示名称
 * @param icon 图标（可空，异步加载）
 * @param packageName 所属应用包名
 * @param intent 点击时要启动的 Intent
 * @param fromLauncherApps 是否来自 LauncherApps（默认桌面才能拿到，含动态/固定 shortcut）
 */
data class AppShortcutInfo(
    val id: String,
    val label: String,
    val icon: Drawable?,
    val packageName: String,
    val intent: Intent?,
    val fromLauncherApps: Boolean = false
)
