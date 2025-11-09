package com.example.zoroastervers.data.remote

import com.example.zoroastervers.data.model.Audiobook
import com.example.zoroastervers.data.model.AudioEpisode
import com.example.zoroastervers.network.ContentApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioNetworkDataSource @Inject constructor(
    private val contentApiService: ContentApiService
) {
    suspend fun getAudiobooks(): List<Audiobook> {
        return contentApiService.getAudiobooks()
    }

    suspend fun getAudiobookById(id: String): Audiobook {
        return contentApiService.getAudiobookById(id)
    }

    suspend fun getEpisodesBySeriesId(seriesId: String): List<AudioEpisode> {
        return contentApiService.getEpisodesBySeriesId(seriesId)
    }

    suspend fun getEpisodeById(id: String): AudioEpisode {
        return contentApiService.getEpisodeById(id)
    }
}