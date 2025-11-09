
package com.example.zoroastervers.ui.audio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun MainControlsSection(
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onRewind: (Int) -> Unit,
    onFastForward: (Int) -> Unit,
    onSkipToPrevious: () -> Unit,
    onSkipToNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onSkipToPrevious) {
            Icon(Icons.Default.SkipPrevious, contentDescription = "Skip to Previous", tint = Color.White)
        }
        IconButton(onClick = { onRewind(10) }) {
            Icon(Icons.Default.Replay10, contentDescription = "Rewind 10 seconds", tint = Color.White)
        }

        // Play/Pause Button
        Card(
            modifier = Modifier.size(72.dp),
            shape = CircleShape,
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.9f)
            )
        ) {
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.Black,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        IconButton(onClick = { onFastForward(10) }) {
            Icon(Icons.Default.Forward10, contentDescription = "Fast-Forward 10 seconds", tint = Color.White)
        }
        IconButton(onClick = onSkipToNext) {
            Icon(Icons.Default.SkipNext, contentDescription = "Skip to Next", tint = Color.White)
        }
    }
}
