package com.amir.focusforge.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF09090B)
val Panel = Color(0xFF141418)
val Line = Color(0xFF27272A)
val Mint = Color(0xFF10B981)
val Amber = Color(0xFFF59E0B)
val Indigo = Color(0xFF6366F1)
val Muted = Color(0xFFA1A1AA)
val Palette = listOf(Mint, Indigo, Color(0xFFC084FC), Amber, Color(0xFF38BDF8), Color(0xFFFB7185))

@Composable
fun ForgeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, surfaceContainer = Panel, outline = Line,
        onSurfaceVariant = Muted, primary = Mint, onPrimary = Ink, secondary = Indigo,
        secondaryContainer = Mint.copy(alpha = .16f), onSecondaryContainer = Mint
    ), content = content)
}
