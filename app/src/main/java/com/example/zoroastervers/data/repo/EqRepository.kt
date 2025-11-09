package com.example.zoroastervers.data.repo

import com.example.zoroastervers.data.dao.EqPresetDao
import com.example.zoroastervers.data.model.EqPreset
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EqRepository @Inject constructor(private val dao: EqPresetDao) {
    fun getPresets(): Flow<List<EqPreset>> = dao.getAllPresets()
    suspend fun savePreset(preset: EqPreset) = dao.insertPreset(preset)
    suspend fun deletePreset(preset: EqPreset) = dao.deletePreset(preset)
}