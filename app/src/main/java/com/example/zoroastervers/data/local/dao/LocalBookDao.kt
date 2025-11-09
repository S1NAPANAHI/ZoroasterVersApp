package com.example.zoroastervers.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.zoroastervers.data.local.LocalBook
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalBookDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: LocalBook): Long

    @Update
    suspend fun updateBook(book: LocalBook): Int

    @Query("DELETE FROM local_books WHERE id = :bookId")
    suspend fun deleteBook(bookId: Long): Int

    @Query("SELECT * FROM local_books WHERE id = :bookId")
    fun getBookById(bookId: Long): Flow<LocalBook?>

    @Query("SELECT * FROM local_books ORDER BY lastReadDate DESC")
    fun getAllBooks(): Flow<List<LocalBook>>

    @Query("SELECT * FROM local_books ORDER BY lastReadDate DESC LIMIT :limit")
    fun getRecentlyReadBooks(limit: Int): Flow<List<LocalBook>>

    @Query("SELECT * FROM local_books WHERE category = :category ORDER BY addedDate DESC")
    fun getBooksByCategory(category: String): Flow<List<LocalBook>>

    @Query("SELECT DISTINCT category FROM local_books ORDER BY category ASC")
    fun getAllCategories(): Flow<List<String>>
}