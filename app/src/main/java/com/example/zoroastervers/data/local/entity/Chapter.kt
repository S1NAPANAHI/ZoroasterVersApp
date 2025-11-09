package com.example.zoroastervers.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chapters")
data class Chapter(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val verses: List<String>,
    val tags: List<String> = emptyList(),
    val previousChapterId: String?,
    val nextChapterId: String?,
    val wordCount: Int = content.split(" ").count() // Calculate word count from content
)