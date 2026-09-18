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

        // 设置浮窗尺寸：屏幕宽 50% × 高 70%，居中
        val dm = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(dm)
        val params = window.attributes
        params.width = (dm.widthPixels * 0.5).toInt()
        params.height = (dm.heightPixels * 0.7).toInt()
        window.attributes = params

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
}
