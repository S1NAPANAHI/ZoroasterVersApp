
package com.example.zoroastervers.data.podcast

data class Podcast(
    val id: String,
    val title: String,
    val description: String,
    val coverArtUrl: String,
    val seasons: List<Season>
)
