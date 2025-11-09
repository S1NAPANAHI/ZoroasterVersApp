
package com.example.zoroastervers.viewmodel

import androidx.lifecycle.ViewModel
import com.example.zoroastervers.data.podcast.Podcast
import com.example.zoroastervers.data.podcast.PodcastRepository

class PodcastViewModel : ViewModel() {

    private val repository = PodcastRepository()

    val podcast: Podcast = repository.getPodcast()
}
