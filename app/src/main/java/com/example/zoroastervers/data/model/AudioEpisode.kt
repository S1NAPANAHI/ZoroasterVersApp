package com.example.zoroastervers.data.model

data class AudioEpisode(
    val id: String,
    val seriesId: String,
    val title: String,
    val description: String,
    val audioUrl: String,
    val durationMillis: Long,
    val releaseDate: String,
    val episodeNumber: Int,
    val scriptText: String? = null
)
