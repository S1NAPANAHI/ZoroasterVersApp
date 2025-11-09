package com.example.zoroastervers.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "local_books")
data class LocalBook(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val author: String,
    val filePath: String, // URI or absolute path to the local file
    val coverImagePath: String? = null, // URI or absolute path to local cover image
    val lastReadPosition: Long = 0, // Last read position in milliseconds or chapter index
    val lastReadDate: Instant = Instant.now(),
    val isAudiobook: Boolean = false,
    val totalDuration: Long = 0, // For audiobooks, in milliseconds
    val currentProgress: Float = 0f, // 0.0 to 1.0
    val category: String = "Uncategorized", // User-defined category/folder
    val addedDate: Instant = Instant.now()
)