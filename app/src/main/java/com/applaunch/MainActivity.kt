package com.applaunch

import android.os.Bundle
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
                    AppLauncherScreen(viewModel = viewModel)
                }
            }
        }
    }
}
