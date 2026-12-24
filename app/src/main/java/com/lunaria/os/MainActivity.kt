package com.lunaria.os

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier

enum class Screen { LOCK, HOME, SEARCH, CONTROL, NOTES }

class MainActivity : ComponentActivity() {
    private var homeRequests by mutableIntStateOf(0)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homeRequests++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("lunaria", Context.MODE_PRIVATE)
        setContent {
            var dark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }
            var screen by rememberSaveable { mutableStateOf(Screen.LOCK) }
            val apps = remember(homeRequests) { loadApps(this) }
            LaunchedEffect(homeRequests) { if (homeRequests > 0 && screen != Screen.LOCK) screen = Screen.HOME }
            LunariaTheme(dark) {
                BackHandler(screen != Screen.HOME) { if (screen != Screen.LOCK) screen = Screen.HOME }
                Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.fillMaxSize().background(wallpaper(dark)).safeDrawingPadding()) {
                        AnimatedContent(screen, label = "screen", transitionSpec = {
                            val enter = when {
                                targetState == Screen.CONTROL -> slideInVertically(spring()) { -it } + fadeIn()
                                initialState == Screen.LOCK -> scaleIn(spring(), 1.15f) + fadeIn()
                                else -> scaleIn(spring(), 0.92f) + fadeIn()
                            }
                            val exit = if (initialState == Screen.LOCK) slideOutVertically { -it } + fadeOut()
                                else fadeOut()
                            enter togetherWith exit
                        }) { current ->
                            val home = { screen = Screen.HOME }
                            when (current) {
                                Screen.LOCK -> LockScreen(home)
                                Screen.HOME -> Home(apps, prefs) { screen = it }
                                Screen.SEARCH -> Search(apps, home)
                                Screen.CONTROL -> ControlCenter(dark, {
                                    dark = it
                                    prefs.edit().putBoolean("dark", it).apply()
                                }, home)
                                Screen.NOTES -> Notes(prefs, home)
                            }
                        }
                    }
                }
            }
        }
    }
}
