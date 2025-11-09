package com.example.zoroastervers.network

import com.example.zoroastervers.data.model.AppUpdate
import com.example.zoroastervers.data.model.Audiobook
import com.example.zoroastervers.data.model.AudioEpisode
import com.example.zoroastervers.network.model.Chapter
import com.example.zoroastervers.network.model.Verse
import retrofit2.http.GET
import retrofit2.http.Path

interface ContentApiService {
    @GET("app_updates")
    suspend fun getUpdates(): List<AppUpdate>

    @GET("chapters")
    suspend fun getChapters(): List<Chapter>

    @GET("chapters/{chapterId}/verses")
    suspend fun getVerses(@Path("chapterId") chapterId: String): List<Verse>

    @GET("audiobooks")
    suspend fun getAudiobooks(): List<Audiobook>

    @GET("audiobooks/{id}")
    suspend fun getAudiobookById(@Path("id") id: String): Audiobook

    @GET("audiobooks/{seriesId}/episodes")
    suspend fun getEpisodesBySeriesId(@Path("seriesId") seriesId: String): List<AudioEpisode>

    @GET("episodes/{id}")
    suspend fun getEpisodeById(@Path("id") id: String): AudioEpisode
}
