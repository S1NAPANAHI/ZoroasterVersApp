package com.example.zoroastervers.media

import android.media.audiofx.Equalizer
import android.util.Log

class AudioEqualizer(private val audioSessionId: Int) {
    private var equalizer: Equalizer? = null
    
    init {
        setupEqualizer()
    }
    
    private fun setupEqualizer() {
        try {
            equalizer = Equalizer(0, audioSessionId).apply {
                enabled = true
            }
        } catch (e: Exception) {
            Log.e("AudioEqualizer", "Failed to initialize equalizer", e)
        }
    }
    
    fun getNumberOfBands(): Short = equalizer?.numberOfBands ?: 0
    
    fun getBandLevelRange(): ShortArray? = equalizer?.bandLevelRange
    
    fun setBandLevel(band: Short, level: Short) {
        equalizer?.setBandLevel(band, level)
    }
    
    fun getBandLevel(band: Short): Short = equalizer?.getBandLevel(band) ?: 0
    
    fun getCenterFreq(band: Short): Int = equalizer?.getCenterFreq(band) ?: 0
    
    fun release() {
        equalizer?.release()
        equalizer = null
    }
}
