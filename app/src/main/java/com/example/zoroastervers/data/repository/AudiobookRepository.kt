package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.local.entity.Audiobook
import com.example.zoroastervers.data.dao.AudiobookDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudiobookRepository @Inject constructor(
    private val audiobookDao: AudiobookDao
) {

    suspend fun insertAudiobook(audiobook: Audiobook) {
        audiobookDao.insertAudiobook(audiobook)
    }

    suspend fun insertAllAudiobooks(audiobooks: List<Audiobook>) {
        audiobookDao.insertAllAudiobooks(audiobooks)
    }

    fun getAudiobook(audiobookId: String): Flow<Audiobook?> {
        return audiobookDao.getAudiobook(audiobookId)
    }

    fun getAllAudiobooks(): Flow<List<Audiobook>> {
        return audiobookDao.getAllAudiobooks()
    }

    suspend fun updateAudiobook(audiobook: Audiobook) {
        audiobookDao.updateAudiobook(audiobook)
    }

    suspend fun deleteAudiobook(audiobookId: String) {
        audiobookDao.deleteAudiobook(audiobookId)
    }
}
