package com.lunaria.os

import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Schermata d'ingresso dell'app. Non sostituisce il blocco di sicurezza del telefono. */
@Composable
fun LockScreen(unlock: () -> Unit) {
    var drag by remember { mutableFloatStateOf(0f) }
    Column(Modifier.fillMaxSize().pointerInput(Unit) {
        detectVerticalDragGestures(
            onDragStart = { drag = 0f },
            onDragEnd = { if (drag < -120f) unlock() },
        ) { _, amount -> drag += amount }
    }.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(48.dp))
        Text(now("EEEE d MMMM"), fontSize = 18.sp)
        Text(now("HH:mm"), fontSize = 88.sp, fontWeight = FontWeight.Thin)
        Spacer(Modifier.weight(1f))
        TextButton(unlock) { Text("Scorri verso l'alto per entrare") }
    }
}
