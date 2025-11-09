package com.example.zoroastervers.domain

import androidx.compose.ui.geometry.Offset
import com.example.zoroastervers.data.TimelineNode
import kotlin.math.sqrt

class SnapManager {

    fun findNearest(point: Offset, nodes: List<TimelineNode>, threshold: Float = 40f): TimelineNode? {
        var nearest: TimelineNode? = null
        var minDist = Float.MAX_VALUE
        for (node in nodes) {
            val dist = distance(point, node.position)
            if (dist < minDist && dist <= threshold) {
                minDist = dist
                nearest = node
            }
        }
        return nearest
    }

    private fun distance(a: Offset, b: Offset): Float {
        val dx = a.x - b.x
        val dy = a.y - b.y
        return sqrt(dx*dx + dy*dy)
    }
}
