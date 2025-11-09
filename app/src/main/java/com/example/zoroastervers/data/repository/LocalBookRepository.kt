package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.local.LocalBook
import kotlinx.coroutines.flow.Flow

interface LocalBookRepository {
    fun getRecentlyReadLocalBooks(limit: Int): Flow<List<LocalBook>>
    fun getAllLocalBooks(): Flow<List<LocalBook>>
    fun getAllLocalCategories(): Flow<List<String>>
    suspend fun addLocalBook(book: LocalBook)
    suspend fun updateLocalBook(book: LocalBook)
    suspend fun deleteLocalBook(bookId: Long)
}
