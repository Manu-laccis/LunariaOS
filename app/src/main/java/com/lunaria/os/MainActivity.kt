package com.lunaria.os

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

enum class Screen { HOME, CONTROL, NOTES }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("lunaria", Context.MODE_PRIVATE)
        setContent {
            var dark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }
            var screen by remember { mutableStateOf(Screen.HOME) }
            LunariaTheme(dark) {
                BackHandler { screen = Screen.HOME }
                Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.fillMaxSize().background(wallpaper(dark)).safeDrawingPadding()) {
                        Crossfade(screen, label = "screen") { current ->
                            when (current) {
                                Screen.HOME -> Home(prefs, { screen = Screen.CONTROL }, { screen = Screen.NOTES })
                                Screen.CONTROL -> ControlCenter(dark, {
                                    dark = it
                                    prefs.edit().putBoolean("dark", it).apply()
                                }) { screen = Screen.HOME }
                                Screen.NOTES -> Notes(prefs) { screen = Screen.HOME }
                            }
                        }
                    }
                }
            }
        }
    }
}
