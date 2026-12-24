package com.lunaria.os

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Canvas
import android.widget.TextClock
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

data class AppInfo(val pkg: String, val label: String, val icon: ImageBitmap)

private fun loadApps(context: Context): List<AppInfo> {
    val pm = context.packageManager
    val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(query, 0)
        .filter { it.activityInfo.packageName != context.packageName }
        .distinctBy { it.activityInfo.packageName }
        .map {
            val bitmap = Bitmap.createBitmap(144, 144, Bitmap.Config.ARGB_8888)
            val drawable = it.loadIcon(pm)
            drawable.setBounds(0, 0, 144, 144)
            drawable.draw(Canvas(bitmap))
            AppInfo(it.activityInfo.packageName, it.loadLabel(pm).toString(), bitmap.asImageBitmap())
        }
        .sortedBy { it.label.lowercase() }
}

@Composable
fun Home(prefs: SharedPreferences, openControl: () -> Unit, openNotes: () -> Unit) {
    val context = LocalContext.current
    val apps = remember { loadApps(context) }
    var query by remember { mutableStateOf("") }
    var dock by remember {
        mutableStateOf(prefs.getString("dock", "").orEmpty().split(",").filter { it.isNotEmpty() })
    }
    fun launch(app: AppInfo) {
        context.packageManager.getLaunchIntentForPackage(app.pkg)?.let { context.startActivity(it) }
    }
    fun toggle(app: AppInfo) {
        dock = Logic.toggleDock(dock, app.pkg)
        prefs.edit().putString("dock", dock.joinToString(",")).apply()
    }
    val clockColor = MaterialTheme.colorScheme.onBackground.toArgb()

    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        AndroidView(factory = { TextClock(it).apply {
            textSize = 56f
            format24Hour = "HH:mm"
            format12Hour = "h:mm"
        } }, update = { it.setTextColor(clockColor) })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = openControl) { Text("Centro di controllo") }
            FilledTonalButton(onClick = openNotes) { Text("Note") }
        }
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(vertical = 8.dp),
            placeholder = { Text("Cerca app") }, singleLine = true, shape = RoundedCornerShape(24.dp))
        LazyVerticalGrid(GridCells.Fixed(4), Modifier.weight(1f)) {
            items(apps.filter { Logic.matches(it.label, query) }, key = { it.pkg }) {
                AppIcon(it, { launch(it) }, { toggle(it) })
            }
        }
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)) {
            Row(Modifier.heightIn(min = 88.dp), horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically) {
                val docked = dock.mapNotNull { pkg -> apps.find { it.pkg == pkg } }
                if (docked.isEmpty()) Text("Tieni premuta un'app per aggiungerla al dock", Modifier.padding(16.dp))
                docked.forEach { app ->
                    Box(Modifier.weight(1f)) { AppIcon(app, { launch(app) }, { toggle(app) }) }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppIcon(app: AppInfo, onClick: () -> Unit, onLongClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLongClick).padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Image(app.icon, app.label, Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)))
        Text(app.label, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
