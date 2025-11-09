package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.preferences.ReaderSettingsDataStore
import com.example.zoroastervers.ui.reader.ReaderSettings
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val readerSettingsDataStore: ReaderSettingsDataStore
) {
    fun getReaderSettings(): Flow<ReaderSettings> {
        return readerSettingsDataStore.readerSettings
    }

    suspend fun saveReaderSettings(settings: ReaderSettings) {
        readerSettingsDataStore.updateFontSize(settings.fontSize.value)
        readerSettingsDataStore.updateLineHeight(settings.lineHeight.value)
        readerSettingsDataStore.updateTheme(settings.theme)
        readerSettingsDataStore.updateFontFamily(settings.fontFamily)
        readerSettingsDataStore.updateContentPadding(settings.contentPadding.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr).value)
        readerSettingsDataStore.updateTextAlignment(settings.textAlignment)
        readerSettingsDataStore.updateScreenOrientation(settings.screenOrientation)
        readerSettingsDataStore.updateAppTheme(settings.appTheme)
    }

    suspend fun resetReaderSettings() {
        readerSettingsDataStore.resetReaderSettings()
    }
}
