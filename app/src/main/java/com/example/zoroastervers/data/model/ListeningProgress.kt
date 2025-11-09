package com.example.zoroastervers.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "listening_progress")
data class ListeningProgress(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String, // Assuming a user ID for multi-user support or guest sessions
    val episodeId: String,
    val currentPositionMillis: Long,
    val totalDurationMillis: Long,
    val lastListenedAt: Long = System.currentTimeMillis()
)
