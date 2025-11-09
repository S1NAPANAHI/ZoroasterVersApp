package com.example.zoroastervers.data

import kotlinx.serialization.Serializable

@Serializable
data class NodeDTO(val id: String, val x: Float, val y: Float, val title: String, val timestamp: Long)

@Serializable
data class BranchDTO(val fromId: String, val toId: String)

@Serializable
data class TimelineGraphDTO(
    val nodes: List<NodeDTO>,
    val branches: List<BranchDTO>
)

enum class TimelineType { MASTER, USER }

data class TimelineProject(
    val id: String,
    val name: String,
    val type: TimelineType,
    val filePath: String
)
