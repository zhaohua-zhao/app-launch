package com.applaunch

import android.os.Bundle
import android.util.DisplayMetrics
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
     * 窗口附加到 WindowManager 时设置浮窗尺寸。
     * Dialog 主题下必须在此回调中设置，onCreate 中设置会被覆盖。
     */
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val dm = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(dm)
        val params = window.attributes
        params.width = (dm.widthPixels * 0.6).toInt()
        params.height = (dm.heightPixels * 0.85).toInt()
        window.attributes = params
    }
}
