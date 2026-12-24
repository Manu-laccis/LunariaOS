package com.lunaria.os

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun Search(apps: List<AppInfo>, back: () -> Unit) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().imePadding().padding(16.dp)) {
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(),
            placeholder = { Text("Cerca app") }, singleLine = true, shape = RoundedCornerShape(24.dp))
        LazyVerticalGrid(GridCells.Fixed(4), Modifier.weight(1f).padding(vertical = 12.dp)) {
            items(apps.filter { Logic.matches(it.label, query) }, key = { it.pkg }) {
                AppIcon(it, { launchApp(context, it) }, {})
            }
        }
        TextButton(back) { Text("Indietro") }
    }
}
