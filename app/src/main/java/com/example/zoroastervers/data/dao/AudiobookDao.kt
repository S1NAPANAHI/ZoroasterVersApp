package com.example.zoroastervers.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.zoroastervers.data.local.entity.Audiobook
import kotlinx.coroutines.flow.Flow

@Dao
interface AudiobookDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudiobook(audiobook: Audiobook): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAudiobooks(audiobooks: List<Audiobook>): List<Long>

    @Query("SELECT * FROM audiobooks WHERE id = :audiobookId")
    fun getAudiobook(audiobookId: String): Flow<Audiobook?>

    @Query("SELECT * FROM audiobooks")
    fun getAllAudiobooks(): Flow<List<Audiobook>>

    @Update
    suspend fun updateAudiobook(audiobook: Audiobook): Int

    @Query("DELETE FROM audiobooks WHERE id = :audiobookId")
    suspend fun deleteAudiobook(audiobookId: String): Int
}