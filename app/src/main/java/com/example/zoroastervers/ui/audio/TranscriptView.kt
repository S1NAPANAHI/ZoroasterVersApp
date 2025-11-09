
package com.example.zoroastervers.ui.audio

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive


@Composable
fun TranscriptView(
    modifier: Modifier = Modifier,
    isPlaying: Boolean,
    transcriptLines: List<String>?,
    highlightedLineIndex: Int,
    onGenerateTranscriptClick: () -> Unit,
    isGeneratingTranscript: Boolean
) {
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val density = LocalDensity.current

    val animatedBoxHeight by animateDpAsState(
        targetValue = textLayoutResult?.size?.height?.let { with(density) { it.toDp() } }?.plus(64.dp) ?: 0.dp,
        animationSpec = tween(durationMillis = 400)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        if (transcriptLines.isNullOrEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = if (isGeneratingTranscript) "Generating transcript..." else "No transcript available.",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                if (!isGeneratingTranscript) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onGenerateTranscriptClick) {
                        Text("Generate Transcript")
                    }
                }
            }
        } else {
            // The dynamic highlighter box that animates its height.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(animatedBoxHeight)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    )
            )

            // AnimatedContent to smoothly transition between text.
            AnimatedContent(
                targetState = transcriptLines.getOrNull(highlightedLineIndex) ?: "",
                transitionSpec = {
                    fadeIn(animationSpec = tween(600)).togetherWith(fadeOut(animationSpec = tween(600)))
                },
                label = "TranscriptTextAnimation"
            ) { targetText ->
                Text(
                    text = targetText,
                    onTextLayout = { textLayoutResult = it },
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
