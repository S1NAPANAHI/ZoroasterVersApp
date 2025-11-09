package com.example.zoroastervers.domain.usecase

import com.example.zoroastervers.data.local.entity.Chapter
import com.example.zoroastervers.data.repository.ChapterRepository
import javax.inject.Inject

class GetChapterUseCase @Inject constructor(
    private val chapterRepository: ChapterRepository
) {
    operator fun invoke(chapterId: String): Result<Chapter> {
        val chapter = chapterRepository.getChapterById(chapterId)
        return if (chapter != null) {
            Result.success(chapter) // Assuming always has access for now
        } else {
            Result.failure(Exception("Chapter not found"))
        }
    }
}
