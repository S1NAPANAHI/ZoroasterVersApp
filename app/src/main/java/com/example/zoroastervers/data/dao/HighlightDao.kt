package com.example.zoroastervers.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.zoroastervers.data.local.entity.Highlight

@Dao
interface HighlightDao {
    @Query("SELECT * FROM highlights")
    suspend fun getAllHighlights(): List<Highlight>

    @Query("SELECT * FROM highlights WHERE chapterId = :chapterId")
    suspend fun getHighlightsByChapter(chapterId: String): List<Highlight>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: Highlight): Long

    @Update
    suspend fun updateHighlight(highlight: Highlight): Int

    @Query("DELETE FROM highlights WHERE chapterId = :chapterId AND verseIndex = :verseIndex AND startIndex = :startIndex")
    suspend fun deleteHighlight(chapterId: String, verseIndex: Int, startIndex: Int): Int
}
