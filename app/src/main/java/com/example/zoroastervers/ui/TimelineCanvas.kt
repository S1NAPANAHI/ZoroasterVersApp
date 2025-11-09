package com.example.zoroastervers.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import com.example.zoroastervers.data.TimelineNode

@Composable
fun TimelineCanvas(
    nodes: List<TimelineNode>,
    snapTarget: TimelineNode?,
    startNode: TimelineNode?,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: (List<Offset>) -> Unit
) {
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentStroke = listOf(offset)
                        onDragStart(offset)
                    },
                    onDrag = { change, _ ->
                        currentStroke = currentStroke + change.position
                        onDrag(change.position)
                    },
                    onDragEnd = {
                        onDragEnd(currentStroke)
                        currentStroke = emptyList()
                    }
                )
            }
    ) {
        // Draw existing nodes
        nodes.forEach { node ->
            val isHighlighted = (node == snapTarget)
            drawCircle(
                color = if (isHighlighted) Color.Red else Color.Blue,
                radius = if (isHighlighted) 30f else 20f,
                center = node.position
            )
        }

        // Draw existing branches
        nodes.forEach { node ->
            node.children.forEach { child ->
                drawLine(Color.Black, node.position, child.position, strokeWidth = 4f)
            }
        }

        // Draw current stroke while dragging (gray freehand path)
        for (i in 1 until currentStroke.size) {
            drawLine(
                color = Color.Gray,
                start = currentStroke[i - 1],
                end = currentStroke[i],
                strokeWidth = 2f
            )
        }

        // Draw preview connection line (green)
        if (startNode != null && snapTarget != null && startNode != snapTarget) {
            drawLine(
                color = Color.Green,
                start = startNode.position,
                end = snapTarget.position,
                strokeWidth = 4f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f)) // dashed preview
            )
        }
    }
}
