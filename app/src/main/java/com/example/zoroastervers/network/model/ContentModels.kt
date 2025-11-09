package com.example.zoroastervers.network.model

import com.google.gson.annotations.SerializedName

/**
 * Data models for content from Webcite backend
 */

// Main library item (book/publication)
data class Book(
    val id: String,
    val title: String,
    val slug: String,
    val description: String?,
    @SerializedName("cover_image_url")
    val coverImageUrl: String?,
    val author: String,
    @SerializedName("publication_date")
    val publicationDate: String?,
    val status: String, // published, draft, etc.
    @SerializedName("is_free")
    val isFree: Boolean,
    @SerializedName("subscription_tier_required")
    val subscriptionTierRequired: String?,
    val price: Double?,
    val currency: String?,
    val volumes: List<Volume>? = null,
    @SerializedName("total_chapters")
    val totalChapters: Int = 0,
    @SerializedName("total_words")
    val totalWords: Int = 0,
    @SerializedName("estimated_read_time")
    val estimatedReadTime: Int = 0
)

// Volume within a book
data class Volume(
    val id: String,
    @SerializedName("book_id")
    val bookId: String,
    val title: String,
    val slug: String,
    @SerializedName("volume_number")
    val volumeNumber: Int,
    val description: String?,
    @SerializedName("cover_image_url")
    val coverImageUrl: String?,
    val chapters: List<Chapter>? = null,
    @SerializedName("chapter_count")
    val chapterCount: Int = 0,
    val status: String
)

// Individual chapter
data class Chapter(
    val id: String,
    @SerializedName("volume_id")
    val volumeId: String?,
    @SerializedName("book_id")
    val bookId: String,
    val title: String,
    val slug: String,
    @SerializedName("chapter_number")
    val chapterNumber: Int,
    val content: String?,
    @SerializedName("plain_content")
    val plainContent: String?,
    val summary: String?,
    @SerializedName("word_count")
    val wordCount: Int,
    @SerializedName("estimated_read_time")
    val estimatedReadTime: Int,
    @SerializedName("published_at")
    val publishedAt: String?,
    val status: String,
    @SerializedName("is_free")
    val isFree: Boolean,
    @SerializedName("subscription_tier_required")
    val subscriptionTierRequired: String?,
    @SerializedName("has_access")
    val hasAccess: Boolean = false,
    @SerializedName("access_denied_reason")
    val accessDeniedReason: String?
)

// Character information
data class Character(
    val id: String,
    val name: String,
    val slug: String,
    val description: String?,
    @SerializedName("profile_image_url")
    val profileImageUrl: String?,
    val biography: String?,
    val occupation: String?,
    @SerializedName("birth_date")
    val birthDate: String?,
    @SerializedName("death_date")
    val deathDate: String?,
    val significance: String?,
    @SerializedName("related_books")
    val relatedBooks: List<String>? = null, // List of book IDs
    @SerializedName("related_chapters")
    val relatedChapters: List<String>? = null, // List of chapter IDs
    @SerializedName("timeline_events")
    val timelineEvents: List<TimelineEvent>? = null
)

// Timeline event for characters
data class TimelineEvent(
    val id: String,
    @SerializedName("character_id")
    val characterId: String,
    val title: String,
    val description: String?,
    val date: String, // ISO date string
    @SerializedName("date_precision")
    val datePrecision: String, // year, month, day
    val location: String?,
    @SerializedName("event_type")
    val eventType: String, // birth, death, achievement, etc.
    val significance: String?,
    @SerializedName("related_chapters")
    val relatedChapters: List<String>? = null
)

// Individual verse
data class Verse(
    val id: String,
    @SerializedName("chapter_id")
    val chapterId: String,
    val content: String,
    @SerializedName("verse_number")
    val verseNumber: Int,
    val audioUrl: String?,
    val imageUrl: String?,
    val videoUrl: String?
)

// Reading progress tracking
data class ReadingProgress(
    val id: String,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("book_id")
    val bookId: String?,
    @SerializedName("chapter_id")
    val chapterId: String?,
    @SerializedName("progress_percentage")
    val progressPercentage: Int,
    val completed: Boolean,
    @SerializedName("last_read_at")
    val lastReadAt: String, // ISO timestamp
    @SerializedName("reading_time_minutes")
    val readingTimeMinutes: Int,
    @SerializedName("current_scroll_position")
    val currentScrollPosition: Float,
    val bookmarks: List<Bookmark>? = null,
    val notes: String?
)

// Bookmark within content
data class Bookmark(
    val id: String,
    @SerializedName("chapter_id")
    val chapterId: String,
    val position: Int, // Character position or paragraph number
    val note: String?,
    @SerializedName("created_at")
    val createdAt: String
)

// API Response wrappers
data class BooksResponse(
    val books: List<Book>,
    val total: Int,
    val page: Int,
    @SerializedName("per_page")
    val perPage: Int
)

data class CharactersResponse(
    val characters: List<Character>,
    val total: Int
)

data class ReadingProgressResponse(
    @SerializedName("reading_progress")
    val readingProgress: List<ReadingProgress>
)

// Request models
data class UpdateReadingProgressRequest(
    @SerializedName("book_id")
    val bookId: String?,
    @SerializedName("chapter_id")
    val chapterId: String?,
    @SerializedName("progress_percentage")
    val progressPercentage: Int,
    val completed: Boolean,
    @SerializedName("reading_time_minutes")
    val readingTimeMinutes: Int,
    @SerializedName("current_scroll_position")
    val currentScrollPosition: Float,
    val notes: String?
)

data class CreateBookmarkRequest(
    @SerializedName("chapter_id")
    val chapterId: String,
    val position: Int,
    val note: String?
)

// UI-specific models for display
data class LibraryItem(
    val id: String,
    val title: String,
    val author: String,
    val coverImageUrl: String?,
    val progress: Int, // 0-100
    val totalChapters: Int,
    val readChapters: Int,
    val lastReadAt: String?,
    val estimatedReadTime: Int,
    val isFree: Boolean,
    val hasAccess: Boolean,
    val subscriptionRequired: String?
) {
    companion object {
        fun fromBook(book: Book, progress: ReadingProgress? = null): LibraryItem {
            return LibraryItem(
                id = book.id,
                title = book.title,
                author = book.author,
                coverImageUrl = book.coverImageUrl,
                progress = progress?.progressPercentage ?: 0,
                totalChapters = book.totalChapters,
                readChapters = if (progress?.completed == true) book.totalChapters else 0,
                lastReadAt = progress?.lastReadAt,
                estimatedReadTime = book.estimatedReadTime,
                isFree = book.isFree,
                hasAccess = true, // Will be determined by API
                subscriptionRequired = book.subscriptionTierRequired
            )
        }
    }
}

// Character display model
data class CharacterDisplayItem(
    val id: String,
    val name: String,
    val slug: String,
    val description: String,
    val profileImageUrl: String?,
    val significance: String?,
    val birthDate: String?,
    val deathDate: String?,
    val relatedBooksCount: Int
) {
    companion object {
        fun fromCharacter(character: Character): CharacterDisplayItem {
            return CharacterDisplayItem(
                id = character.id,
                name = character.name,
                slug = character.slug,
                description = character.description ?: character.biography ?: "No description available",
                profileImageUrl = character.profileImageUrl,
                significance = character.significance,
                birthDate = character.birthDate,
                deathDate = character.deathDate,
                relatedBooksCount = character.relatedBooks?.size ?: 0
            )
        }
    }
}