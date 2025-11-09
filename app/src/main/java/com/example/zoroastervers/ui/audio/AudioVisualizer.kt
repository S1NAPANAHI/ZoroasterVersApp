
package com.example.zoroastervers.ui.audio

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AudioVisualizer(modifier: Modifier = Modifier, isPlaying: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "Visualizer Infinite Transition")

    // This progress value will endlessly go from 0f to 2*PI, driving the sine wave
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Visualizer Progress"
    )

    // Remember a list of random multipliers to give each bar a unique max height
    val randomHeightMultipliers = remember {
        List(16) { Random.nextFloat() * 0.8f + 0.2f }
    }

    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until 16) {
            // Calculate height based on a sine wave with a phase shift for each bar
            val heightMultiplier = if (isPlaying) {
                (sin(progress + i * 0.5f) + 1f) / 2f * randomHeightMultipliers[i]
            } else {
                0.1f // Resting state when paused
            }

            // Animate the height changes smoothly, especially when pausing/playing
            val animatedHeight by animateFloatAsState(
                targetValue = heightMultiplier,
                animationSpec = tween(durationMillis = 300, easing = LinearEasing),
                label = "Bar Height Animation $i"
            )

            Box(
                modifier = Modifier
                    .height((animatedHeight * 100).dp + 4.dp) // Base height + animated part
                    .width(6.dp) // Thinner bars
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.9f))
            )
            if (i < 15) {
                Spacer(modifier = Modifier.width(4.dp)) // Less space between bars
            }
        }
    }
}
