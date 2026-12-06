package com.exhas.player

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val Violet = Color(0xFF7C3AED)
val Fuchsia = Color(0xFFC026D3)
val Indigo = Color(0xFF4F46E5)
val Lilac = Color(0xFFC4B5FD)
val CardColor = Color.White.copy(alpha = 0.07f)

val BgBrush = Brush.verticalGradient(listOf(Color(0xFF2A1250), Color(0xFF14082C), Color(0xFF0B0418)))
val AccentBrush = Brush.horizontalGradient(listOf(Violet, Fuchsia))

private val scheme = darkColorScheme(
    primary = Violet,
    onPrimary = Color.White,
    secondary = Fuchsia,
    background = Color(0xFF0B0418),
    surface = Color(0xFF1E1038),
    onSurface = Color.White,
    onBackground = Color.White,
    surfaceVariant = Color(0xFF2A1650),
    onSurfaceVariant = Lilac
)

@Composable
fun ExhasTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
