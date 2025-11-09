package com.example.zoroastervers.data

import androidx.compose.ui.geometry.Offset
import java.util.UUID

data class TimelineNode(
    val id: String = UUID.randomUUID().toString(),
    var position: Offset,
    val children: MutableList<TimelineNode> = mutableListOf(),
    val title: String = "", // Add title for display
    val timestamp: Long = System.currentTimeMillis() // Add timestamp
)

enum class ShapeType { Dot, Line, Circle, Unknown }
