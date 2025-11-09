package com.example.zoroastervers.data.preferences

import android.content.Context
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.zoroastervers.ui.theme.ThemeMode
import com.example.zoroastervers.ui.reader.ReaderSettings
import com.example.zoroastervers.ui.reader.ReadingTheme
import com.example.zoroastervers.ui.reader.ScreenOrientation
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.readerSettingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "reader_settings")

@Singleton
class ReaderSettingsDataStore @Inject constructor(@ApplicationContext private val context: Context) {

    private object PreferencesKeys {
        val FONT_SIZE = floatPreferencesKey("font_size")
        val LINE_HEIGHT = floatPreferencesKey("line_height")
        val THEME = stringPreferencesKey("theme")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val CONTENT_PADDING = floatPreferencesKey("content_padding")
        val TEXT_ALIGNMENT = stringPreferencesKey("text_alignment")
        val SCREEN_ORIENTATION = stringPreferencesKey("screen_orientation")
        val APP_THEME = stringPreferencesKey("app_theme")
        val BACKGROUND_TEXTURE = stringPreferencesKey("background_texture")
        val PARAGRAPH_SPACING = floatPreferencesKey("paragraph_spacing")
        val TEXT_MARGIN_HORIZONTAL = floatPreferencesKey("text_margin_horizontal")
        val ENABLE_VERTICAL_SCROLL = booleanPreferencesKey("enable_vertical_scroll")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val APP_ICON = stringPreferencesKey("app_icon")
        val SHOW_HOME_NAV = booleanPreferencesKey("show_home_nav")
        val SHOW_LIBRARY_NAV = booleanPreferencesKey("show_library_nav")
        val SHOW_AUDIO_HOME_NAV = booleanPreferencesKey("show_audio_home_nav")
        val SHOW_CHARACTERS_NAV = booleanPreferencesKey("show_characters_nav")
        val SHOW_TIMELINE_NAV = booleanPreferencesKey("show_timeline_nav")
        val SHOW_PROFILE_NAV = booleanPreferencesKey("show_profile_nav")
        val SHOW_CONTINUE_READING = booleanPreferencesKey("show_continue_reading")
        val SHOW_RECENTLY_ADDED = booleanPreferencesKey("show_recently_added")
        val SHOW_RECOMMENDATIONS = booleanPreferencesKey("show_recommendations")
    }

    val readerSettings: Flow<ReaderSettings> = context.readerSettingsDataStore.data
        .map { preferences ->
            ReaderSettings(
                fontSize = (preferences[PreferencesKeys.FONT_SIZE] ?: ReaderSettings.default().fontSize.value).sp,
                lineHeight = (preferences[PreferencesKeys.LINE_HEIGHT] ?: ReaderSettings.default().lineHeight.value).sp,
                theme = ReadingTheme.valueOf(preferences[PreferencesKeys.THEME] ?: ReadingTheme.DEFAULT.name),
                fontFamily = when (preferences[PreferencesKeys.FONT_FAMILY]) {
                    "Serif" -> FontFamily.Serif
                    "Monospace" -> FontFamily.Monospace
                    else -> FontFamily.Default
                },
                contentPadding = PaddingValues((preferences[PreferencesKeys.CONTENT_PADDING] ?: ReaderSettings.default().contentPadding.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr).value).dp),
                textAlignment = when (preferences[PreferencesKeys.TEXT_ALIGNMENT]) {
                    "Left" -> TextAlign.Left
                    "Right" -> TextAlign.Right
                    "Center" -> TextAlign.Center
                    "Justify" -> TextAlign.Justify
                    "End" -> TextAlign.End
                    else -> TextAlign.Start
                },
                screenOrientation = ScreenOrientation.valueOf(preferences[PreferencesKeys.SCREEN_ORIENTATION] ?: ScreenOrientation.DEFAULT.name),
                appTheme = ThemeMode.valueOf(preferences[PreferencesKeys.APP_THEME] ?: ThemeMode.SYSTEM.name),
                backgroundTexture = preferences[PreferencesKeys.BACKGROUND_TEXTURE] ?: ReaderSettings.default().backgroundTexture,
                paragraphSpacing = (preferences[PreferencesKeys.PARAGRAPH_SPACING] ?: ReaderSettings.default().paragraphSpacing.value).dp,
                textMarginHorizontal = (preferences[PreferencesKeys.TEXT_MARGIN_HORIZONTAL] ?: ReaderSettings.default().textMarginHorizontal.value).dp,
                enableVerticalScroll = preferences[PreferencesKeys.ENABLE_VERTICAL_SCROLL] ?: ReaderSettings.default().enableVerticalScroll,
                ttsSpeed = preferences[PreferencesKeys.TTS_SPEED] ?: ReaderSettings.default().ttsSpeed,
                accentColor = preferences[PreferencesKeys.ACCENT_COLOR] ?: ReaderSettings.default().accentColor,
                appIcon = preferences[PreferencesKeys.APP_ICON] ?: ReaderSettings.default().appIcon,
                showHomeNav = preferences[PreferencesKeys.SHOW_HOME_NAV] ?: ReaderSettings.default().showHomeNav,
                showLibraryNav = preferences[PreferencesKeys.SHOW_LIBRARY_NAV] ?: ReaderSettings.default().showLibraryNav,
                showAudioHomeNav = preferences[PreferencesKeys.SHOW_AUDIO_HOME_NAV] ?: ReaderSettings.default().showAudioHomeNav,
                showCharactersNav = preferences[PreferencesKeys.SHOW_CHARACTERS_NAV] ?: ReaderSettings.default().showCharactersNav,
                showTimelineNav = preferences[PreferencesKeys.SHOW_TIMELINE_NAV] ?: ReaderSettings.default().showTimelineNav,
                showProfileNav = preferences[PreferencesKeys.SHOW_PROFILE_NAV] ?: ReaderSettings.default().showProfileNav,
                showContinueReading = preferences[PreferencesKeys.SHOW_CONTINUE_READING] ?: ReaderSettings.default().showContinueReading,
                showRecentlyAdded = preferences[PreferencesKeys.SHOW_RECENTLY_ADDED] ?: ReaderSettings.default().showRecentlyAdded,
                showRecommendations = preferences[PreferencesKeys.SHOW_RECOMMENDATIONS] ?: ReaderSettings.default().showRecommendations
            )
        }

    suspend fun updateFontSize(fontSize: Float) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.FONT_SIZE] = fontSize
        }
    }

    suspend fun updateLineHeight(lineHeight: Float) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.LINE_HEIGHT] = lineHeight
        }
    }

    suspend fun updateTheme(theme: ReadingTheme) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.THEME] = theme.name
        }
    }

    suspend fun updateFontFamily(fontFamily: FontFamily) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.FONT_FAMILY] = when (fontFamily) {
                FontFamily.Serif -> "Serif"
                FontFamily.Monospace -> "Monospace"
                else -> "Default"
            }
        }
    }

    suspend fun updateContentPadding(padding: Float) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.CONTENT_PADDING] = padding
        }
    }

    suspend fun updateTextAlignment(alignment: TextAlign) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.TEXT_ALIGNMENT] = when (alignment) {
                TextAlign.Left -> "Left"
                TextAlign.Right -> "Right"
                TextAlign.Center -> "Center"
                TextAlign.Justify -> "Justify"
                TextAlign.End -> "End"
                else -> "Start"
            }
        }
    }

    suspend fun updateScreenOrientation(orientation: ScreenOrientation) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.SCREEN_ORIENTATION] = orientation.name
        }
    }

    suspend fun updateAppTheme(appTheme: ThemeMode) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.APP_THEME] = appTheme.name
        }
    }

    suspend fun updateBackgroundTexture(texture: String) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.BACKGROUND_TEXTURE] = texture
        }
    }

    suspend fun updateParagraphSpacing(spacing: Float) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.PARAGRAPH_SPACING] = spacing
        }
    }

    suspend fun updateTextMarginHorizontal(margin: Float) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.TEXT_MARGIN_HORIZONTAL] = margin
        }
    }

    suspend fun updateEnableVerticalScroll(enabled: Boolean) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.ENABLE_VERTICAL_SCROLL] = enabled
        }
    }

    suspend fun updateTtsSpeed(speed: Float) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.TTS_SPEED] = speed
        }
    }

    suspend fun updateAccentColor(color: String) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.ACCENT_COLOR] = color
        }
    }

    suspend fun updateAppIcon(icon: String) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.APP_ICON] = icon
        }
    }

    suspend fun updateShowHomeNav(show: Boolean) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.SHOW_HOME_NAV] = show
        }
    }

    suspend fun updateShowLibraryNav(show: Boolean) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.SHOW_LIBRARY_NAV] = show
        }
    }

    suspend fun updateShowAudioHomeNav(show: Boolean) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.SHOW_AUDIO_HOME_NAV] = show
        }
    }

    suspend fun updateShowCharactersNav(show: Boolean) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.SHOW_CHARACTERS_NAV] = show
        }
    }

    suspend fun updateShowTimelineNav(show: Boolean) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.SHOW_TIMELINE_NAV] = show
        }
    }

    suspend fun updateShowProfileNav(show: Boolean) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.SHOW_PROFILE_NAV] = show
        }
    }

    suspend fun updateShowContinueReading(show: Boolean) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.SHOW_CONTINUE_READING] = show
        }
    }

    suspend fun updateShowRecentlyAdded(show: Boolean) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.SHOW_RECENTLY_ADDED] = show
        }
    }

    suspend fun updateShowRecommendations(show: Boolean) {
        context.readerSettingsDataStore.edit { settings ->
            settings[PreferencesKeys.SHOW_RECOMMENDATIONS] = show
        }
    }

    suspend fun resetReaderSettings() {
        context.readerSettingsDataStore.edit { it.clear() }
    }
}
