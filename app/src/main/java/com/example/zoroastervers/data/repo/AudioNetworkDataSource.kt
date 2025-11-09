package com.example.zoroastervers.data.repo

import com.example.zoroastervers.data.mock.AudioMockData
import com.example.zoroastervers.data.model.Audiobook
import com.example.zoroastervers.data.model.AudioEpisode
import javax.inject.Inject

class AudioNetworkDataSource @Inject constructor() {

    suspend fun getAudiobooks(): List<Audiobook> {
        // In a real app, this would fetch data from a remote API
        return AudioMockData.sampleAudiobooks
    }

    suspend fun getAudiobookById(id: String): Audiobook? {
        return AudioMockData.getAudiobookById(id)
    }

    suspend fun getEpisodesBySeriesId(seriesId: String): List<AudioEpisode> {
        return AudioMockData.getEpisodesBySeriesId(seriesId)
    }

    suspend fun getEpisodeById(id: String): AudioEpisode? {
        return AudioMockData.getEpisodeById(id)
    }
}