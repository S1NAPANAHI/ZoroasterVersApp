package com.example.zoroastervers.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audiobooks")
data class Audiobook(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val narrator: String? = null,
    val description: String? = null,
    val coverImageUrl: String? = null,
    val audioFileUrl: String,
    val totalDurationMillis: Long,
    val chapters: List<AudioChapter> = emptyList(),
    val characterSlugs: List<String> = emptyList(),
    val scriptText: String? = null
)

data class AudioChapter(
    val id: String,
    val title: String,
    val startTimeMillis: Long,
    val durationMillis: Long
)