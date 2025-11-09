package com.example.zoroastervers.ui.reader

data class ReadingSessionState(
    val chapterId: String,
    val userId: String,
    val startTime: Long,
    val startPosition: Int,
    val currentPosition: Int,
    val totalWords: Int
)
