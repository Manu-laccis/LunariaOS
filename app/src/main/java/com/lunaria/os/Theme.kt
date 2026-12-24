package com.lunaria.os

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val LunarViolet = Color(0xFF9B7BFF)
val Silver = Color(0xFFC9CCD6)

private val Dark = darkColorScheme(primary = LunarViolet, secondary = Silver,
    background = Color(0xFF07060D), surface = Color(0xFF15131F))
private val Light = lightColorScheme(primary = Color(0xFF6A45E0), secondary = Color(0xFF5C6070),
    background = Color(0xFFF5F4FA), surface = Color.White)

/** Sfondo originale: cielo notturno con due aloni lunari. */
fun Modifier.wallpaper(dark: Boolean): Modifier = drawWithCache {
    val sky = Brush.verticalGradient(
        if (dark) listOf(Color(0xFF1B1240), Color(0xFF07060D))
        else listOf(Color(0xFFCFC2FF), Color(0xFFF5F4FA)))
    fun halo(color: Color, x: Float, y: Float, r: Float) = Triple(
        Brush.radialGradient(listOf(color, Color.Transparent), Offset(size.width * x, size.height * y), size.width * r),
        Offset(size.width * x, size.height * y), size.width * r)
    val halos = listOf(halo(LunarViolet.copy(alpha = 0.55f), 0.85f, 0.18f, 0.8f),
        halo(Color(0xFF4A6BFF).copy(alpha = 0.30f), 0.05f, 0.75f, 0.9f))
    onDrawBehind {
        drawRect(sky)
        halos.forEach { (brush, center, radius) -> drawCircle(brush, radius, center) }
    }
}

@Composable
fun LunariaTheme(dark: Boolean, content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
