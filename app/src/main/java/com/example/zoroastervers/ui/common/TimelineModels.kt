package com.example.zoroastervers.ui.common

import androidx.compose.ui.graphics.Color

data class Timeline(
    val events: List<TimelineEvent>
)

data class TimelineEvent(
    val id: String,
    val title: String,
    val color: Color,
    val icon: Int? = null, // optional drawable (e.g., character sigil)
    val subEvents: List<SubEvent> = emptyList(),
    val character: CharacterTheme? = null
)

data class SubEvent(
    val id: String,
    val title: String,
    val description: String? = null,
    val colorOverride: Color? = null, // optional different color for the branch
    val chapterId: String? = null, // Link to a specific chapter for reading progress
    val details: List<String> = emptyList()
)

data class CharacterTheme(
    val name: String,
    val color: Color,
    val icon: Int, // drawable resource
    val lineStyle: LineStyle
)

enum class LineStyle { SMOOTH, ANGULAR, WAVY, LOOPING }
