package com.lunaria.os

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AppInfo(val pkg: String, val label: String, val icon: ImageBitmap)

fun loadApps(context: Context): List<AppInfo> {
    val pm = context.packageManager
    val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(query, 0)
        .filter { it.activityInfo.packageName != context.packageName }
        .distinctBy { it.activityInfo.packageName }
        .map {
            val bitmap = Bitmap.createBitmap(144, 144, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val drawable = it.loadIcon(pm)
            if (drawable is AdaptiveIconDrawable) {
                listOfNotNull(drawable.background, drawable.foreground).forEach { layer ->
                    layer.setBounds(-36, -36, 180, 180)
                    layer.draw(canvas)
                }
            } else {
                canvas.drawColor(android.graphics.Color.WHITE)
                drawable.setBounds(16, 16, 128, 128)
                drawable.draw(canvas)
            }
            AppInfo(it.activityInfo.packageName, it.loadLabel(pm).toString(), bitmap.asImageBitmap())
        }
        .sortedBy { it.label.lowercase() }
}

fun launchApp(context: Context, app: AppInfo) {
    context.packageManager.getLaunchIntentForPackage(app.pkg)?.let { context.startActivity(it) }
}

@Composable
fun Home(apps: List<AppInfo>, shortcuts: Shortcuts, open: (Screen) -> Unit) {
    val context = LocalContext.current
    val docked = if (apps.isEmpty()) emptyList()
        else shortcuts.dock.mapNotNull { pkg -> apps.find { it.pkg == pkg } }
    val onHome = if (apps.isEmpty()) emptyList()
        else shortcuts.home.filter { it !in shortcuts.dock }.mapNotNull { pkg -> apps.find { it.pkg == pkg } }
    var drag by remember { mutableFloatStateOf(0f) }

    // Scorri in basso per il centro di controllo, in alto per cercare.
    Column(Modifier.fillMaxSize().pointerInput(Unit) {
        detectVerticalDragGestures(
            onDragStart = { drag = 0f },
            onDragEnd = { if (drag > 120f) open(Screen.CONTROL) else if (drag < -120f) open(Screen.DRAWER) },
        ) { _, amount -> drag += amount }
    }.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Glass(Modifier.weight(1f).height(112.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text(now("HH:mm"), fontSize = 36.sp, fontWeight = FontWeight.Light)
                    Text(now("EEE d MMM"))
                }
            }
            Glass(Modifier.weight(1f).height(112.dp)) {
                val level = battery()
                Column(Modifier.padding(16.dp)) {
                    Text("$level%", fontSize = 36.sp, fontWeight = FontWeight.Light)
                    Text("Batteria")
                    LinearProgressIndicator({ level / 100f }, Modifier.fillMaxWidth().padding(top = 6.dp))
                }
            }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(top = 12.dp)) {
            val rows = (maxHeight / 100.dp).toInt().coerceAtLeast(1)
            // null è l'icona di Lunaria Notes, sempre al primo posto.
            val pages = Logic.pages(listOf<AppInfo?>(null) + onHome, rows * 4)
            val pager = rememberPagerState { pages.size }
            Column {
                HorizontalPager(pager, Modifier.weight(1f)) { page ->
                    Column(Modifier.fillMaxSize()) {
                        pages[page].chunked(4).forEach { row ->
                            Row(Modifier.fillMaxWidth().height(96.dp)) {
                                row.forEach { app ->
                                    Box(Modifier.weight(1f)) {
                                        if (app == null) NotesIcon { open(Screen.NOTES) }
                                        else AppIcon(app, shortcuts)
                                    }
                                }
                                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
                Row(Modifier.align(Alignment.CenterHorizontally).height(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (pages.size > 1) repeat(pages.size) { i ->
                        Box(Modifier.size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onBackground
                            .copy(alpha = if (i == pager.currentPage) 1f else 0.3f)))
                    }
                }
            }
        }
        Glass(Modifier.padding(vertical = 10.dp).clip(RoundedCornerShape(28.dp)).clickable { open(Screen.DRAWER) }) {
            Text("Tutte le app", Modifier.padding(horizontal = 24.dp, vertical = 8.dp), fontSize = 14.sp)
        }
        Glass(Modifier.fillMaxWidth()) {
            Row(Modifier.heightIn(min = 92.dp), horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically) {
                if (docked.isEmpty()) Text("Tieni premuta un'app nel cassetto per aggiungerla qui", Modifier.padding(16.dp))
                docked.forEach { app ->
                    Box(Modifier.weight(1f)) { AppIcon(app, shortcuts, showLabel = false) }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIcon(app: AppInfo, shortcuts: Shortcuts, showLabel: Boolean = true) {
    val context = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val size by animateFloatAsState(if (pressed) 0.86f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "press")
    Column(Modifier.fillMaxWidth().scale(size)
        .combinedClickable(source, indication = null,
            onClick = { launchApp(context, app) }, onLongClick = { menu = true }).padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Image(app.icon, app.label, Modifier.size(58.dp).clip(RoundedCornerShape(18.dp)))
        if (showLabel) Text(app.label, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        DropdownMenu(menu, { menu = false }) {
            val inHome = app.pkg in shortcuts.home
            val inDock = app.pkg in shortcuts.dock
            DropdownMenuItem({ Text(if (inHome) "Togli dalla Home" else "Aggiungi alla Home") },
                { shortcuts.toggleHome(app.pkg); menu = false })
            val full = !inDock && shortcuts.dock.size >= Logic.DOCK_SIZE
            DropdownMenuItem({ Text(if (inDock) "Togli dal dock" else if (full) "Dock pieno" else "Aggiungi al dock") },
                { shortcuts.toggleDock(app.pkg); menu = false }, enabled = !full)
        }
    }
}

@Composable
private fun NotesIcon(onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(58.dp).clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(LunarViolet, Color(0xFF3A2A80)))),
            contentAlignment = Alignment.Center) { Text("✎", fontSize = 30.sp, color = Color.White) }
        Text("Note", fontSize = 12.sp)
    }
}
