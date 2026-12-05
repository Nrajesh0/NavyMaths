package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.data.local.NumSparkDatabase
import com.example.data.repository.NumSparkRepository
import com.example.ui.NumSparkApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        com.example.audio.SoundEffectEngine.bindContext(applicationContext)
        com.example.notifications.DailyReminderScheduler.ensureChannel(applicationContext)

        val database = NumSparkDatabase.getInstance(applicationContext)
        val repository = NumSparkRepository(database.numSparkDao())

        setContent {
            var isDarkTheme by remember { mutableStateOf(true) }

            LaunchedEffect(isDarkTheme) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            NumSparkApp(
                repository = repository,
                onDarkThemeChanged = { isDarkTheme = it }
            )
        }
    }
}
