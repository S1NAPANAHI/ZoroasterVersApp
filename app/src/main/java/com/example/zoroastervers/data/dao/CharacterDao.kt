package com.example.zoroastervers.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.zoroastervers.data.local.entity.Character
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacter(character: Character): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCharacters(characters: List<Character>): List<Long>

    @Query("SELECT * FROM characters WHERE id = :characterId")
    fun getCharacter(characterId: String): Flow<Character?>

    @Query("SELECT * FROM characters WHERE slug = :characterSlug")
    fun getCharacterBySlug(characterSlug: String): Flow<Character?>

    @Query("SELECT * FROM characters")
    fun getAllCharacters(): Flow<List<Character>>

    @Update
    suspend fun updateCharacter(character: Character): Int

    @Query("DELETE FROM characters WHERE id = :characterId")
    suspend fun deleteCharacter(characterId: String): Int
}