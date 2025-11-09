package com.example.zoroastervers.ui.author

data class PublishedContent(
    val id: String,
    val title: String,
    val type: ContentType,
    val views: Int,
    val publishedDate: String,
    val status: ContentStatus,
    val thumbnailUrl: String? = null,
    val description: String? = null,
    val likes: Int = 0,
    val comments: Int = 0
)

enum class ContentType {
    EBOOK, AUDIOBOOK, PODCAST
}

enum class ContentStatus {
    PUBLISHED, DRAFT, PROCESSING
}
