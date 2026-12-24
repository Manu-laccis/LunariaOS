package com.lunaria.os

import android.content.SharedPreferences
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Primo blocco note: un solo testo, salvato sul dispositivo a ogni modifica. */
@Composable
fun Notes(prefs: SharedPreferences, back: () -> Unit) {
    var text by remember { mutableStateOf(prefs.getString("note", "").orEmpty()) }
    Column(Modifier.fillMaxSize().imePadding().padding(16.dp)) {
        Text("Lunaria Notes", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(text, {
            text = it
            prefs.edit().putString("note", it).apply()
        }, Modifier.fillMaxWidth().weight(1f).padding(vertical = 8.dp))
        TextButton(back) { Text("Indietro") }
    }
}
