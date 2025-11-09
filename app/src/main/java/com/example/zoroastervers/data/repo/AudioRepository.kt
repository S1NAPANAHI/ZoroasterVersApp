package com.example.zoroastervers.data.repo

import com.example.zoroastervers.data.model.Audiobook
import com.example.zoroastervers.data.model.AudioEpisode
import com.example.zoroastervers.data.model.ListeningProgress
import com.example.zoroastervers.data.model.Bookmark
import kotlinx.coroutines.flow.Flow

interface AudioRepository {
    suspend fun getAudiobooks(): List<Audiobook>
    suspend fun getAudiobookById(id: String): Audiobook?
    suspend fun getEpisodesBySeriesId(seriesId: String): List<AudioEpisode>
    suspend fun getEpisodeById(id: String): AudioEpisode?
    suspend fun saveListeningProgress(progress: ListeningProgress): Long
    fun getListeningProgressForUser(userId: String): Flow<List<ListeningProgress>>
    suspend fun getListeningProgressForEpisode(userId: String, episodeId: String): ListeningProgress?
    suspend fun saveBookmark(bookmark: Bookmark): Long
    suspend fun deleteBookmark(bookmark: Bookmark): Int
    fun getBookmarksForEpisode(userId: String, episodeId: String): Flow<List<Bookmark>>
}
