package com.example.zoroastervers.data.podcast

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PodcastRepository @Inject constructor() {

    fun getPodcast(): Podcast {
        val seasons = (1..7).map { seasonNumber ->
            val episodes = (1..12).map { episodeNumber ->
                Episode(
                    id = "s${seasonNumber}e${episodeNumber}",
                    title = "Episode $episodeNumber",
                    scriptText = "This is the script for episode $episodeNumber of season $seasonNumber."
                )
            }
            Season(
                id = "season$seasonNumber",
                title = "Season $seasonNumber",
                episodes = episodes
            )
        }

        return Podcast(
            id = "the-valley-between-us",
            title = "The Valley Between Us",
            description = "A weekly podcast exploring the space between who we are and who we want to be.",
            coverArtUrl = "https://picsum.photos/seed/valley/1024/1024",
            seasons = seasons
        )
    }
}
