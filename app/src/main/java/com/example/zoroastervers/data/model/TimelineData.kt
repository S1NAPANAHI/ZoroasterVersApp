package com.example.zoroastervers.data.model

data class TimelineEvent(
    val id: String,
    val title: String,
    val description: String,
    val yearRange: String, // e.g., "Years 1-3000"
    val subEvents: List<String> = emptyList() // For future sub-events
)

data class TimelineAge(
    val id: String,
    val title: String,
    val yearRange: String, // e.g., "Years 1-3000"
    val events: List<TimelineEvent>
)