
package com.example.zoroastervers.viewmodel

import androidx.lifecycle.ViewModel
import com.example.zoroastervers.data.audiobook.AudiobookRepository
import com.example.zoroastervers.data.model.Audiobook

class AudiobookViewModel : ViewModel() {

    private val repository = AudiobookRepository()

    val audiobook: Audiobook = repository.getAudiobook()
}
