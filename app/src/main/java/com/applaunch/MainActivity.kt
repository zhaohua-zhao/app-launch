package com.applaunch

import android.os.Bundle
import android.util.DisplayMetrics
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.applaunch.data.AppSettings
import com.applaunch.ui.AppLauncherScreen
import com.applaunch.ui.theme.AppLauncherTheme
import com.applaunch.ui.theme.Glass
import com.applaunch.ui.theme.OceanDecorations
import com.applaunch.ui.theme.OceanPalettes
import com.applaunch.viewmodel.AppLauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AppLauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settings = AppSettings(this)
        setContent {
            // 配色方案状态提升到这里，切换时整个主题与背景随之重组
            var palette by remember { mutableStateOf(OceanPalettes.byId(settings.paletteId)) }
            AppLauncherTheme(palette = palette) {
                val darkTheme = isSystemInDarkTheme()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Glass.backgroundBrush(darkTheme))
                ) {
                    // 海洋元素装饰层：海浪/气泡/光束/小鱼，仅作背景不拦截点击
                    OceanDecorations(
                        isDark = darkTheme,
                        modifier = Modifier.fillMaxSize()
                    )
                    AppLauncherScreen(
                        viewModel = viewModel,
                        onAppLaunched = { finish() },
                        currentPaletteId = palette.id,
                        onPaletteSelected = { id ->
                            settings.paletteId = id
                            palette = OceanPalettes.byId(id)
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // 从系统设置页授予使用权限返回后，刷新近期应用
        viewModel.loadRecentApps()
    }

    /**
     * 窗口附加到 WindowManager 时设置浮窗尺寸。
     * Dialog 主题下必须在此回调中设置，onCreate 中设置会被覆盖。
     */
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val dm = DisplayMetrics()
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getMetrics(dm)
        val params = window.attributes
        params.width = (dm.widthPixels * 0.9).toInt()
        params.height = (dm.heightPixels * 0.8).toInt()
        window.attributes = params
    }
}
