package com.example.zoroastervers.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.zoroastervers.data.model.EqPreset
import kotlinx.coroutines.flow.Flow

@Dao
interface EqPresetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: EqPreset): Long

    @Query("SELECT * FROM eq_presets")
    fun getAllPresets(): Flow<List<EqPreset>>

    @Delete
    suspend fun deletePreset(preset: EqPreset): Int
}