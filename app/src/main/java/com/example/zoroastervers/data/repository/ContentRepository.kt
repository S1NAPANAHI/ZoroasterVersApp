package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.model.Content
import com.example.zoroastervers.data.model.ContentStats
import com.example.zoroastervers.data.model.NewContent
import com.example.zoroastervers.ui.author.upload.UploadType
import com.example.zoroastervers.ui.model.LibraryItem
import kotlinx.coroutines.flow.Flow

interface ContentRepository {
    suspend fun createContent(content: NewContent): String
    suspend fun updateContent(contentId: String, updates: Map<String, Any>): Boolean
    suspend fun deleteContent(contentId: String): Boolean
    suspend fun getAuthorContent(authorId: String): Flow<List<Content>>
    suspend fun getContent(contentId: String): Content?
    suspend fun getContentStats(contentId: String): ContentStats
    suspend fun publishContent(contentId: String): Boolean
    suspend fun incrementViews(contentId: String): Boolean
    suspend fun addBookToLibrary(book: LibraryItem): Boolean
}