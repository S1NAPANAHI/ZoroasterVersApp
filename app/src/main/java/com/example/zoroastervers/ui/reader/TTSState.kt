package com.example.zoroastervers.ui.reader

data class TTSState(
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val currentPosition: Long = 0,
    val totalLength: Long = 0,
    val progress: Float = 0f,
    val canGoNext: Boolean = false,
    val canGoPrevious: Boolean = false
)
