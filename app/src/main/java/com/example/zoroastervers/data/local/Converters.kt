package com.example.zoroastervers.data.local

import java.time.Instant

import androidx.room.TypeConverter
import com.example.zoroastervers.data.local.entity.AudioChapter
import com.example.zoroastervers.data.local.entity.BookmarkType
import com.example.zoroastervers.data.model.GoalType
import com.example.zoroastervers.data.model.HighlightColor
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    @TypeConverter
    fun fromFloatList(value: List<Float>): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toFloatList(value: String): List<Float> {
        val listType = object : TypeToken<List<Float>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromHighlightColor(color: HighlightColor): String {
        return color.name
    }

    @TypeConverter
    fun toHighlightColor(name: String): HighlightColor {
        return HighlightColor.valueOf(name)
    }

    @TypeConverter
    fun fromGoalType(goalType: GoalType): String {
        return goalType.name
    }

    @TypeConverter
    fun toGoalType(name: String): GoalType {
        return GoalType.valueOf(name)
    }

    @TypeConverter
    fun fromAudioChapterList(value: List<AudioChapter>): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toAudioChapterList(value: String): List<AudioChapter> {
        val listType = object : TypeToken<List<AudioChapter>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromBookmarkType(bookmarkType: BookmarkType): String {
        return bookmarkType.name
    }

    @TypeConverter
    fun toBookmarkType(name: String): BookmarkType {
        return BookmarkType.valueOf(name)
    }

    @TypeConverter
    fun fromInstant(value: Instant?): Long? {
        return value?.toEpochMilli()
    }

    @TypeConverter
    fun toInstant(value: Long?): Instant? {
        return value?.let { Instant.ofEpochMilli(it) }
    }
}