package com.example.zoroastervers.ui.model

import com.example.zoroastervers.network.model.Book
import com.example.zoroastervers.data.local.entity.ReadingProgress

/**
 * UI model for library items (books)
 */
data class LibraryItem(
    val id: String,
    val title: String,
    val author: String,
    val coverImageUrl: String?,
    val progress: Int, // Progress percentage (0-100)
    val totalChapters: Int,
    val readChapters: Int,
    val lastReadAt: String?,
    val estimatedReadTime: Int, // in minutes
    val isFree: Boolean,
    val hasAccess: Boolean,
    val subscriptionRequired: String?, // null if free, otherwise subscription tier
    val content: String? = null
) {
    companion object {
        /**
         * Create LibraryItem from Book and ReadingProgress
         */
        fun fromBook(book: Book, readingProgress: ReadingProgress?): LibraryItem {
            val progress = readingProgress?.progressPercentage ?: 0
            val totalChapters = book.volumes?.sumOf { it.chapters?.size ?: 0 } ?: 0
            val readChapters = if (readingProgress?.completed == true) totalChapters else (totalChapters * progress / 100)
            
            return LibraryItem(
                id = book.id,
                title = book.title,
                author = book.author,
                coverImageUrl = book.coverImageUrl,
                progress = progress,
                totalChapters = totalChapters,
                readChapters = readChapters,
                lastReadAt = readingProgress?.lastReadAt?.toString(),
                estimatedReadTime = book.estimatedReadTime ?: 0,
                isFree = book.isFree,
                hasAccess = true, // Default to true since Book model doesn't have hasAccess field
                subscriptionRequired = book.subscriptionTierRequired
            )
        }
    }
}