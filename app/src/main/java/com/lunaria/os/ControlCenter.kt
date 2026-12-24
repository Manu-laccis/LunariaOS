package com.lunaria.os

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun ControlCenter(dark: Boolean, onDark: (Boolean) -> Unit, back: () -> Unit) {
    val context = LocalContext.current
    val camera = remember { context.getSystemService(Context.CAMERA_SERVICE) as CameraManager }
    val audio = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val flashId = remember {
        runCatching {
            camera.cameraIdList.firstOrNull {
                camera.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }
    var torch by remember { mutableStateOf(false) }
    // Lo stato della torcia arriva dal sistema, anche se la cambia un'altra app.
    DisposableEffect(flashId) {
        val callback = object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                if (cameraId == flashId) torch = enabled
            }
        }
        camera.registerTorchCallback(callback, Handler(Looper.getMainLooper()))
        onDispose { camera.unregisterTorchCallback(callback) }
    }
    val max = remember { audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC) }
    var volume by remember { mutableStateOf(audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()) }

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Centro di controllo", style = MaterialTheme.typography.headlineSmall)
        Toggle("Tema scuro", dark, true, onDark)
        Toggle(if (flashId == null) "Torcia (non disponibile)" else "Torcia", torch, flashId != null) { on ->
            flashId?.let { runCatching { camera.setTorchMode(it, on) } }
        }
        Text("Volume multimediale")
        Slider(volume, {
            volume = it
            runCatching { audio.setStreamVolume(AudioManager.STREAM_MUSIC, it.toInt(), 0) }
        }, valueRange = 0f..max.toFloat())
        listOf("Wi-Fi" to Settings.ACTION_WIFI_SETTINGS,
            "Bluetooth" to Settings.ACTION_BLUETOOTH_SETTINGS,
            "Schermo" to Settings.ACTION_DISPLAY_SETTINGS,
            "App Home predefinita" to Settings.ACTION_HOME_SETTINGS).forEach { (label, action) ->
            OutlinedButton({ runCatching { context.startActivity(Intent(action)) } }, Modifier.fillMaxWidth()) {
                Text(label)
            }
        }
        TextButton(back) { Text("Indietro") }
    }
}

@Composable
private fun Toggle(label: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(label)
        Switch(checked, onChange, enabled = enabled)
    }
}
