package com.example.zoroastervers.ui.screens.timeline

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun BranchCurve(
    progress: Float, // 0..1 animated path reveal
    color: Color,
    toLeft: Boolean,
    height: Float = 100f,
    isFirst: Boolean
) {
    Canvas(
        modifier = Modifier
            .height(height.dp)
            .fillMaxWidth(0.5f) // Increased width to accommodate connector
    ) {
        val strokeWidth = 4.dp.toPx()

        if (isFirst) {
            val curveStart = if (toLeft) Offset(size.width, 0f) else Offset(0f, 0f)
            val curveEnd = if (toLeft) Offset(size.width * 0.2f, size.height) else Offset(size.width * 0.8f, size.height)

            // cubic Bézier control points
            val c1 = Offset(
                x = if (toLeft) size.width * 0.7f else size.width * 0.3f,
                y = size.height * 0.15f
            )
            val c2 = Offset(
                x = if (toLeft) size.width * 0.3f else size.width * 0.7f,
                y = size.height * 0.85f
            )

            val path = Path().apply {
                moveTo(curveStart.x, curveStart.y)
                cubicTo(c1.x, c1.y, c2.x, c2.y, curveEnd.x, curveEnd.y)

                // Add a short horizontal line segment to connect to the card
                if (toLeft) {
                    lineTo(0f, curveEnd.y)
                } else {
                    lineTo(size.width, curveEnd.y)
                }
            }

            // Approximate path length for dash effect
            val pathLength = size.width + size.height // Rough approximation
            val dashOn = pathLength * progress
            val dashOff = pathLength

            drawPath(
                path = path,
                color = color,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashOn, dashOff), 0f)
                )
            )

            // Draw a circle at the end of the line for visual connection
            if (progress == 1f) { // Only draw circle when animation is complete
                drawCircle(
                    color = color,
                    radius = strokeWidth / 2,
                    center = if (toLeft) Offset(0f, curveEnd.y) else Offset(size.width, curveEnd.y)
                )
            }
        } else {
            // Draw a straight horizontal line to connect to the previous sub-event's vertical line
            val startX = if (toLeft) size.width else 0f
            val endX = if (toLeft) 0f else size.width

            val pathLength = size.width // Length of horizontal line
            val dashOn = pathLength * progress
            val dashOff = pathLength

            drawLine(
                color = color,
                start = Offset(x = startX, y = size.height / 2),
                end = Offset(x = endX, y = size.height / 2),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
                // Apply dash effect for animation
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashOn, dashOff), 0f)
            )
            if (progress == 1f) { // Only draw circle when animation is complete
                drawCircle(
                    color = color,
                    radius = strokeWidth / 2,
                    center = Offset(x = endX, y = size.height / 2)
                )
            }
        }
    }
}
