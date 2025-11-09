package com.example.zoroastervers.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.zoroastervers.data.model.ListeningProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface ListeningProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListeningProgress(progress: ListeningProgress): Long

    @Query("SELECT * FROM listening_progress WHERE userId = :userId ORDER BY lastListenedAt DESC")
    fun getListeningProgressForUser(userId: String): Flow<List<ListeningProgress>>

    @Query("SELECT * FROM listening_progress WHERE userId = :userId AND episodeId = :episodeId LIMIT 1")
    suspend fun getListeningProgressForEpisode(userId: String, episodeId: String): ListeningProgress?

    @Query("DELETE FROM listening_progress WHERE episodeId = :episodeId AND userId = :userId")
    suspend fun deleteListeningProgress(episodeId: String, userId: String): Int
}
