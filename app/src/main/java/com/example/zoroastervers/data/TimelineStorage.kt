package com.example.zoroastervers.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import java.io.File

class TimelineStorage(private val context: Context) {

    fun save(graph: TimelineGraphDTO, filePath: String) {
        val json = Json.encodeToString(graph)
        File(filePath).writeText(json)
    }

    fun load(filePath: String): TimelineGraphDTO? {
        return try {
            val json = File(filePath).readText()
            Json.decodeFromString<TimelineGraphDTO>(json)
        } catch (e: Exception) {
            null // first run or corrupted file
        }
    }
}
