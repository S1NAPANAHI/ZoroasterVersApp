package com.example.zoroastervers.domain.usecase

import com.example.zoroastervers.data.repository.ReadingProgressRepository
import javax.inject.Inject

class UpdateReadingProgressUseCase @Inject constructor(
    private val readingProgressRepository: ReadingProgressRepository
) {
    suspend operator fun invoke(chapterId: String, progressPercentage: Int, currentScrollPosition: Float, readingTimeMinutes: Int) {
        readingProgressRepository.updateReadingProgress(chapterId, progressPercentage, currentScrollPosition, readingTimeMinutes)
    }
}
