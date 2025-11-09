package com.example.zoroastervers.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.zoroastervers.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Singleton

@Singleton
class UserPreferences(private val dataStore: DataStore<Preferences>) {
    // Theme preferences
    val themeMode: Flow<ThemeMode> = dataStore.data.map { preferences ->
        val themeString = preferences[THEME_MODE] ?: ThemeMode.SYSTEM.name
        try {
            ThemeMode.valueOf(themeString)
        } catch (e: IllegalArgumentException) {
            ThemeMode.SYSTEM
        }
    }

    val dynamicColor: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[DYNAMIC_COLOR] ?: true
    }

    // Reading preferences
    val fontSize: Flow<Float> = dataStore.data.map { preferences ->
        preferences[FONT_SIZE] ?: 18f
    }

    val lineSpacing: Flow<Float> = dataStore.data.map { preferences ->
        preferences[LINE_SPACING] ?: 1.5f
    }

    val paragraphSpacing: Flow<Float> = dataStore.data.map { preferences ->
        preferences[PARAGRAPH_SPACING] ?: 8f
    }

    val typographyStyle: Flow<String> = dataStore.data.map { preferences ->
        preferences[TYPOGRAPHY_STYLE] ?: "default"
    }

    val autoScrollSpeed: Flow<Int> = dataStore.data.map { preferences ->
        preferences[AUTO_SCROLL_SPEED] ?: 30
    }

    val enableAutoScroll: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[ENABLE_AUTO_SCROLL] ?: false
    }

    val keepScreenOn: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEEP_SCREEN_ON] ?: false
    }

    val enableNightMode: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[ENABLE_NIGHT_MODE] ?: false
    }

    val enableAudio: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[ENABLE_AUDIO] ?: false
    }

    val audioSpeed: Flow<Float> = dataStore.data.map { preferences ->
        preferences[AUDIO_SPEED] ?: 1.0f
    }

    val audioVolume: Flow<Float> = dataStore.data.map { preferences ->
        preferences[AUDIO_VOLUME] ?: 0.8f
    }

    val highlightEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[HIGHLIGHT_ENABLED] ?: true
    }

    val notesEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[NOTES_ENABLED] ?: true
    }

    val bookmarksEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[BOOKMARKS_ENABLED] ?: true
    }

    val dailyReminderEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[DAILY_REMINDER_ENABLED] ?: false
    }

    val reminderTime: Flow<String> = dataStore.data.map { preferences ->
        preferences[REMINDER_TIME] ?: "08:00"
    }

    val studyGoalMinutes: Flow<Int> = dataStore.data.map { preferences ->
        preferences[STUDY_GOAL_MINUTES] ?: 15
    }

    val analyticsEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[ANALYTICS_ENABLED] ?: false
    }

    val cloudSyncEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[CLOUD_SYNC_ENABLED] ?: false
    }

    // Update functions
    suspend fun updateThemeMode(themeMode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[THEME_MODE] = themeMode.name
        }
    }

    suspend fun updateDynamicColor(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun updateFontSize(size: Float) {
        dataStore.edit { preferences ->
            preferences[FONT_SIZE] = size
        }
    }

    suspend fun updateLineSpacing(spacing: Float) {
        dataStore.edit { preferences ->
            preferences[LINE_SPACING] = spacing
        }
    }

    suspend fun updateTypographyStyle(style: String) {
        dataStore.edit { preferences ->
            preferences[TYPOGRAPHY_STYLE] = style
        }
    }

    suspend fun updateBackgroundTexture(texture: String) {
        dataStore.edit { preferences ->
            preferences[BACKGROUND_TEXTURE] = texture
        }
    }

    suspend fun updateParagraphSpacing(spacing: Float) {
        dataStore.edit { preferences ->
            preferences[PARAGRAPH_SPACING] = spacing
        }
    }

    suspend fun updateTextMarginHorizontal(margin: Float) {
        dataStore.edit { preferences ->
            preferences[TEXT_MARGIN_HORIZONTAL] = margin
        }
    }

    suspend fun updateEnableVerticalScroll(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[ENABLE_VERTICAL_SCROLL] = enabled
        }
    }

    suspend fun updateTtsSpeed(speed: Float) {
        dataStore.edit { preferences ->
            preferences[TTS_SPEED] = speed
        }
    }

    suspend fun updateAppIcon(icon: String) {
        dataStore.edit { preferences ->
            preferences[APP_ICON] = icon
        }
    }

    suspend fun updateAccentColor(color: String) {
        dataStore.edit { preferences ->
            preferences[ACCENT_COLOR] = color
        }
    }

    suspend fun updateWallpaperUri(uri: String?) {
        dataStore.edit { preferences ->
            if (uri != null) {
                preferences[WALLPAPER_URI] = uri
            } else {
                preferences.remove(WALLPAPER_URI)
            }
        }
    }

    suspend fun updateShowHomeNav(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_HOME_NAV] = enabled
        }
    }

    suspend fun updateShowLibraryNav(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_LIBRARY_NAV] = enabled
        }
    }

    suspend fun updateShowAudioHomeNav(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_AUDIO_HOME_NAV] = enabled
        }
    }

    suspend fun updateShowCharactersNav(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_CHARACTERS_NAV] = enabled
        }
    }

    suspend fun updateShowTimelineNav(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_TIMELINE_NAV] = enabled
        }
    }

    suspend fun updateShowProfileNav(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_PROFILE_NAV] = enabled
        }
    }

    suspend fun updateShowContinueReading(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_CONTINUE_READING] = enabled
        }
    }

    suspend fun updateShowRecentlyAdded(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_RECENTLY_ADDED] = enabled
        }
    }

    suspend fun updateShowRecommendations(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_RECOMMENDATIONS] = enabled
        }
    }

    suspend fun updateAutoScrollSpeed(speed: Int) {
        dataStore.edit { preferences ->
            preferences[AUTO_SCROLL_SPEED] = speed
        }
    }

    suspend fun updateEnableAutoScroll(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[ENABLE_AUTO_SCROLL] = enabled
        }
    }

    suspend fun updateKeepScreenOn(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEEP_SCREEN_ON] = enabled
        }
    }

    suspend fun updateEnableNightMode(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[ENABLE_NIGHT_MODE] = enabled
        }
    }

    suspend fun updateEnableAudio(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[ENABLE_AUDIO] = enabled
        }
    }

    suspend fun updateAudioSpeed(speed: Float) {
        dataStore.edit { preferences ->
            preferences[AUDIO_SPEED] = speed
        }
    }

    suspend fun updateAudioVolume(volume: Float) {
        dataStore.edit { preferences ->
            preferences[AUDIO_VOLUME] = volume
        }
    }

    suspend fun updateHighlightEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[HIGHLIGHT_ENABLED] = enabled
        }
    }

    suspend fun updateNotesEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[NOTES_ENABLED] = enabled
        }
    }

    suspend fun updateBookmarksEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[BOOKMARKS_ENABLED] = enabled
        }
    }

    suspend fun updateDailyReminderEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[DAILY_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun updateReminderTime(time: String) {
        dataStore.edit { preferences ->
            preferences[REMINDER_TIME] = time
        }
    }

    suspend fun updateStudyGoalMinutes(minutes: Int) {
        dataStore.edit { preferences ->
            preferences[STUDY_GOAL_MINUTES] = minutes
        }
    }

    suspend fun updateAnalyticsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[ANALYTICS_ENABLED] = enabled
        }
    }

    suspend fun updateCloudSyncEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[CLOUD_SYNC_ENABLED] = enabled
        }
    }

    val userPreferenceDataFlow: Flow<UserPreferenceData> = dataStore.data.map { preferences ->
        UserPreferenceData(
            themeMode = try { ThemeMode.valueOf(preferences[THEME_MODE] ?: ThemeMode.SYSTEM.name) } catch (e: IllegalArgumentException) { ThemeMode.SYSTEM },
            dynamicColor = preferences[DYNAMIC_COLOR] ?: true,
            fontSize = preferences[FONT_SIZE] ?: 18f,
            lineSpacing = preferences[LINE_SPACING] ?: 1.5f,
            paragraphSpacing = preferences[PARAGRAPH_SPACING] ?: 8f,
            typographyStyle = preferences[TYPOGRAPHY_STYLE] ?: "default",
            textMarginHorizontal = preferences[TEXT_MARGIN_HORIZONTAL] ?: 0f,
            backgroundTexture = preferences[BACKGROUND_TEXTURE] ?: "None",
            enableVerticalScroll = preferences[ENABLE_VERTICAL_SCROLL] ?: true,
            ttsSpeed = preferences[TTS_SPEED] ?: 1.0f,
            appIcon = preferences[APP_ICON] ?: "Default",
            accentColor = preferences[ACCENT_COLOR] ?: "Default",
            wallpaperUri = preferences[WALLPAPER_URI],
            showHomeNav = preferences[SHOW_HOME_NAV] ?: true,
            showLibraryNav = preferences[SHOW_LIBRARY_NAV] ?: true,
            showAudioHomeNav = preferences[SHOW_AUDIO_HOME_NAV] ?: true,
            showCharactersNav = preferences[SHOW_CHARACTERS_NAV] ?: true,
            showTimelineNav = preferences[SHOW_TIMELINE_NAV] ?: true,
            showProfileNav = preferences[SHOW_PROFILE_NAV] ?: true,
            showContinueReading = preferences[SHOW_CONTINUE_READING] ?: true,
            showRecentlyAdded = preferences[SHOW_RECENTLY_ADDED] ?: true,
            showRecommendations = preferences[SHOW_RECOMMENDATIONS] ?: true,
            autoScrollSpeed = preferences[AUTO_SCROLL_SPEED] ?: 30,
            enableAutoScroll = preferences[ENABLE_AUTO_SCROLL] ?: false,
            keepScreenOn = preferences[KEEP_SCREEN_ON] ?: false,
            enableNightMode = preferences[ENABLE_NIGHT_MODE] ?: false,
            enableAudio = preferences[ENABLE_AUDIO] ?: false,
            audioSpeed = preferences[AUDIO_SPEED] ?: 1.0f,
            audioVolume = preferences[AUDIO_VOLUME] ?: 0.8f,
            highlightEnabled = preferences[HIGHLIGHT_ENABLED] ?: true,
            notesEnabled = preferences[NOTES_ENABLED] ?: true,
            bookmarksEnabled = preferences[BOOKMARKS_ENABLED] ?: true,
            lastReadChapter = preferences[LAST_READ_CHAPTER] ?: 1,
            lastReadVerse = preferences[LAST_READ_VERSE] ?: 1,
            dailyReminderEnabled = preferences[DAILY_REMINDER_ENABLED] ?: false,
            reminderTime = preferences[REMINDER_TIME] ?: "08:00",
            studyGoalMinutes = preferences[STUDY_GOAL_MINUTES] ?: 15,
            analyticsEnabled = preferences[ANALYTICS_ENABLED] ?: false,
            cloudSyncEnabled = preferences[CLOUD_SYNC_ENABLED] ?: false
        )
    }

    companion object {
        // Theme preferences keys
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        private val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")

        // Reading preferences keys
        private val FONT_SIZE = floatPreferencesKey("font_size")
        private val LINE_SPACING = floatPreferencesKey("line_spacing")
        private val PARAGRAPH_SPACING = floatPreferencesKey("paragraph_spacing")
        private val TEXT_MARGIN_HORIZONTAL = floatPreferencesKey("text_margin_horizontal")
        private val TYPOGRAPHY_STYLE = stringPreferencesKey("typography_style")
        private val BACKGROUND_TEXTURE = stringPreferencesKey("background_texture")
        private val ENABLE_VERTICAL_SCROLL = booleanPreferencesKey("enable_vertical_scroll")
        private val TTS_SPEED = floatPreferencesKey("tts_speed")
        private val APP_ICON = stringPreferencesKey("app_icon")
        private val ACCENT_COLOR = stringPreferencesKey("accent_color")
        private val WALLPAPER_URI = stringPreferencesKey("wallpaper_uri")
        private val SHOW_HOME_NAV = booleanPreferencesKey("show_home_nav")
        private val SHOW_LIBRARY_NAV = booleanPreferencesKey("show_library_nav")
        private val SHOW_AUDIO_HOME_NAV = booleanPreferencesKey("show_audio_home_nav")
        private val SHOW_CHARACTERS_NAV = booleanPreferencesKey("show_characters_nav")
        private val SHOW_TIMELINE_NAV = booleanPreferencesKey("show_timeline_nav")
        private val SHOW_PROFILE_NAV = booleanPreferencesKey("show_profile_nav")
        private val SHOW_CONTINUE_READING = booleanPreferencesKey("show_continue_reading")
        private val SHOW_RECENTLY_ADDED = booleanPreferencesKey("show_recently_added")
        private val SHOW_RECOMMENDATIONS = booleanPreferencesKey("show_recommendations")

        // Reading behavior keys
        private val AUTO_SCROLL_SPEED = intPreferencesKey("auto_scroll_speed")
        private val ENABLE_AUTO_SCROLL = booleanPreferencesKey("enable_auto_scroll")
        private val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        private val ENABLE_NIGHT_MODE = booleanPreferencesKey("enable_night_mode")

        // Audio preferences keys
        private val ENABLE_AUDIO = booleanPreferencesKey("enable_audio")
        private val AUDIO_SPEED = floatPreferencesKey("audio_speed")
        private val AUDIO_VOLUME = floatPreferencesKey("audio_volume")

        // Study preferences keys
        private val HIGHLIGHT_ENABLED = booleanPreferencesKey("highlight_enabled")
        private val NOTES_ENABLED = booleanPreferencesKey("notes_enabled")
        private val BOOKMARKS_ENABLED = booleanPreferencesKey("bookmarks_enabled")
        private val LAST_READ_CHAPTER = intPreferencesKey("last_read_chapter")
        private val LAST_READ_VERSE = intPreferencesKey("last_read_verse")

        // Notification preferences keys
        private val DAILY_REMINDER_ENABLED = booleanPreferencesKey("daily_reminder_enabled")
        private val REMINDER_TIME = stringPreferencesKey("reminder_time")
        private val STUDY_GOAL_MINUTES = intPreferencesKey("study_goal_minutes")

        // Privacy and sync keys
        private val ANALYTICS_ENABLED = booleanPreferencesKey("analytics_enabled")
        private val CLOUD_SYNC_ENABLED = booleanPreferencesKey("cloud_sync_enabled")
    }
}

data class UserPreferenceData(
    val themeMode: ThemeMode,
    val dynamicColor: Boolean,
    val fontSize: Float,
    val lineSpacing: Float,
    val paragraphSpacing: Float,
    val typographyStyle: String,
    val textMarginHorizontal: Float,
    val backgroundTexture: String,
    val enableVerticalScroll: Boolean,
    val autoScrollSpeed: Int,
    val enableAutoScroll: Boolean,
    val keepScreenOn: Boolean,
    val enableNightMode: Boolean,
    val enableAudio: Boolean,
    val audioSpeed: Float,
    val audioVolume: Float,
    val highlightEnabled: Boolean,
    val notesEnabled: Boolean,
    val bookmarksEnabled: Boolean,
    val lastReadChapter: Int,
    val lastReadVerse: Int,
    val dailyReminderEnabled: Boolean,
    val reminderTime: String,
    val studyGoalMinutes: Int,
    val analyticsEnabled: Boolean,
    val cloudSyncEnabled: Boolean,
    val ttsSpeed: Float,
    val appIcon: String,
    val accentColor: String,
    val wallpaperUri: String?,
    val showHomeNav: Boolean,
    val showLibraryNav: Boolean,
    val showAudioHomeNav: Boolean,
    val showCharactersNav: Boolean,
    val showTimelineNav: Boolean,
    val showProfileNav: Boolean,
    val showContinueReading: Boolean,
    val showRecentlyAdded: Boolean,
    val showRecommendations: Boolean
)
