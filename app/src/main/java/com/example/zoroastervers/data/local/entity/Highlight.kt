package com.example.zoroastervers.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.zoroastervers.data.model.HighlightColor

@Entity(tableName = "highlights")
data class Highlight(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val chapterId: String,
    val verseIndex: Int,
    val startIndex: Int,
    val endIndex: Int,
    val color: HighlightColor,
    val note: String,
    val category: String,
    val timestamp: Long
)
