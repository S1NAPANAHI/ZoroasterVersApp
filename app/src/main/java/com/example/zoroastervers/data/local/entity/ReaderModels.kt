package com.example.zoroastervers.data.local.entity

import com.example.zoroastervers.data.model.HighlightColor

data class ReadingSession(
    val chapterId: String,
    val startTime: Long,
    val readingTimeMinutes: Int,
    val versesRead: Int,
    val wordsPerMinute: Int = 0,
    val chapterProgress: Float = 0f,
    val streakDays: Int = 0
)

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val currentPosition: Int = 0,
    val duration: Long = 0L,
    val playbackSpeed: Float = 1.0f
)

data class Bookmark(
    val chapterId: String,
    val verseIndex: Int,
    val type: BookmarkType,
    val note: String,
    val tags: List<String>,
    val timestamp: Long
)

enum class BookmarkType {
    STANDARD,
    PRAYER,
    STUDY,
    REFERENCE,
    HIGHLIGHT,
    NOTE
}
