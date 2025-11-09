package com.example.zoroastervers.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class Bookmark(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val episodeId: String,
    val positionMillis: Long,
    val title: String,
    val timestamp: Long,
    val note: String? = null
)
