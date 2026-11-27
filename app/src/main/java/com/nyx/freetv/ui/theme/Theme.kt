package com.nyx.freetv.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Dark = darkColorScheme(
    primary = Color(0xFF7EB8FF),
    onPrimary = Color(0xFF00172D),
    background = Color(0xFF0E0E10),
    surface = Color(0xFF18181B),
    onSurface = Color(0xFFE5E5E7),
    onBackground = Color(0xFFE5E5E7),
    secondary = Color(0xFF9BA3AF)
)

private val Light = lightColorScheme(
    primary = Color(0xFF0059C1),
    background = Color(0xFFFAFAFA),
    surface = Color.White
)

@Composable
fun FreeTvTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) Dark else Light,
        content = content
    )
}