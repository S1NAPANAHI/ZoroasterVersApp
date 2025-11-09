package com.example.zoroastervers.ui.screens.timeline

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.zoroastervers.ui.common.SubEvent
import com.example.zoroastervers.ui.theme.LocalTimelineColors

@Composable
fun BranchRow(
    mainColor: Color,
    subEvent: SubEvent,
    evenSide: Boolean, // true -> left, false -> right
    currentReadingChapterId: String?,
    isFirst: Boolean,
    isLast: Boolean
) {
    val timelineColors = LocalTimelineColors.current
    val branchColor = subEvent.colorOverride ?: mainColor
    val animProgress = animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (evenSide) {
            BranchCurve(progress = animProgress.value, color = branchColor, toLeft = true, isFirst = isFirst)
            Spacer(Modifier.width(8.dp))
            SubEventCard(subEvent = subEvent, color = branchColor, currentReadingChapterId = currentReadingChapterId)
        } else {
            SubEventCard(subEvent = subEvent, color = branchColor, currentReadingChapterId = currentReadingChapterId)
            Spacer(Modifier.width(8.dp))
            BranchCurve(progress = animProgress.value, color = branchColor, toLeft = false, isFirst = isFirst)
        }

        if (!isLast) {
            Box(modifier = Modifier.width(24.dp).height(48.dp)) {
                Canvas(modifier = Modifier.fillMaxHeight().fillMaxWidth()) {
                    val strokeWidth = 3.dp.toPx()
                    val pathLength = size.height
                    val dashOn = pathLength * animProgress.value
                    val dashOff = pathLength

                    drawLine(
                        brush = Brush.verticalGradient(listOf(branchColor, branchColor.copy(alpha = 0.4f))),
                        start = Offset(x = size.width / 2, y = 0f),
                        end = Offset(x = size.width / 2, y = size.height),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashOn, dashOff), 0f)
                    )
                }
            }
        }
    }
}

@Composable
fun SubEventCard(subEvent: SubEvent, color: Color, currentReadingChapterId: String?) {
    var expanded by remember { mutableStateOf(false) }
    val timelineColors = LocalTimelineColors.current

    Card(
        colors = CardDefaults.cardColors(
            containerColor = timelineColors.background.copy(alpha = 0.6f)
        ),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier.clickable(
            onClick = { expanded = !expanded },
            indication = null,
            interactionSource = remember { MutableInteractionSource() })
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = subEvent.title,
                color = timelineColors.textPrimary,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subEvent.description.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subEvent.description!!,
                    color = timelineColors.textPrimary.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (subEvent.chapterId == currentReadingChapterId) {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "Currently Reading",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Currently Reading", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(animationSpec = tween(300)),
                exit = fadeOut() + shrinkVertically(animationSpec = tween(300))
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    for (detail in subEvent.details) {
                        Text(
                            text = "• $detail",
                            color = timelineColors.textPrimary.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
