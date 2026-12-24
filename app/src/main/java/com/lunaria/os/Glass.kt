package com.lunaria.os

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

/** Pannello traslucido con bordo chiaro, il componente base di Lunaria. */
@Composable
fun Glass(modifier: Modifier = Modifier, content: @Composable () -> Unit) = Surface(
    modifier, shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)), content = content)

/** Ora corrente nel formato richiesto, aggiornata ogni secondo. */
@Composable
fun now(pattern: String): String {
    var date by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) { while (true) { date = Date(); delay(1000) } }
    return SimpleDateFormat(pattern, Locale.getDefault()).format(date)
}

/** Percentuale della batteria letta dal sistema. */
@Composable
fun battery(): Int {
    val context = LocalContext.current
    var level by remember { mutableIntStateOf(0) }
    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) {
                val scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) * 100 / scale
            }
        }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        onDispose { context.unregisterReceiver(receiver) }
    }
    return level
}
