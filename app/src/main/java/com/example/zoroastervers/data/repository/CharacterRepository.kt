package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.local.entity.Character
import com.example.zoroastervers.data.dao.CharacterDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CharacterRepository @Inject constructor(
    private val characterDao: CharacterDao
) {

    suspend fun insertCharacter(character: Character) {
        characterDao.insertCharacter(character)
    }

    suspend fun insertAllCharacters(characters: List<Character>) {
        characterDao.insertAllCharacters(characters)
    }

    fun getCharacter(characterId: String): Flow<Character?> {
        return characterDao.getCharacter(characterId)
    }

    fun getCharacterBySlug(characterSlug: String): Flow<Character?> {
        return characterDao.getCharacterBySlug(characterSlug)
    }

    fun getAllCharacters(): Flow<List<Character>> {
        return characterDao.getAllCharacters()
    }

    suspend fun updateCharacter(character: Character) {
        characterDao.updateCharacter(character)
    }

    suspend fun deleteCharacter(characterId: String) {
        characterDao.deleteCharacter(characterId)
    }
}