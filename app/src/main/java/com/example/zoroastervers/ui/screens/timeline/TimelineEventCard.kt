package com.example.zoroastervers.ui.screens.timeline

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.zoroastervers.ui.common.TimelineEvent
import com.example.zoroastervers.ui.theme.LocalTimelineColors

@Composable
fun TimelineEventCard(event: TimelineEvent, currentReadingChapterId: String?, eventIndex: Int) {
    var expanded by remember { mutableStateOf(false) }
    val isEven = eventIndex % 2 == 0
    val timelineColors = LocalTimelineColors.current

    val animProgress = animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1000, delayMillis = 200 * eventIndex)
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        // Connector line to central axis
        Canvas(modifier = Modifier.fillMaxWidth().height(32.dp)) {
            val startX = if (isEven) size.width else 0f
            val endX = size.width / 2
            val pathLength = endX - startX
            val dashOn = pathLength * animProgress.value
            val dashOff = pathLength

            val brush = Brush.horizontalGradient(
                colors = if(isEven) listOf(event.color, timelineColors.lineGlow) else listOf(timelineColors.lineGlow, event.color)
            )
            drawLine(
                brush = brush,
                start = Offset(x = startX, y = size.height / 2),
                end = Offset(x = endX, y = size.height / 2),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashOn, dashOff), 0f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isEven) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isEven) {
                Spacer(Modifier.width(48.dp))
            }

            Column {
                // Main node + title
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .shadow(elevation = 12.dp, shape = CircleShape, ambientColor = event.color.copy(alpha = 0.5f), spotColor = event.color.copy(alpha = 0.5f))
                            .background(Brush.radialGradient(colors = listOf(event.color, event.color.copy(alpha = 0.7f))), CircleShape)
                            .border(width = 2.dp, color = LocalTimelineColors.current.textPrimary.copy(alpha = 0.8f), shape = CircleShape)
                            .clickable(
                                onClick = { expanded = !expanded },
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() })
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = event.title,
                        color = LocalTimelineColors.current.textPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn() + expandVertically(animationSpec = tween(400, easing = FastOutSlowInEasing)),
                    exit = fadeOut() + shrinkVertically(animationSpec = tween(300, easing = FastOutSlowInEasing))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        event.subEvents.forEachIndexed { index, sub ->
                            BranchRow(
                                mainColor = event.color,
                                subEvent = sub,
                                evenSide = index % 2 == 0,
                                currentReadingChapterId = currentReadingChapterId,
                                isFirst = index == 0,
                                isLast = index == event.subEvents.lastIndex
                            )
                        }
                        if (event.subEvents.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Canvas(modifier = Modifier.fillMaxWidth().height(24.dp)) {
                                val startX = size.width / 2
                                drawLine(
                                    color = event.color.copy(alpha = 0.7f),
                                    start = Offset(x = startX, y = 0f),
                                    end = Offset(x = startX, y = size.height),
                                    strokeWidth = 3.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }

            if (isEven) {
                Spacer(Modifier.width(48.dp))
            }
        }
    }
}