package com.example.zoroastervers.domain

import androidx.compose.ui.geometry.Offset
import com.example.zoroastervers.data.ShapeType
import kotlin.math.abs
import kotlin.math.sqrt

class GestureRecognizer {

    fun recognize(points: List<Offset>): ShapeType = classifyPath(points)

    private fun classifyPath(points: List<Offset>): ShapeType {
        if (points.isEmpty()) return ShapeType.Unknown

        val pathLength = totalDistance(points)
        val start = points.first()
        val end = points.last()
        val startEndDist = distance(start, end)

        val minX = points.minOf { it.x }
        val maxX = points.maxOf { it.x }
        val minY = points.minOf { it.y }
        val maxY = points.maxOf { it.y }
        val width = maxX - minX
        val height = maxY - minY

        // Dot
        if (pathLength < 20f) return ShapeType.Dot

        // Circle
        if (startEndDist < 15f && abs(width - height) < 20f) {
            return ShapeType.Circle
        }

        // Line
        val lineError = averageDistanceFromLine(points, start, end)
        if (lineError < 10f) return ShapeType.Line

        return ShapeType.Unknown
    }

    private fun totalDistance(points: List<Offset>): Float {
        var dist = 0f
        for (i in 1 until points.size) {
            dist += distance(points[i-1], points[i])
        }
        return dist
    }

    private fun distance(a: Offset, b: Offset): Float {
        val dx = a.x - b.x
        val dy = a.y - b.y
        return sqrt(dx*dx + dy*dy)
    }

    private fun averageDistanceFromLine(points: List<Offset>, start: Offset, end: Offset): Float {
        val lineLength = distance(start, end)
        if (lineLength == 0f) return Float.MAX_VALUE
        return points.map { point ->
            // perpendicular distance from point to line
            abs((end.y - start.y) * point.x - (end.x - start.x) * point.y + end.x*start.y - end.y*start.x) / lineLength
        }.average().toFloat()
    }
}
