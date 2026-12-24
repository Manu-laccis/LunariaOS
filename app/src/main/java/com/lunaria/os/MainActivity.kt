package com.lunaria.os

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier

enum class Screen { LOCK, HOME, DRAWER, CONTROL, NOTES }

class MainActivity : ComponentActivity() {
    private var homeRequests by mutableIntStateOf(0)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homeRequests++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("lunaria", Context.MODE_PRIVATE)
        enableEdgeToEdge()
        val shortcuts = Shortcuts(this, prefs)
        setContent {
            var dark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }
            var screen by rememberSaveable { mutableStateOf(Screen.LOCK) }
            // Le icone si caricano in secondo piano, così lo schermo non si blocca.
            val apps by produceState(emptyList<AppInfo>(), homeRequests) {
                value = withContext(Dispatchers.Default) { loadApps(this@MainActivity) }
            }
            LaunchedEffect(homeRequests) { if (homeRequests > 0 && screen != Screen.LOCK) screen = Screen.HOME }
            LaunchedEffect(dark) {
                val bar = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(bar, bar)
            }
            LunariaTheme(dark) {
                BackHandler(screen != Screen.HOME) { if (screen != Screen.LOCK) screen = Screen.HOME }
                Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.fillMaxSize().wallpaper(dark).safeDrawingPadding()) {
                        AnimatedContent(screen, label = "screen", transitionSpec = {
                            // Transizioni brevi: l'app deve rispondere subito.
                            val enter = when {
                                targetState == Screen.CONTROL -> slideInVertically(tween(220)) { -it / 4 } + fadeIn(tween(180))
                                else -> scaleIn(tween(220), 0.94f) + fadeIn(tween(180))
                            }
                            val exit = if (initialState == Screen.LOCK) slideOutVertically(tween(220)) { -it } + fadeOut()
                                else fadeOut(tween(90))
                            enter togetherWith exit
                        }) { current ->
                            val home = { screen = Screen.HOME }
                            when (current) {
                                Screen.LOCK -> LockScreen(home)
                                Screen.HOME -> Home(apps, shortcuts) { screen = it }
                                Screen.DRAWER -> Drawer(apps, shortcuts, home)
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
