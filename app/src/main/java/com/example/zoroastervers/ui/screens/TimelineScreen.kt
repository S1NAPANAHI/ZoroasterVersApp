package com.example.zoroastervers.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.zoroastervers.ui.screens.timeline.TimelineEventCard
import com.example.zoroastervers.ui.theme.DarkTimelineColors
import com.example.zoroastervers.ui.theme.LightTimelineColors
import com.example.zoroastervers.ui.theme.LocalTimelineColors
import com.example.zoroastervers.ui.timeline.TimelineViewModel
import kotlin.math.max
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineScreen(
    onNavigateBack: () -> Unit,
    viewModel: TimelineViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isDarkTheme = isSystemInDarkTheme() // Or use MaterialTheme.colorScheme.isDark if available
    val timelineColors = if (isDarkTheme) DarkTimelineColors else LightTimelineColors

    CompositionLocalProvider(LocalTimelineColors provides timelineColors) {
        var scale by remember { mutableStateOf(1f) }
        var offsetX by remember { mutableStateOf(0f) }
        var offsetY by remember { mutableStateOf(0f) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(LocalTimelineColors.current.background, Color(0xFF0B0B18)),
                        radius = 1200f
                    )
                )
                .pointerInput(Unit) {
                    detectTransformGestures {
                        _, pan, zoom, _ ->
                        scale = max(0.5f, min(scale * zoom, 3f))
                        offsetX += pan.x
                        offsetY += pan.y
                    }
                }
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offsetX,
                    translationY = offsetY
                )
        ) {
            CentralTimelineAxis(modifier = Modifier.fillMaxSize())

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 48.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(36.dp)
            ) {
                item {
                    Text(
                        "Story Timeline",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = LocalTimelineColors.current.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Tap a node to reveal its branches.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = LocalTimelineColors.current.textPrimary.copy(alpha = 0.8f))
                    )
                    Spacer(Modifier.height(12.dp))
                }

                items(uiState.timelineAges.size) { index ->
                    val event = uiState.timelineAges[index]
                    //TimelineEventCard(event = event, currentReadingChapterId = uiState.currentReadingChapterId, eventIndex = index)
                }
            }
        }
    }
}

@Composable
fun CentralTimelineAxis(modifier: Modifier) {
    val strokeWidthPx = with(LocalDensity.current) { 3.dp.toPx() }
    val timelineColors = LocalTimelineColors.current

    val animProgress = animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 2000, easing = androidx.compose.animation.core.EaseOutCubic)
    )

    Canvas(
        modifier = modifier
    ) {
        val pathLength = size.height
        val dashOn = pathLength * animProgress.value
        val dashOff = pathLength

        val brush = Brush.verticalGradient(
            colors = listOf(
                timelineColors.lineGlow.copy(alpha = 0.5f),
                timelineColors.lineGlow,
                timelineColors.lineGlow.copy(alpha = 0.5f)
            )
        )

        // Background glow
        drawLine(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, timelineColors.lineGlow.copy(alpha = 0.2f), Color.Transparent)
            ),
            start = Offset(x = size.width / 2, y = 0f),
            end = Offset(x = size.width / 2, y = size.height),
            strokeWidth = strokeWidthPx * 5, // Wider glow
            cap = StrokeCap.Round
        )

        // Main line
        drawLine(
            brush = brush,
            start = Offset(x = size.width / 2, y = 0f),
            end = Offset(x = size.width / 2, y = size.height),
            strokeWidth = strokeWidthPx,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashOn, dashOff), 0f)
        )
    }
}