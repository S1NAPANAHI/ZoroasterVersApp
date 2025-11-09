package com.example.zoroastervers.data.model

import com.example.zoroastervers.ui.author.upload.UploadType
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class Content(
    val id: String,
    val authorId: String,
    val type: UploadType,
    val title: String,
    val description: String,
    val tags: List<String>,
    val language: String,
    val mature: Boolean,
    val series: String? = null,
    val episode: String? = null,
    val primaryUrl: String,
    val coverUrl: String? = null,
    val transcriptUrl: String? = null,
    val status: ContentStatus,
    val createdAt: String,
    val updatedAt: String,
    val publishedAt: String? = null,
    val views: Int = 0,
    val duration: Long? = null // in seconds for audio content
)

@Serializable
data class NewContent(
    val type: UploadType,
    val title: String,
    val description: String,
    val tags: List<String>,
    val language: String,
    val mature: Boolean,
    val series: String? = null,
    val episode: String? = null,
    val primaryUrl: String,
    val coverUrl: String? = null,
    val transcriptUrl: String? = null,
    val duration: Long? = null
)

@Serializable
data class ContentStats(
    val contentId: String,
    val views: Int,
    val likes: Int,
    val comments: Int,
    val shares: Int,
    val downloads: Int
)

enum class ContentStatus {
    DRAFT, PROCESSING, PUBLISHED, ARCHIVED
}
