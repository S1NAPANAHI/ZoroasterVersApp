package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.local.entity.Chapter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChapterRepository @Inject constructor() {

    // Dummy data for chapters
    private val chapters = listOf(
        Chapter(
            id = "chapter_1",
            title = "Chapter 1: The Divine Calling",
            content = "This is the content of Chapter 1. It speaks of the divine calling and the beginning of the journey. Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat.",
            verses = emptyList(),
            previousChapterId = null,
            nextChapterId = "chapter_2",
            wordCount = 100
        ),
        Chapter(
            id = "chapter_2",
            title = "Chapter 2: Vision of Ahura Mazda",
            content = "This is the content of Chapter 2. A profound vision of Ahura Mazda is revealed, guiding the path forward. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum.",
            verses = emptyList(),
            previousChapterId = "chapter_1",
            nextChapterId = "chapter_3",
            wordCount = 120
        ),
        Chapter(
            id = "chapter_3",
            title = "Chapter 3: The Sacred Fire",
            content = "This is the content of Chapter 3. The sacred fire is kindled, symbolizing purity and divine presence. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur.",
            verses = emptyList(),
            previousChapterId = "chapter_2",
            nextChapterId = null, // Last chapter for now
            wordCount = 90
        )
    )

    fun getChapterById(chapterId: String): Chapter? {
        return chapters.find { it.id == chapterId }
    }

    fun getPreviousChapter(currentChapterId: String): Chapter? {
        val currentIndex = chapters.indexOfFirst { it.id == currentChapterId }
        return if (currentIndex > 0) chapters[currentIndex - 1] else null
    }

    fun getNextChapter(currentChapterId: String): Chapter? {
        val currentIndex = chapters.indexOfFirst { it.id == currentChapterId }
        return if (currentIndex != -1 && currentIndex < chapters.size - 1) chapters[currentIndex + 1] else null
    }
}
