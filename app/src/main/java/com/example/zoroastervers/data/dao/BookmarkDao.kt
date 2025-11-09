package com.example.zoroastervers.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.zoroastervers.data.model.Bookmark
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: Bookmark): Long

    @Delete
    suspend fun deleteBookmark(bookmark: Bookmark): Int

    @Query("SELECT * FROM bookmarks WHERE episodeId = :episodeId ORDER BY timestamp DESC")
    fun getBookmarksForAudio(episodeId: String): Flow<List<Bookmark>>

    @Query("SELECT * FROM bookmarks WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllBookmarksForUser(userId: String): Flow<List<Bookmark>>
}
