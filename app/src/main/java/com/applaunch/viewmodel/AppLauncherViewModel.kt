package com.applaunch.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.applaunch.data.AppInfo
import com.applaunch.data.AppRepository
import com.applaunch.data.AppShortcutInfo
import com.applaunch.data.AppShortcutRepository
import com.applaunch.data.RecentAppInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 应用列表 UI 状态
 */
data class AppListUiState(
    val apps: List<AppInfo> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val recentApps: List<RecentAppInfo> = emptyList(),
    val usageAccessGranted: Boolean = false,
    val isRecentLoading: Boolean = false,
    val shortcuts: List<AppShortcutInfo> = emptyList(),
    val isShortcutsLoading: Boolean = false
)

/**
 * 应用启动器 ViewModel
 * 加载策略：先读缓存秒显，再后台刷新最新列表
 */
class AppLauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)
    private val shortcutRepository = AppShortcutRepository(application)

    private val _uiState = MutableStateFlow(AppListUiState())
    val uiState: StateFlow<AppListUiState> = _uiState.asStateFlow()

    init {
        loadApps()
    }

    /**
     * 加载应用列表：先读缓存快速显示，再后台扫描刷新
     */
    fun loadApps() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            // 1. 优先读缓存，快速显示（图标为空，异步加载）
            val cached = repository.loadCachedApps()
            if (cached.isNotEmpty()) {
                _uiState.value = AppListUiState(apps = cached, isLoading = false, error = null)
            }

            // 2. 后台重新扫描，更新为最新列表
            try {
                val fresh = repository.loadInstalledApps()
                _uiState.value = AppListUiState(
                    apps = fresh,
                    isLoading = false,
                    error = if (fresh.isEmpty()) "未读取到任何应用" else null
                )
            } catch (e: Exception) {
                if (_uiState.value.apps.isEmpty()) {
                    _uiState.value = AppListUiState(
                        apps = emptyList(),
                        isLoading = false,
                        error = "加载应用列表失败，请检查权限"
                    )
                }
            }

            loadRecentApps()
        }
    }

    /**
     * 加载近期应用：近 30 天打开过的应用，按使用频率降序
     */
    fun loadRecentApps() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRecentLoading = true)
            val result = repository.loadRecentApps(_uiState.value.apps)
            _uiState.value = _uiState.value.copy(
                recentApps = result.apps,
                usageAccessGranted = result.usageAccessGranted,
                isRecentLoading = false
            )
        }
    }

    /**
     * 加载单个应用图标（异步）
     */
    fun loadIcon(packageName: String, onLoaded: (android.graphics.drawable.Drawable?) -> Unit) {
        viewModelScope.launch {
            val icon = repository.loadIcon(packageName)
            onLoaded(icon)
        }
    }

    /**
     * 加载指定应用的 shortcuts（长按菜单打开时调用）
     */
    fun loadShortcuts(packageName: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isShortcutsLoading = true, shortcuts = emptyList())
            val shortcuts = shortcutRepository.loadShortcuts(packageName)
            _uiState.value = _uiState.value.copy(
                shortcuts = shortcuts,
                isShortcutsLoading = false
            )
        }
    }

    /** 清空 shortcuts 状态（长按菜单关闭时调用） */
    fun clearShortcuts() {
        _uiState.value = _uiState.value.copy(shortcuts = emptyList(), isShortcutsLoading = false)
    }

    /**
     * 启动指定包名的应用
     */
    fun launchApp(packageName: String): Boolean {
        val launched = repository.launchApp(packageName)
        if (launched) repository.recordLaunch(packageName)
        return launched
    }

    /** 启动应用快捷方式 */
    fun launchShortcut(shortcut: AppShortcutInfo): Boolean {
        val launched = shortcutRepository.launchShortcut(shortcut)
        if (launched) repository.recordLaunch(shortcut.packageName)
        return launched
    }
}
