package com.example.zoroastervers.media

import androidx.compose.runtime.mutableStateListOf
import com.example.zoroastervers.data.model.AudioChapter
import com.example.zoroastervers.data.model.Bookmark
import java.util.UUID

class AudioBookManager {
    private val _chapters = mutableStateListOf<AudioChapter>()
    val chapters: List<AudioChapter> = _chapters

    private val _bookmarks = mutableStateListOf<Bookmark>()
    val bookmarks: List<Bookmark> = _bookmarks

    fun loadChapters(chaptersList: List<AudioChapter>) {
        _chapters.clear()
        _chapters.addAll(chaptersList)
    }

    fun addBookmark(title: String, position: Long, note: String? = null): Bookmark {
        val currentChapter = findChapterAtPosition(position)
        val bookmark = Bookmark(
            userId = "", // Add a userId
            episodeId = currentChapter?.title ?: "", // Using title as ID for now
            positionMillis = position,
            title = title,
            timestamp = System.currentTimeMillis(),
            note = note
        )
        _bookmarks.add(bookmark)
        // TODO: Persist bookmarks to storage
        return bookmark
    }

    fun removeBookmark(bookmarkId: Long) {
        _bookmarks.removeAll { it.id == bookmarkId }
        // TODO: Persist bookmarks to storage
    }

    private fun findChapterAtPosition(position: Long): AudioChapter? {
        return chapters.find { position >= it.startTime && position <= it.endTime }
    }

    private fun formatTime(millis: Long): String {
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
}
