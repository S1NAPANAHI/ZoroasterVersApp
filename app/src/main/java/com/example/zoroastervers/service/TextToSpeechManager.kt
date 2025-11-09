package com.example.zoroastervers.service

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.ui.graphics.vector.ImageVector
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

data class CuratedVoice(
    val id: String,
    val name: String,
    val voice: Voice,
    val icon: ImageVector = Icons.Default.RecordVoiceOver
)

/**
 * Manager for Text-to-Speech functionality with advanced controls
 */
@Singleton
class TextToSpeechManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var textToSpeech: TextToSpeech? = null
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _currentPosition = MutableStateFlow(0)
    val currentPosition: StateFlow<Int> = _currentPosition.asStateFlow()

    private val _totalLength = MutableStateFlow(0)
    val totalLength: StateFlow<Int> = _totalLength.asStateFlow()

    private val _playbackEvents = Channel<PlaybackEvent>(Channel.BUFFERED)
    val playbackEvents: Flow<PlaybackEvent> = _playbackEvents.receiveAsFlow()

    private var currentText = ""
    private var currentSentences: List<String> = emptyList()
    private var currentSentenceIndex = 0
    private var playbackSpeed = 1.0f
    private var playbackPitch = 1.0f

    val voices: StateFlow<List<CuratedVoice>> get() = _voices
    private val _voices = MutableStateFlow<List<CuratedVoice>>(emptyList())

    companion object {
        private const val TAG = "TextToSpeechManager"
        private const val UTTERANCE_ID = "ZoroasterVers"
    }

    init {
        initializeTextToSpeech()
    }

    private fun initializeTextToSpeech() {
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = textToSpeech?.setLanguage(Locale.getDefault())
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e(TAG, "Language not supported")
                    // Fallback to English
                    textToSpeech?.setLanguage(Locale.ENGLISH)
                }
                _voices.value = curateVoices(textToSpeech?.voices)
                setupUtteranceProgressListener()
                _isInitialized.value = true
                Log.d(TAG, "TextToSpeech initialized successfully")
            } else {
                Log.e(TAG, "TextToSpeech initialization failed")
            }
        }
    }

    private fun setupUtteranceProgressListener() {
        textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isPlaying.value = true
                _isPaused.value = false
                _playbackEvents.trySend(PlaybackEvent.Started)
            }

            override fun onDone(utteranceId: String?) {
                currentSentenceIndex++
                _currentPosition.value = currentSentenceIndex

                if (currentSentenceIndex < currentSentences.size) {
                    // Continue with next sentence
                    speakSentence(currentSentences[currentSentenceIndex])
                } else {
                    // Finished all sentences
                    _isPlaying.value = false
                    _playbackEvents.trySend(PlaybackEvent.Completed)
                }
            }

            override fun onError(utteranceId: String?) {
                _isPlaying.value = false
                _playbackEvents.trySend(PlaybackEvent.Error("Speech synthesis error"))
                Log.e(TAG, "TTS Error: $utteranceId")
            }

            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                super.onRangeStart(utteranceId, start, end, frame)
                _playbackEvents.trySend(PlaybackEvent.RangeStart(start, end))
            }
        })
    }

    /**
     * Start reading the given text
     */
    fun startReading(text: String) {
        if (!_isInitialized.value) {
            Log.w(TAG, "TTS not initialized yet")
            return
        }

        currentText = text
        currentSentences = splitIntoSentences(text)
        currentSentenceIndex = 0
        _totalLength.value = currentSentences.size
        _currentPosition.value = 0

        if (currentSentences.isNotEmpty()) {
            speakSentence(currentSentences[0])
        }
    }

    /**
     * Continue reading from a specific position
     */
    fun continueFromPosition(position: Int) {
        if (position < currentSentences.size) {
            currentSentenceIndex = position
            _currentPosition.value = position
            speakSentence(currentSentences[currentSentenceIndex])
        }
    }

    private fun speakSentence(sentence: String) {
        textToSpeech?.let { tts ->
            tts.setSpeechRate(playbackSpeed)
            tts.setPitch(playbackPitch)

            val params = Bundle().apply {
                this.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, UTTERANCE_ID)
            }

            tts.speak(sentence, TextToSpeech.QUEUE_FLUSH, params, UTTERANCE_ID)
        }
    }

    /**
     * Pause reading
     */
    fun pauseReading() {
        textToSpeech?.stop()
        _isPlaying.value = false
        _isPaused.value = true
        _playbackEvents.trySend(PlaybackEvent.Paused)
    }

    /**
     * Resume reading from current position
     */
    fun resumeReading() {
        if (_isPaused.value && currentSentenceIndex < currentSentences.size) {
            _isPaused.value = false
            speakSentence(currentSentences[currentSentenceIndex])
        }
    }

    /**
     * Stop reading completely
     */
    fun stopReading() {
        textToSpeech?.stop()
        _isPlaying.value = false
        _isPaused.value = false
        currentSentenceIndex = 0
        _currentPosition.value = 0
        _playbackEvents.trySend(PlaybackEvent.Stopped)
    }

    /**
     * Skip to next sentence
     */
    fun skipToNext() {
        if (currentSentenceIndex < currentSentences.size - 1) {
            textToSpeech?.stop()
            currentSentenceIndex++
            _currentPosition.value = currentSentenceIndex
            speakSentence(currentSentences[currentSentenceIndex])
        }
    }

    /**
     * Skip to previous sentence
     */
    fun skipToPrevious() {
        if (currentSentenceIndex > 0) {
            textToSpeech?.stop()
            currentSentenceIndex--
            _currentPosition.value = currentSentenceIndex
            speakSentence(currentSentences[currentSentenceIndex])
        }
    }

    /**
     * Set playback speed (0.5 to 2.0)
     */
    fun setPlaybackSpeed(speed: Float) {
        playbackSpeed = speed.coerceIn(0.5f, 2.0f)
        textToSpeech?.setSpeechRate(playbackSpeed)
    }

    /**
     * Set pitch (0.5 to 2.0)
     */
    fun setPitch(pitch: Float) {
        playbackPitch = pitch.coerceIn(0.5f, 2.0f)
        textToSpeech?.setPitch(playbackPitch)
    }

    /**
     * Get available languages
     */
    fun getAvailableLanguages(): Set<Locale>? {
        return textToSpeech?.availableLanguages
    }

    /**
     * Set language for TTS
     */
    fun setLanguage(locale: Locale): Boolean {
        return textToSpeech?.setLanguage(locale) == TextToSpeech.SUCCESS
    }

    fun setVoice(voice: Voice) {
        textToSpeech?.voice = voice
    }

    private fun curateVoices(voices: Set<Voice>?): List<CuratedVoice> {
        if (voices == null) return emptyList()

        val sortedVoices = voices.sortedByDescending { it.quality }
        val curated = mutableListOf<CuratedVoice>()

        val usVoice = sortedVoices.firstOrNull { it.locale == Locale.US }
        usVoice?.let { curated.add(CuratedVoice(id = "us-voice", name = "US Default", voice = it)) }
        val ukVoice = sortedVoices.firstOrNull { it.locale == Locale.UK }
        ukVoice?.let { curated.add(CuratedVoice(id = "uk-voice", name = "UK Default", voice = it)) }

        return curated
    }

    /**
     * Get current playback progress (0.0 to 1.0)
     */
    fun getPlaybackProgress(): Float {
        return if (_totalLength.value > 0) {
            _currentPosition.value.toFloat() / _totalLength.value.toFloat()
        } else 0f
    }

    private fun splitIntoSentences(text: String): List<String> {
        return text.split(Regex("[.!?]+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    /**
     * Check if device supports TTS
     */
    fun isTTSSupported(): Boolean {
        return _isInitialized.value
    }

    /**
     * Clean up resources
     */
    fun shutdown() {
        textToSpeech?.let { tts ->
            tts.stop()
            tts.shutdown()
        }
        textToSpeech = null
        _isInitialized.value = false
    }
}

/**
 * Events emitted during TTS playback
 */
sealed class PlaybackEvent {
    object Started : PlaybackEvent()
    object Paused : PlaybackEvent()
    object Stopped : PlaybackEvent()
    object Completed : PlaybackEvent()
    data class Error(val message: String) : PlaybackEvent()
    data class RangeStart(val start: Int, val end: Int) : PlaybackEvent()
}

/**
 * Audio settings for TTS
 */
data class AudioSettings(
    val speed: Float = 1.0f,
    val pitch: Float = 1.0f,
    val language: Locale = Locale.getDefault(),
    val volume: Float = 1.0f,
    val isEnabled: Boolean = true,
    val autoPlay: Boolean = false,
    val backgroundPlayback: Boolean = true
)
