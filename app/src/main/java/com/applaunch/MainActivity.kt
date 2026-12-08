package com.applaunch

import android.os.Bundle
import android.util.DisplayMetrics
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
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
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp)),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppLauncherScreen(
                        viewModel = viewModel,
                        onAppLaunched = { finish() }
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
        windowManager.defaultDisplay.getMetrics(dm)
        val params = window.attributes
        params.width = (dm.widthPixels * 0.9).toInt()
        params.height = (dm.heightPixels * 0.8).toInt()
        window.attributes = params
    }
}
