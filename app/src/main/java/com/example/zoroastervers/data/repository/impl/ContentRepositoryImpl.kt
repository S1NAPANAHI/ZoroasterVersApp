package com.example.zoroastervers.data.repository.impl

import com.example.zoroastervers.data.model.Content
import com.example.zoroastervers.data.model.ContentStats
import com.example.zoroastervers.data.model.ContentStatus
import com.example.zoroastervers.data.model.NewContent
import com.example.zoroastervers.data.repository.ContentRepository
import com.example.zoroastervers.ui.author.upload.UploadType
import com.example.zoroastervers.ui.model.LibraryItem
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.filter.FilterOperation
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresListDataFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContentRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : ContentRepository {

    private val contentTable = supabaseClient.from("content")
    private val statsTable = supabaseClient.from("content_stats")
    private val libraryTable = supabaseClient.from("library")

    override suspend fun createContent(content: NewContent): String {
        val contentId = UUID.randomUUID().toString()
        val userId = supabaseClient.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("User not authenticated")

        val now = Instant.now().toString()

        val contentRecord = buildJsonObject {
            put("id", contentId)
            put("author_id", userId)
            put("type", content.type.name.lowercase())
            put("title", content.title)
            put("description", content.description)
            put("tags", content.tags.toString()) // JSON array as string, or use jsonb
            put("language", content.language)
            put("mature", content.mature)
            content.series?.let { put("series", it) }
            content.episode?.let { put("episode", it) }
            put("primary_url", content.primaryUrl)
            content.coverUrl?.let { put("cover_url", it) }
            content.transcriptUrl?.let { put("transcript_url", it) }
            put("status", ContentStatus.DRAFT.name.lowercase())
            put("created_at", now)
            put("updated_at", now)
            content.duration?.let { put("duration", it) }
            put("views", 0)
        }

        contentTable.insert(contentRecord)

        // Initialize stats
        val statsRecord = buildJsonObject {
            put("content_id", contentId)
            put("views", 0)
            put("likes", 0)
            put("comments", 0)
            put("shares", 0)
            put("downloads", 0)
        }
        statsTable.insert(statsRecord)

        return contentId
    }

    override suspend fun updateContent(contentId: String, updates: Map<String, Any>): Boolean {
        return try {
            val updateJson = buildJsonObject {
                updates.forEach { (key, value) ->
                    put(key, anyToJsonElement(value))
                }
                put("updated_at", Instant.now().toString())
            }

            contentTable.update(updateJson) {
                filter { eq("id", contentId) }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun deleteContent(contentId: String): Boolean {
        return try {
            contentTable.delete {
                filter { eq("id", contentId) }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun getAuthorContent(authorId: String): Flow<List<Content>> {
        val channel = supabaseClient.channel("author-content-$authorId")

        return channel.postgresListDataFlow(
            schema = "public",
            table = "content",
            primaryKey = Content::id,
            filter = FilterOperation("author_id", FilterOperator.EQ, authorId)
        )
    }

    override suspend fun getContent(contentId: String): Content? {
        return try {
            val result = contentTable.select {
                filter { eq("id", contentId) }
            }.decodeSingle<Map<String, Any>>()

            mapToContent(result)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getContentStats(contentId: String): ContentStats {
        return try {
            val result = statsTable.select {
                filter { eq("content_id", contentId) }
            }.decodeSingle<Map<String, Any>>()

            ContentStats(
                contentId = result["content_id"] as String,
                views = (result["views"] as? Number)?.toInt() ?: 0,
                likes = (result["likes"] as? Number)?.toInt() ?: 0,
                comments = (result["comments"] as? Number)?.toInt() ?: 0,
                shares = (result["shares"] as? Number)?.toInt() ?: 0,
                downloads = (result["downloads"] as? Number)?.toInt() ?: 0
            )
        } catch (e: Exception) {
            ContentStats(contentId, 0, 0, 0, 0, 0)
        }
    }

    override suspend fun publishContent(contentId: String): Boolean {
        return updateContent(contentId, mapOf(
            "status" to ContentStatus.PUBLISHED.name.lowercase(),
            "published_at" to Instant.now().toString()
        ))
    }

    override suspend fun incrementViews(contentId: String): Boolean {
        return try {
            // Increment views in both tables
            contentTable.update(buildJsonObject { put("views", "views + 1") }) {
                filter { eq("id", contentId) }
            }

            statsTable.update(buildJsonObject { put("views", "views + 1") }) {
                filter { eq("content_id", contentId) }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun addBookToLibrary(book: LibraryItem): Boolean {
        return try {
            val userId = supabaseClient.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("User not authenticated")

            val libraryRecord = buildJsonObject {
                put("user_id", userId)
                put("content_id", book.id)
            }

            libraryTable.insert(libraryRecord)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun mapToContent(data: Map<String, Any>): Content {
        return Content(
            id = data["id"] as String,
            authorId = data["author_id"] as String,
            type = UploadType.valueOf((data["type"] as String).uppercase()),
            title = data["title"] as String,
            description = data["description"] as String,
            tags = parseTagsString(data["tags"] as? String),
            language = data["language"] as String,
            mature = data["mature"] as Boolean,
            series = data["series"] as? String,
            episode = data["episode"] as? String,
            primaryUrl = data["primary_url"] as String,
            coverUrl = data["cover_url"] as? String,
            transcriptUrl = data["transcript_url"] as? String,
            status = ContentStatus.valueOf((data["status"] as String).uppercase()),
            createdAt = data["created_at"] as String,
            updatedAt = data["updated_at"] as String,
            publishedAt = data["published_at"] as? String,
            views = (data["views"] as? Number)?.toInt() ?: 0,
            duration = (data["duration"] as? Number)?.toLong()
        )
    }

    private fun parseTagsString(tagsString: String?): List<String> {
        // Simple parsing - in production, use proper JSON parsing
        return tagsString?.let {
            it.removeSurrounding("[", "]").split(",").map { tag -> tag.trim() }
        } ?: emptyList()
    }

    private fun anyToJsonElement(value: Any): JsonElement {
        return when (value) {
            is String -> JsonPrimitive(value)
            is Number -> JsonPrimitive(value)
            is Boolean -> JsonPrimitive(value)
            else -> JsonPrimitive(value.toString())
        }
    }
}
