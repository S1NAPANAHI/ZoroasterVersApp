package com.example.zoroastervers.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.zoroastervers.data.local.entity.BookmarkType
import androidx.room.Index
import androidx.room.ForeignKey
import com.example.zoroastervers.network.model.Chapter

/**
 * Enhanced bookmark system with categories and notes
 */
@Entity(
    tableName = "bookmarks",
    indices = [
        Index(value = ["chapterId"]),
        Index(value = ["userId"]),
        Index(value = ["categoryId"]),
        Index(value = ["createdAt"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = Chapter::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ReadingBookmark(
    @PrimaryKey
    val id: String,
    val chapterId: String,
    val userId: String,
    val position: Int, // Character position in text
    val verseNumber: Int? = null,
    val title: String,
    val note: String = "",
    val type: BookmarkType, // New field
    val tags: List<String> = emptyList(), // New field
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isPrivate: Boolean = true
)

/**
 * Enhanced highlight system with different types and sharing
 */
@Entity(
    tableName = "highlights",
    indices = [
        Index(value = ["chapterId"]),
        Index(value = ["userId"]),
        Index(value = ["categoryId"]),
        Index(value = ["createdAt"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = Chapter::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ReadingHighlight(
    @PrimaryKey
    val id: String,
    val chapterId: String,
    val userId: String,
    val verseNumber: Int,
    val startPosition: Int,
    val endPosition: Int,
    val selectedText: String,
    val note: String = "",
    val categoryId: String? = null,
    val color: Int = HighlightColor.YELLOW.color.toArgb(),
    val highlightType: HighlightType = HighlightType.PERSONAL,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isShared: Boolean = false
)

/**
 * Categories for organizing bookmarks and highlights
 */
@Entity(
    tableName = "bookmark_categories",
    indices = [Index(value = ["userId"])]
)
data class BookmarkCategory(
    @PrimaryKey
    val id: String,
    val userId: String,
    val name: String,
    val color: Int = HighlightColor.BLUE.color.toArgb(),
    val icon: String = "bookmark", // Material icon name
    val description: String = "",
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Study notes associated with verses or chapters
 */
@Entity(
    tableName = "study_notes",
    indices = [
        Index(value = ["chapterId"]),
        Index(value = ["userId"]),
        Index(value = ["createdAt"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = Chapter::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class StudyNote(
    @PrimaryKey
    val id: String,
    val chapterId: String,
    val userId: String,
    val verseNumber: Int? = null,
    val title: String,
    val content: String,
    val tags: List<String> = emptyList(),
    val isPrivate: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class HighlightType {
    PERSONAL,
    STUDY,
    QUESTION,
    IMPORTANT,
    REFLECTION
}

/**
 * Data class for combined bookmark/highlight data with metadata
 */
data class BookmarkWithDetails(
    val bookmark: ReadingBookmark,
    val chapterTitle: String,
    val verseText: String? = null,
    val category: BookmarkCategory? = null
)

data class HighlightWithDetails(
    val highlight: ReadingHighlight,
    val chapterTitle: String,
    val category: BookmarkCategory? = null
)
