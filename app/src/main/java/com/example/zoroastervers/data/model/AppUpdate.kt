package com.example.zoroastervers.data.model

import kotlinx.serialization.Serializable

@Serializable
data class AppUpdate(
    val id: String,
    val title: String,
    val message: String,
    val published_at: String,
    val author_id: String
)