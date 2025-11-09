package com.example.zoroastervers.data.audiobook

import com.example.zoroastervers.data.model.AudioChapter
import com.example.zoroastervers.data.model.Audiobook
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudiobookRepository @Inject constructor() {

    fun getAudiobook(): Audiobook {
        val chapters = (1..8).map { chapterNumber ->
            AudioChapter(
                id = "chapter-$chapterNumber",
                title = "Chapter $chapterNumber",
                description = "This is a short description for chapter $chapterNumber.",
                durationMillis = 0,
                coverArtUrl = "https://picsum.photos/seed/madman/200/200?random=$chapterNumber"
            )
        }

        return Audiobook(
            id = "the-mad-man-and-the-sea",
            title = "The Mad Man and the Sea",
            description = "An old man, a young boy, and a giant fish. A story of perseverance and the human spirit.",
            coverArtUrl = "https://picsum.photos/seed/madman/1024/1024",
            author = "Ernest Hemingway (Parody)",
            narrator = "The Author",
            category = "Classic Fiction",
            totalDurationMillis = 0,
            isPremium = false,
            episodeIds = emptyList(),
            chapters = chapters,
            characterSlugs = listOf("santiago", "manolin", "the-marlin"),
            scriptText = null
        )
    }
}
