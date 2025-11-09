package com.example.zoroastervers.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.zoroastervers.data.local.entity.Chapter

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters")
    suspend fun getAllChapters(): List<Chapter>

    @Query("SELECT * FROM chapters WHERE id = :id")
    suspend fun getChapterById(id: String): Chapter?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: Chapter): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<Chapter>): List<Long>

    @Update
    suspend fun updateChapter(chapter: Chapter): Int

    @Query("DELETE FROM chapters WHERE id = :id")
    suspend fun deleteChapter(id: String): Int
}
