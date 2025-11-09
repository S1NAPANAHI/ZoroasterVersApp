package com.example.zoroastervers.ui.screens.timeline

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.zoroastervers.ui.theme.LocalTimelineColors

@Composable
fun GlowOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.Transparent, LocalTimelineColors.current.lineGlow),
                    startY = 0f,
                    endY = 800f
                )
            )
    )
}
