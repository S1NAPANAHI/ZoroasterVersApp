package com.example.zoroastervers.data.repository.impl

import com.example.zoroastervers.data.local.LocalBook
import com.example.zoroastervers.data.repository.LocalBookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class LocalBookRepositoryImpl @Inject constructor() : LocalBookRepository {
    override fun getRecentlyReadLocalBooks(limit: Int): Flow<List<LocalBook>> {
        return flowOf(emptyList())
    }

    override fun getAllLocalBooks(): Flow<List<LocalBook>> {
        return flowOf(emptyList())
    }

    override fun getAllLocalCategories(): Flow<List<String>> {
        return flowOf(emptyList())
    }

    override suspend fun addLocalBook(book: LocalBook) {
        // TODO: Implement
    }

    override suspend fun updateLocalBook(book: LocalBook) {
        // TODO: Implement
    }

    override suspend fun deleteLocalBook(bookId: Long) {
        // TODO: Implement
    }
}
