package com.example.zoroastervers.ui.reader

import android.net.Uri
import android.speech.tts.Voice
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.ContentRepository
import com.example.zoroastervers.data.local.entity.BookmarkType
import com.example.zoroastervers.data.local.entity.Chapter
import com.example.zoroastervers.data.model.HighlightColor
import com.example.zoroastervers.data.model.ReadingBookmark
import com.example.zoroastervers.data.model.ReadingHighlight
import com.example.zoroastervers.data.preferences.UserPreferences
import com.example.zoroastervers.service.CuratedVoice
import com.example.zoroastervers.service.PlaybackEvent
import com.example.zoroastervers.service.ReadingAnalyticsManager
import com.example.zoroastervers.service.TextToSpeechManager
import com.example.zoroastervers.ui.theme.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Enhanced ViewModel for the reading experience with analytics and features
 */
@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val contentRepository: ContentRepository,
    private val readingAnalyticsManager: ReadingAnalyticsManager,
    private val textToSpeechManager: TextToSpeechManager,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    private val _readingSession = MutableStateFlow<ReadingSessionState?>(null)
    val readingSession: StateFlow<ReadingSessionState?> = _readingSession.asStateFlow()

    private val _chapterBookmarks = MutableStateFlow<List<ReadingBookmark>>(emptyList())
    val chapterBookmarks: StateFlow<List<ReadingBookmark>> = _chapterBookmarks.asStateFlow()

    private val _chapterHighlights = MutableStateFlow<List<ReadingHighlight>>(emptyList())
    val chapterHighlights: StateFlow<List<ReadingHighlight>> = _chapterHighlights.asStateFlow()

    // Auto-scroll state
    private val _autoScrollState = MutableStateFlow(AutoScrollState())
    val autoScrollState: StateFlow<AutoScrollState> = _autoScrollState.asStateFlow()
    
    val voices: StateFlow<List<CuratedVoice>> = textToSpeechManager.voices

    // Text-to-Speech state
    val ttsState: StateFlow<TTSState> = combine(
        textToSpeechManager.isPlaying,
        textToSpeechManager.isPaused,
        textToSpeechManager.currentPosition,
        textToSpeechManager.totalLength
    ) { isPlaying, isPaused, position, total ->
        TTSState(
            isPlaying = isPlaying,
            isPaused = isPaused,
            currentPosition = position.toLong(),
            totalLength = total.toLong(),
            progress = if (total > 0) position.toFloat() / total.toFloat() else 0f
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TTSState(currentPosition = 0L, totalLength = 0L, progress = 0f)
    )

    // Combined user preferences for reading
    val readingPreferences: StateFlow<ReaderSettings> = userPreferences.userPreferenceDataFlow
        .map { userPreferenceData ->
            ReaderSettings(
                fontSize = userPreferenceData.fontSize.sp,
                lineHeight = (userPreferenceData.fontSize * userPreferenceData.lineSpacing).sp,
                fontFamily = when (userPreferenceData.typographyStyle) {
                    "Serif" -> FontFamily.Serif
                    "Monospace" -> FontFamily.Monospace
                    "Cursive" -> FontFamily.Cursive
                    "Sans Serif" -> FontFamily.SansSerif
                    else -> FontFamily.Default
                },
                contentPadding = PaddingValues(16.dp),
                theme = when (userPreferenceData.themeMode) {
                    ThemeMode.LIGHT -> ReadingTheme.DEFAULT
                    ThemeMode.DARK -> ReadingTheme.DARK
                    ThemeMode.SYSTEM -> ReadingTheme.DEFAULT // Default to light for system
                },
                textAlignment = TextAlign.Start,
                screenOrientation = ScreenOrientation.DEFAULT,
                appTheme = userPreferenceData.themeMode,
                backgroundTexture = userPreferenceData.backgroundTexture,
                paragraphSpacing = userPreferenceData.paragraphSpacing.dp,
                textMarginHorizontal = userPreferenceData.textMarginHorizontal.dp,
                enableVerticalScroll = userPreferenceData.enableVerticalScroll,
                ttsSpeed = userPreferenceData.ttsSpeed,
                accentColor = userPreferenceData.accentColor,
                appIcon = userPreferenceData.appIcon,
                showHomeNav = userPreferenceData.showHomeNav,
                showLibraryNav = userPreferenceData.showLibraryNav,
                showAudioHomeNav = userPreferenceData.showAudioHomeNav,
                showCharactersNav = userPreferenceData.showCharactersNav,
                showTimelineNav = userPreferenceData.showTimelineNav,
                showProfileNav = userPreferenceData.showProfileNav,
                showContinueReading = userPreferenceData.showContinueReading,
                showRecentlyAdded = userPreferenceData.showRecentlyAdded,
                showRecommendations = userPreferenceData.showRecommendations,
                wallpaperUri = userPreferenceData.wallpaperUri
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ReaderSettings.default()
        )

    init {
        // Listen to TTS events
        viewModelScope.launch {
            textToSpeechManager.playbackEvents.collect { event ->
                handlePlaybackEvent(event)
            }
        }
    }

    /**
     * Load a chapter by its ID.
     */
    fun loadChapter(bookId: String) {
        viewModelScope.launch {
            val book = contentRepository.books.value.find { it.id == bookId }
            if (book != null) {
                val chapter = Chapter(
                    id = book.id,
                    title = book.title,
                    content = book.content ?: "",
                    verses = (book.content ?: "").split(Regex("[.!?]+\\s*")),
                    previousChapterId = null,
                    nextChapterId = null,
                    wordCount = (book.content ?: "").split(Regex("\\s+")).size
                )
                _uiState.value = _uiState.value.copy(currentChapter = chapter)
            }
        }
    }

    /**
     * Start reading a chapter
     */
    fun startReading(chapter: Chapter, userId: String, initialPosition: Int = 0) {
        val sessionState = ReadingSessionState(
            chapterId = chapter.id,
            userId = userId,
            startTime = System.currentTimeMillis(),
            startPosition = initialPosition,
            currentPosition = initialPosition,
            totalWords = chapter.wordCount
        )

        _readingSession.value = sessionState
        _uiState.value = _uiState.value.copy(
            currentChapter = chapter,
            currentPosition = initialPosition,
            isReading = true
        )

        // Start session tracking
        startSessionTracking()
    }

    /**
     * Update reading position (called as user scrolls)
     */
    fun updateReadingPosition(position: Int) {
        _uiState.value = _uiState.value.copy(currentPosition = position)
        _readingSession.value = _readingSession.value?.copy(currentPosition = position)

        // Update reading progress in real-time
        trackReadingProgress()
    }

    /**
     * Finish reading session
     */
    fun finishReading() {
        val sessionState = _readingSession.value
        if (sessionState != null) {
            viewModelScope.launch {
                // Record the reading session
                readingAnalyticsManager.recordSession(
                    chapterId = sessionState.chapterId,
                    userId = sessionState.userId,
                    startTime = sessionState.startTime,
                    endTime = System.currentTimeMillis(),
                    startPosition = sessionState.startPosition,
                    endPosition = sessionState.currentPosition,
                    totalWords = sessionState.totalWords
                )
            }
        }

        // Stop TTS if playing
        textToSpeechManager.stopReading()

        // Stop auto-scroll
        stopAutoScroll()

        _readingSession.value = null
        _uiState.value = _uiState.value.copy(isReading = false)
    }

    /**
     * Add bookmark at current position
     */
    fun addBookmark(bookmarkType: BookmarkType, note: String, tags: List<String>) {
        val chapter = _uiState.value.currentChapter ?: return
        val newBookmark = ReadingBookmark(
            id = "",
            chapterId = chapter.id,
            userId = "user123",
            position = _uiState.value.currentPosition, // Using currentPosition as the character position
            verseNumber = null, // Assuming verseNumber is derived or not directly set here
            title = "Bookmark", // Default title, or derive from note/tags
            note = note,
            type = bookmarkType,
            tags = tags
        )
        _chapterBookmarks.value = _chapterBookmarks.value + newBookmark
        _uiState.value = _uiState.value.copy(showMessage = "Bookmark added successfully")
    }

    /**
* Add highlight for selected text
     */
    fun addHighlight(verseIndex: Int, startPosition: Int, endPosition: Int, color: HighlightColor, note: String, categoryId: String) {
        val chapter = _uiState.value.currentChapter ?: return
        val newHighlight = ReadingHighlight(
            id = "",
            chapterId = chapter.id,
            userId = "user123",
            verseNumber = verseIndex, // Add this line
            startPosition = startPosition,
            endPosition = endPosition,
            selectedText = chapter.content.substring(startPosition, endPosition),
            color = color.color.toArgb(),
            note = note,
            categoryId = categoryId
        )
        _chapterHighlights.value = _chapterHighlights.value + newHighlight
        _uiState.value = _uiState.value.copy(showMessage = "Text highlighted")
    }

    /**
     * Start Text-to-Speech reading
     */
    fun startTTS() {
        val chapter = _uiState.value.currentChapter ?: return
        textToSpeechManager.startReading(chapter.content)
    }

    /**
     * Pause Text-to-Speech
     */
    fun pauseTTS() {
        textToSpeechManager.pauseReading()
    }

    /**
     * Resume Text-to-Speech
     */
    fun resumeTTS() {
        textToSpeechManager.resumeReading()
    }

    /**
     * Stop Text-to-Speech
     */
    fun stopTTS() {
        textToSpeechManager.stopReading()
    }

    /**
     * Set TTS playback speed
     */
    fun setTTSSpeed(speed: Float) {
        textToSpeechManager.setPlaybackSpeed(speed)
    }

    fun setPitch(pitch: Float) {
        textToSpeechManager.setPitch(pitch)
    }
    
    fun setVoice(voice: CuratedVoice) {
        textToSpeechManager.setVoice(voice.voice)
    }

    /**
     * Skip to next sentence in TTS
     */
    fun skipToNext() {
        textToSpeechManager.skipToNext()
    }

    /**
     * Skip to previous sentence in TTS
     */
    fun skipToPrevious() {
        textToSpeechManager.skipToPrevious()
    }

    /**
     * Start auto-scroll
     */
    fun startAutoScroll(speed: Float = 1f) {
        _autoScrollState.value = AutoScrollState(
            isActive = true,
            speed = speed
        )

        viewModelScope.launch {
            while (_autoScrollState.value.isActive) {
                delay((1000 / speed).toLong()) // Adjust delay based on speed
                val currentPos = _uiState.value.currentPosition
                updateReadingPosition(currentPos + 1)
            }
        }
    }

    /**
     * Stop auto-scroll
     */
    fun stopAutoScroll() {
        _autoScrollState.value = _autoScrollState.value.copy(isActive = false)
    }

    /**
     * Adjust auto-scroll speed
     */
    fun adjustAutoScrollSpeed(speed: Float) {
        _autoScrollState.value = _autoScrollState.value.copy(speed = speed)
    }

    /**
     * Toggle reading mode (day/night)
     */
    fun toggleReadingMode() {
        viewModelScope.launch {
            val currentPrefs = userPreferences.userPreferenceDataFlow.first()
            val newTheme = when (currentPrefs.themeMode) {
                ThemeMode.LIGHT -> ThemeMode.DARK
                ThemeMode.DARK -> ThemeMode.LIGHT
                ThemeMode.SYSTEM -> ThemeMode.LIGHT // Assuming SYSTEM defaults to LIGHT for toggling
            }
            userPreferences.updateThemeMode(newTheme)
        }
    }

    /**
     * Adjust font size
     */
    fun adjustFontSize(sizeChange: Float) {
        viewModelScope.launch {
            val currentPrefs = userPreferences.userPreferenceDataFlow.first()
            val newSize = (currentPrefs.fontSize + sizeChange).coerceIn(12f, 32f)
            userPreferences.updateFontSize(newSize)
        }
    }

    private fun handlePlaybackEvent(event: PlaybackEvent) {
        // Handle TTS events if needed
    }

    private fun startSessionTracking() {
        // Real-time tracking logic can go here
    }

    private fun trackReadingProgress() {
        // Logic to track reading progress
    }

    fun loadBookmarksAndHighlights(chapterId: String) {
        // TODO: Implement actual loading
    }

    fun getReadingProgress(chapterId: String): Float {
        // TODO: Implement actual progress calculation
        return 0.5f
    }
}