
package com.example.zoroastervers.ui.audio

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.media.ISpeechToTextManager // Changed import
import com.example.zoroastervers.media.VideoClipGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay // New import
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class AudioPlayerUiState(
    val currentTrack: AudioEpisode? = null,
    val currentChapter: AudioChapter? = null,
    val audiobook: Audiobook? = null,
    val chapters: List<AudioChapter> = emptyList(),
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val isPlaying: Boolean = false,
    val isPlayerLocked: Boolean = false,
    val sleepTimerState: SleepTimerState = SleepTimerState(),
    val volume: Int = 100,
    val maxVolume: Int = 100,
    val playbackSpeed: Float = 1.0f,
    val equalizerState: EqualizerState = EqualizerState(),
    val presets: List<EqPreset> = emptyList(),
    val selectedPreset: EqPreset? = null,
    val generatedTranscript: List<String> = emptyList(),
    val highlightedTranscriptLine: Int = 0,
    val isGeneratingTranscript: Boolean = false,
    val selectionStart: Long = 0L,
    val selectionEnd: Long = 0L,
    val videoClipOutputUri: Uri? = null,
    val audioSessionId: Int = 0 // New
)

// Dummy data classes for compilation
data class AudioEpisode(val id: String)
data class AudioChapter(val id: String, val title: String, val description: String, val durationMillis: Long, val scriptText: String)
data class Audiobook(
    val id: String,
    val title: String,
    val description: String,
    val coverArtUrl: String,
    val author: String,
    val narrator: String,
    val category: String,
    val totalDurationMillis: Long,
    val isPremium: Boolean,
    val episodeIds: List<String>,
    val scriptText: String,
    val transcriptUrl: String?,
    val audioSourceUri: Uri?,
    val coverArtUri: Uri?
)
data class SleepTimerState(val remainingTime: Long = 0)
data class EqualizerState(val bands: List<Float> = emptyList())
data class EqPreset(val name: String)

@HiltViewModel
class AudioPlayerViewModel @Inject constructor(
    private val speechToTextManager: ISpeechToTextManager, // Changed to interface
    private val videoClipGenerator: VideoClipGenerator,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(AudioPlayerUiState())
    val uiState: StateFlow<AudioPlayerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            speechToTextManager.state.collect { sttState ->
                _uiState.update {
                    it.copy(
                        isGeneratingTranscript = sttState.isListening,
                        generatedTranscript = if (sttState.transcribedText.isNotBlank()) listOf(sttState.transcribedText) else it.generatedTranscript,
                    )
                }
            }
        }
    }

    fun generateTranscript() {
        _uiState.update { it.copy(isGeneratingTranscript = true, generatedTranscript = emptyList()) }
        speechToTextManager.startListening()
    }

    fun loadAudio(episodeId: String) {
        viewModelScope.launch {
            val audiobook = Audiobook(
                id = "1",
                title = "The Art of War",
                description = "The Art of War is an ancient Chinese military treatise dating from the Late Spring and Autumn Period.",
                coverArtUrl = "https://example.com/cover.jpg",
                author = "Sun Tzu",
                narrator = "Some Guy",
                category = "Philosophy",
                totalDurationMillis = 360000L,
                isPremium = false,
                episodeIds = listOf("1", "2"),
                scriptText = "Full script...",
                transcriptUrl = null,
                audioSourceUri = Uri.parse("android.resource://com.example.zoroastervers/raw/sample_audio"), // Dummy URI
                coverArtUri = Uri.parse("android.resource://com.example.zoroastervers/drawable/sample_cover") // Dummy URI
            )
            val chapters = listOf(
                AudioChapter(id = "1", title = "Chapter 1", description = "The first chapter", durationMillis = 180000L, scriptText = "Chapter 1 script..."),
                AudioChapter(id = "2", title = "Chapter 2", description = "The second chapter", durationMillis = 180000L, scriptText = "Chapter 2 script...")
            )
            _uiState.update {
                it.copy(
                    audiobook = audiobook,
                    currentChapter = chapters.first(),
                    chapters = chapters,
                    duration = chapters.first().durationMillis,
                    generatedTranscript = if (audiobook.transcriptUrl == null) audiobook.scriptText.split("\n") else emptyList(),
                    selectionEnd = chapters.first().durationMillis, // Initialize selectionEnd to full duration
                    audioSessionId = 12345 // Dummy audio session ID
                )
            }
        }
    }
    fun seekTo(position: Long) {
        _uiState.update {
            val newHighlightedLine = if (it.generatedTranscript.isNotEmpty()) {
                // Simple placeholder logic: divide total duration by number of lines
                // and determine current line based on current position
                val lineDuration = it.duration / it.generatedTranscript.size
                (position / lineDuration).toInt().coerceIn(0, it.generatedTranscript.size - 1)
            } else {
                0
            }
            it.copy(currentPosition = position, highlightedTranscriptLine = newHighlightedLine)
        }
    }

    fun setSelectionStart(start: Long) {
        _uiState.update { it.copy(selectionStart = start.coerceIn(0L, it.duration)) }
    }

    fun setSelectionEnd(end: Long) {
        _uiState.update { it.copy(selectionEnd = end.coerceIn(0L, it.duration)) }
    }

    fun startPlayback() {
        viewModelScope.launch {
            _uiState.update { it.copy(isPlaying = true) }
            while (uiState.value.isPlaying && uiState.value.currentPosition < uiState.value.duration) {
                delay(1000L) // Simulate 1 second playback
                seekTo(uiState.value.currentPosition + 1000L)
            }
            _uiState.update { it.copy(isPlaying = false) }
        }
    }

    fun togglePlayPause() {
        _uiState.update { it.copy(isPlaying = !it.isPlaying) }
        if (uiState.value.isPlaying) {
            startPlayback()
        }
    }

    fun createClip() {
        viewModelScope.launch {
            val uiStateValue = uiState.value
            val audiobook = uiStateValue.audiobook
            val audioSourceUri = audiobook?.audioSourceUri
            val selectionStart = uiStateValue.selectionStart
            val selectionEnd = uiStateValue.selectionEnd

            if (audiobook != null && audioSourceUri != null && selectionStart < selectionEnd) {
                val outputFile = File(context.cacheDir, "audio_clip_${System.currentTimeMillis()}.mp4")
                val outputUri = videoClipGenerator.generateVideoClip(
                    audiobookTitle = audiobook.title,
                    audiobookAuthor = audiobook.author,
                    coverArtUri = audiobook.coverArtUri, // Assuming Audiobook has a coverArtUri
                    audioSourceUri = audioSourceUri,
                    selectionStartMillis = selectionStart,
                    selectionEndMillis = selectionEnd,
                    outputFile = outputFile
                )
                _uiState.update { it.copy(videoClipOutputUri = outputUri) } // Set the output URI
            } else {
                // TODO: Handle error or show a message to the user
            }
        }
    }

    fun clearVideoClipOutputUri() { // New function
        _uiState.update { it.copy(videoClipOutputUri = null) }
    }
    fun rewindBy(milliseconds: Long) {
        val newPosition = (_uiState.value.currentPosition - milliseconds).coerceAtLeast(0L)
        seekTo(newPosition)
    }

    fun fastForwardBy(milliseconds: Long) {
        val newPosition = (_uiState.value.currentPosition + milliseconds).coerceAtMost(_uiState.value.duration)
        seekTo(newPosition)
    }



    fun skipToPrevious() {
        // TODO: Implement skip to previous logic
    }

    fun skipToNext() {
        // TODO: Implement skip to next logic
    }

    fun addBookmark() {
        // TODO: Implement add bookmark logic
    }

    fun seekBack() {
        // TODO: Implement seek back logic
    }

    fun seekForward() {
        // TODO: Implement seek forward logic
    }

    fun togglePlayerLock() {
        _uiState.update { it.copy(isPlayerLocked = !it.isPlayerLocked) }
    }

    fun startSleepTimer(duration: Long) {
        // TODO: Implement sleep timer logic
    }

    fun setVolume(volume: Int) {
        // TODO: Implement volume logic
    }

    fun setPlaybackSpeed(speed: Float) {
        // TODO: Implement playback speed logic
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        // TODO: Implement equalizer enable logic
    }

    fun selectPreset(preset: EqPreset) {
        // TODO: Implement preset selection logic
    }

    fun resetToDefault() {
        // TODO: Implement equalizer reset logic
    }

    fun setEqualizerBand(bandIndex: Int, gain: Float) {
        // TODO: Implement equalizer band adjustment logic
    }

    fun savePreset(presetName: String) {
        // TODO: Implement save preset logic
    }

    fun seekToChapter(chapter: AudioChapter) {
        // TODO: Implement seek to chapter logic
    }
}
