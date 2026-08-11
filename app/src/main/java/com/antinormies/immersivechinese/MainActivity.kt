package com.antinormies.immersivechinese

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.antinormies.immersivechinese.core.designsystem.ImmersiveChineseTheme
import com.antinormies.immersivechinese.navigation.AppNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ImmersiveChineseTheme {
                AppNavHost()
            }
        }
    }
}
