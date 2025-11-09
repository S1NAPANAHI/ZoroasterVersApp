package com.example.zoroastervers.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.zoroastervers.data.dao.EqPresetDao
import com.example.zoroastervers.data.local.Converters
import com.example.zoroastervers.data.model.EqPreset

@Database(entities = [EqPreset::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class EqDatabase : RoomDatabase() {
    abstract fun eqPresetDao(): EqPresetDao
}