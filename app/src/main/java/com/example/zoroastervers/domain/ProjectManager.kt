package com.example.zoroastervers.domain

import android.content.Context
import com.example.zoroastervers.data.TimelineProject
import com.example.zoroastervers.data.TimelineType
import java.util.UUID

class ProjectManager(private val context: Context) {
    fun createUserTimeline(name: String): TimelineProject {
        val fileName = "timeline_${UUID.randomUUID()}.json"
        val filePath = context.filesDir.resolve(fileName).absolutePath
        return TimelineProject(
            id = UUID.randomUUID().toString(),
            name = name,
            type = TimelineType.USER,
            filePath = filePath
        )
    }
}
