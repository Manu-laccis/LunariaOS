package com.lunaria.os

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val LunarViolet = Color(0xFF9B7BFF)
val Silver = Color(0xFFC9CCD6)

private val Dark = darkColorScheme(primary = LunarViolet, secondary = Silver,
    background = Color(0xFF07060D), surface = Color(0xFF15131F))
private val Light = lightColorScheme(primary = Color(0xFF6A45E0), secondary = Color(0xFF5C6070),
    background = Color(0xFFF5F4FA), surface = Color.White)

fun wallpaper(dark: Boolean): Brush = Brush.verticalGradient(
    if (dark) listOf(Color(0xFF241A4A), Color(0xFF07060D))
    else listOf(Color(0xFFD9CFFF), Color(0xFFF5F4FA)))

@Composable
fun LunariaTheme(dark: Boolean, content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
