package com.bytestreak.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bytestreak.app.ui.ByteStreakApp
import com.bytestreak.app.ui.theme.ByteStreakTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ByteStreakTheme {
                ByteStreakApp()
            }
        }
    }
}
