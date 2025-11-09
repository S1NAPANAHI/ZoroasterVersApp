package com.example.zoroastervers.ui.audio

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.zoroastervers.media.DynamicColorManager
import com.example.zoroastervers.media.DynamicColors

@Composable
fun DynamicBackgroundFromCover(
    coverArtUrl: String?,
    modifier: Modifier = Modifier
) {
    var dominantColor by remember { mutableStateOf(Color(0xFF1A1A2E)) }
    var accentColor by remember { mutableStateOf(Color(0xFF16213E)) }

    val animatedDominant by animateColorAsState(
        targetValue = dominantColor,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "AnimatedDominantColor"
    )

    val animatedAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "AnimatedAccentColor"
    )

    LaunchedEffect(coverArtUrl) {
        coverArtUrl?.let { url ->
            // Assuming DynamicColorManager and extractColorsFromImage are available
            // You might need to pass context or a Coil ImageLoader here
            // For now, let's simulate color extraction or use a placeholder
            // In a real app, you'd use Coil to load the image and then Palette to extract colors
            // For simplicity, I'll just use a placeholder for now.
            // You'll need to implement the actual color extraction logic.
            // For example:
            /*
            val imageLoader = ImageLoader(LocalContext.current)
            val request = ImageRequest.Builder(LocalContext.current)
                .data(url)
                .allowHardware(false) // Disable hardware bitmaps for Palette
                .build()
            val drawable = imageLoader.execute(request).drawable
            if (drawable is BitmapDrawable) {
                DynamicColorManager().extractColorsFromBitmap(drawable.bitmap) { colors ->
                    dominantColor = Color(colors.vibrant ?: 0xFF1A1A2E)
                    accentColor = Color(colors.darkVibrant ?: 0xFF16213E)
                }
            }
            */
            // Placeholder for actual color extraction
            dominantColor = Color((0xFF1A1A2E..0xFF6C5CE7).random())
            accentColor = Color((0xFF16213E..0xFFA29BFE).random())
        }
    }

    Box(
        modifier = modifier.background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    animatedDominant.copy(alpha = 0.9f),
                    animatedAccent.copy(alpha = 0.7f),
                    Color.Black.copy(alpha = 0.8f)
                ),
                startY = 0f,
                endY = Float.POSITIVE_INFINITY
            )
        )
    )
}
