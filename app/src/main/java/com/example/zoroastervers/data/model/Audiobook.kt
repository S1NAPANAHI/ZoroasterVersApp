package com.example.zoroastervers.data.model

enum class AudioType { AUDIOBOOK, PODCAST }

data class Audiobook(
    val id: String,
    val title: String,
    val description: String,
    val coverArtUrl: String,
    val author: String,
    val narrator: String,
    val category: String,
    val totalDurationMillis: Long,
    val isPremium: Boolean,
    val episodeIds: List<String>,
    val type: AudioType = AudioType.AUDIOBOOK,
    val chapters: List<AudioChapter> = emptyList(),
    val characterSlugs: List<String> = emptyList(),
    val coverImageUrl: String? = null,
    val audioFileUrl: String? = null,
    val scriptText: String? = null
)

data class AudioChapter(
    val id: String, // Added for chapter identification
    val title: String,
    val description: String,
    val durationMillis: Long,
    val startTime: Long = 0L, // Added for chapter navigation
    val endTime: Long = 0L,   // Added for chapter navigation
    val coverArtUrl: String? = null,
    val scriptText: String? = null
)
