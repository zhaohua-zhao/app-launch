package com.applaunch.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.applaunch.data.AppInfo
import com.applaunch.data.AppRepository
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
    val error: String? = null
)

/**
 * 应用启动器 ViewModel
 * 负责加载应用列表、启动应用等业务逻辑
 */
class AppLauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)

    private val _uiState = MutableStateFlow(AppListUiState())
    val uiState: StateFlow<AppListUiState> = _uiState.asStateFlow()

    init {
        loadApps()
    }

    /**
     * 异步加载应用列表
     */
    fun loadApps() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val apps = repository.loadInstalledApps()
                _uiState.value = AppListUiState(
                    apps = apps,
                    isLoading = false,
                    error = if (apps.isEmpty()) "未读取到任何应用" else null
                )
            } catch (e: Exception) {
                _uiState.value = AppListUiState(
                    apps = emptyList(),
                    isLoading = false,
                    error = "加载应用列表失败，请检查权限"
                )
            }
        }
    }

    /**
     * 启动指定包名的应用
     */
    fun launchApp(packageName: String): Boolean {
        return repository.launchApp(packageName)
    }
}
