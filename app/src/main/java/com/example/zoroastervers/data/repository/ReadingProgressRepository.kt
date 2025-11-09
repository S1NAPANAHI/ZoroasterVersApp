package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.local.entity.ReadingProgress
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class ReadingProgressRepository @Inject constructor() {

    private val _readingProgress = MutableStateFlow<List<ReadingProgress>>(emptyList())
    val readingProgress: Flow<List<ReadingProgress>> = _readingProgress.asStateFlow()

    suspend fun getChapterProgress(chapterId: String): ReadingProgress? {
        return _readingProgress.value.find { it.chapterId == chapterId }
    }

    suspend fun updateReadingProgress(chapterId: String, progressPercentage: Int, currentScrollPosition: Float, readingTimeMinutes: Int) {
        val currentList = _readingProgress.value.toMutableList()
        val existingProgress = currentList.find { it.chapterId == chapterId }

        if (existingProgress != null) {
            val updatedProgress = existingProgress.copy(
                progressPercentage = progressPercentage,
                currentScrollPosition = currentScrollPosition,
                readingTimeMinutes = readingTimeMinutes
            )
            _readingProgress.value = currentList.map { if (it.chapterId == chapterId) updatedProgress else it }
        } else {
            val newProgress = ReadingProgress(
                id = "rp_${chapterId}", // Dummy ID
                userId = "user_1", // Dummy User ID
                chapterId = chapterId,
                progressPercentage = progressPercentage,
                currentScrollPosition = currentScrollPosition,
                readingTimeMinutes = readingTimeMinutes
            )
            _readingProgress.value = currentList + newProgress
        }
    }

    suspend fun getRecentProgress(): List<ReadingProgress> {
        return _readingProgress.value.sortedByDescending { it.lastReadAt } // Assuming lastReadAt exists in ReadingProgress
    }
}
