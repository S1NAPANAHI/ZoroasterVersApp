package com.example.zoroastervers.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class TimelineColors(
    val background: Color,
    val lineGlow: Color,
    val textPrimary: Color,
    val yellowArc: Color,
    val pinkArc: Color,
    val greenArc: Color,
    val blueArc: Color
)

val LightTimelineColors = TimelineColors(
    background = Color(0xFFF5F5DC), // Light parchment
    lineGlow = Color(0x66000000),   // Darker glow for contrast
    textPrimary = Color(0xFF333333), // Dark text
    yellowArc = Color(0xFFD4AC0D),  // Muted yellow
    pinkArc = Color(0xFFC70039),    // Muted pink
    greenArc = Color(0xFF388E3C),   // Muted green
    blueArc = Color(0xFF1976D2)     // Muted blue
)

val DarkTimelineColors = TimelineColors(
    background = Color(0xFF131326),        // dark, moody backdrop
    lineGlow = Color(0x66FFFFFF),              // subtle glow overlay
    textPrimary = Color(0xFFECEAF8),           // light text
    yellowArc = Color(0xFFFFC857),             // branch color examples
    pinkArc = Color(0xFFFF6F91),
    greenArc = Color(0xFF57D68D),
    blueArc = Color(0xFF7AA6FF)
)

val LocalTimelineColors = staticCompositionLocalOf { DarkTimelineColors }
