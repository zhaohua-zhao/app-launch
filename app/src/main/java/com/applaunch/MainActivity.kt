package com.applaunch

import android.app.ActivityManager
import android.content.Context
import android.graphics.Rect
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.applaunch.ui.AppLauncherScreen
import com.applaunch.ui.theme.AppLauncherTheme
import com.applaunch.viewmodel.AppLauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AppLauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 以窗口模式运行：设置窗口大小为屏幕的 50% 宽 × 70% 高，居中显示
        setupWindowMode()

        setContent {
            AppLauncherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    AppLauncherScreen(
                        viewModel = viewModel,
                        onAppLaunched = { finish() }
                    )
                }
            }
        }
    }

    /**
     * 配置窗口模式：浮窗居中，尺寸为屏幕宽度的 50%、高度的 70%
     */
    private fun setupWindowMode() {
        val dm = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(dm)
        val windowWidth = (dm.widthPixels * 0.5).toInt()
        val windowHeight = (dm.heightPixels * 0.7).toInt()
        val x = (dm.widthPixels - windowWidth) / 2
        val y = (dm.heightPixels - windowHeight) / 2

        val params = window.attributes
        params.width = windowWidth
        params.height = windowHeight
        params.x = x
        params.y = y
        window.attributes = params
    }
}
