package com.example.zoroastervers.ui.reader

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.zoroastervers.ui.theme.ThemeMode

data class ReaderSettings(
    val fontSize: TextUnit,
    val lineHeight: TextUnit,
    val theme: ReadingTheme,
    val fontFamily: FontFamily,
    val contentPadding: PaddingValues,
    val textAlignment: TextAlign,
    val screenOrientation: ScreenOrientation,
    val appTheme: ThemeMode,
    val backgroundTexture: String,
    val paragraphSpacing: Dp,
    val textMarginHorizontal: Dp,
    val enableVerticalScroll: Boolean,
    val ttsSpeed: Float,
    val accentColor: String,
    val appIcon: String,
    val showHomeNav: Boolean,
    val showLibraryNav: Boolean,
    val showAudioHomeNav: Boolean,
    val showCharactersNav: Boolean,
    val showTimelineNav: Boolean,
    val showProfileNav: Boolean,
    val showContinueReading: Boolean,
    val showRecentlyAdded: Boolean,
    val showRecommendations: Boolean,
    val wallpaperUri: String? = null,
    val wallpaperPreset: String? = null
) {
    companion object {
        fun default() = ReaderSettings(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            theme = ReadingTheme.DEFAULT,
            fontFamily = FontFamily.Default,
            contentPadding = PaddingValues(16.dp),
            textAlignment = TextAlign.Start,
            screenOrientation = ScreenOrientation.DEFAULT,
            appTheme = ThemeMode.SYSTEM,
            backgroundTexture = "",
            paragraphSpacing = 8.dp,
            textMarginHorizontal = 16.dp,
            enableVerticalScroll = true,
            ttsSpeed = 1.0f,
            accentColor = "#6200EE",
            appIcon = "Default",
            showHomeNav = true,
            showLibraryNav = true,
            showAudioHomeNav = true,
            showCharactersNav = true,
            showTimelineNav = true,
            showProfileNav = true,
            showContinueReading = true,
            showRecentlyAdded = true,
            showRecommendations = true,
            wallpaperUri = null,
            wallpaperPreset = "Default"
        )
    }
}
