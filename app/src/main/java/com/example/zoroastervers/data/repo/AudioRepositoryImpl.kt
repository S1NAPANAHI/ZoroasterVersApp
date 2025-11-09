package com.example.zoroastervers.data.repo

import com.example.zoroastervers.data.dao.BookmarkDao
import com.example.zoroastervers.data.dao.ListeningProgressDao
import com.example.zoroastervers.data.model.Audiobook
import com.example.zoroastervers.data.model.AudioEpisode
import com.example.zoroastervers.data.model.Bookmark
import com.example.zoroastervers.data.model.ListeningProgress
import com.example.zoroastervers.data.remote.AudioNetworkDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AudioRepositoryImpl @Inject constructor(
    private val listeningProgressDao: ListeningProgressDao,
    private val bookmarkDao: BookmarkDao,
    private val audioNetworkDataSource: AudioNetworkDataSource
) : AudioRepository {

    override suspend fun getAudiobooks(): List<Audiobook> = withContext(Dispatchers.IO) {
        audioNetworkDataSource.getAudiobooks()
    }

    override suspend fun getAudiobookById(id: String): Audiobook? = withContext(Dispatchers.IO) {
        audioNetworkDataSource.getAudiobookById(id)
    }

    override suspend fun getEpisodesBySeriesId(seriesId: String): List<AudioEpisode> = withContext(Dispatchers.IO) {
        audioNetworkDataSource.getEpisodesBySeriesId(seriesId)
    }

    override suspend fun getEpisodeById(id: String): AudioEpisode? = withContext(Dispatchers.IO) {
        audioNetworkDataSource.getEpisodeById(id)
    }

    override suspend fun saveListeningProgress(progress: ListeningProgress): Long = withContext(Dispatchers.IO) {
        listeningProgressDao.insertListeningProgress(progress)
    }

    override fun getListeningProgressForUser(userId: String): Flow<List<ListeningProgress>> {
        return listeningProgressDao.getListeningProgressForUser(userId)
    }

    override suspend fun getListeningProgressForEpisode(userId: String, episodeId: String): ListeningProgress? = withContext(Dispatchers.IO) {
        listeningProgressDao.getListeningProgressForEpisode(userId, episodeId)
    }

    override suspend fun saveBookmark(bookmark: Bookmark): Long = withContext(Dispatchers.IO) {
        bookmarkDao.insertBookmark(bookmark)
    }

    override suspend fun deleteBookmark(bookmark: Bookmark): Int = withContext(Dispatchers.IO) {
        bookmarkDao.deleteBookmark(bookmark)
    }

    override fun getBookmarksForEpisode(userId: String, episodeId: String): Flow<List<Bookmark>> {
        return bookmarkDao.getBookmarksForAudio(episodeId)
    }
}