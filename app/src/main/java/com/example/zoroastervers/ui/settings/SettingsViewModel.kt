package com.example.zoroastervers.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.preferences.UserPreferences
import com.example.zoroastervers.ui.theme.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val fontSize: Float = 18f,
    val lineSpacing: Float = 1.5f,
    val typographyStyle: String = "default",
    val autoScrollSpeed: Int = 30,
    val enableAutoScroll: Boolean = false,
    val keepScreenOn: Boolean = false,
    val enableNightMode: Boolean = false,
    val enableAudio: Boolean = false,
    val audioSpeed: Float = 1.0f,
    val audioVolume: Float = 0.8f,
    val highlightEnabled: Boolean = true,
    val notesEnabled: Boolean = true,
    val bookmarksEnabled: Boolean = true,
    val dailyReminderEnabled: Boolean = false,
    val reminderTime: String = "08:00",
    val studyGoalMinutes: Int = 15,
    val analyticsEnabled: Boolean = false,
    val cloudSyncEnabled: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observePreferences()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            combine(
                userPreferences.themeMode,
                userPreferences.dynamicColor,
                userPreferences.fontSize,
                userPreferences.lineSpacing,
                userPreferences.typographyStyle,
                userPreferences.autoScrollSpeed,
                userPreferences.enableAutoScroll,
                userPreferences.keepScreenOn,
                userPreferences.enableNightMode,
                userPreferences.enableAudio,
                userPreferences.audioSpeed,
                userPreferences.audioVolume,
                userPreferences.highlightEnabled,
                userPreferences.notesEnabled,
                userPreferences.bookmarksEnabled,
                userPreferences.dailyReminderEnabled,
                userPreferences.reminderTime,
                userPreferences.studyGoalMinutes,
                userPreferences.analyticsEnabled,
                userPreferences.cloudSyncEnabled
            ) { values ->
                SettingsUiState(
                    themeMode = values[0] as ThemeMode,
                    dynamicColor = values[1] as Boolean,
                    fontSize = values[2] as Float,
                    lineSpacing = values[3] as Float,
                    typographyStyle = values[4] as String,
                    autoScrollSpeed = values[5] as Int,
                    enableAutoScroll = values[6] as Boolean,
                    keepScreenOn = values[7] as Boolean,
                    enableNightMode = values[8] as Boolean,
                    enableAudio = values[9] as Boolean,
                    audioSpeed = values[10] as Float,
                    audioVolume = values[11] as Float,
                    highlightEnabled = values[12] as Boolean,
                    notesEnabled = values[13] as Boolean,
                    bookmarksEnabled = values[14] as Boolean,
                    dailyReminderEnabled = values[15] as Boolean,
                    reminderTime = values[16] as String,
                    studyGoalMinutes = values[17] as Int,
                    analyticsEnabled = values[18] as Boolean,
                    cloudSyncEnabled = values[19] as Boolean
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }    
    // Theme settings
    fun updateThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            userPreferences.updateThemeMode(themeMode)
        }
    }
    
    fun updateDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.updateDynamicColor(enabled)
        }
    }
    
    // Reading settings
    fun updateFontSize(size: Float) {
        viewModelScope.launch {
            userPreferences.updateFontSize(size)
        }
    }
    
    fun updateLineSpacing(spacing: Float) {
        viewModelScope.launch {
            userPreferences.updateLineSpacing(spacing)
        }
    }
    
    fun updateTypographyStyle(style: String) {
        viewModelScope.launch {
            userPreferences.updateTypographyStyle(style)
        }
    }
    
    // Reading behavior
    fun updateAutoScrollSpeed(speed: Int) {
        viewModelScope.launch {
            userPreferences.updateAutoScrollSpeed(speed)
        }
    }
    
    fun updateEnableAutoScroll(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.updateEnableAutoScroll(enabled)
        }
    }
    
    fun updateKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.updateKeepScreenOn(enabled)
        }
    }
    
    fun updateEnableNightMode(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.updateEnableNightMode(enabled)
        }
    }
    
    // Audio settings
    fun updateEnableAudio(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.updateEnableAudio(enabled)
        }
    }
    
    fun updateAudioSpeed(speed: Float) {
        viewModelScope.launch {
            userPreferences.updateAudioSpeed(speed)
        }
    }
    
    fun updateAudioVolume(volume: Float) {
        viewModelScope.launch {
            userPreferences.updateAudioVolume(volume)
        }
    }
    
    // Study features
    fun updateHighlightEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.updateHighlightEnabled(enabled)
        }
    }
    
    fun updateNotesEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.updateNotesEnabled(enabled)
        }
    }
    
    fun updateBookmarksEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.updateBookmarksEnabled(enabled)
        }
    }
    
    // Notifications
    fun updateDailyReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.updateDailyReminderEnabled(enabled)
        }
    }
    
    fun updateReminderTime(time: String) {
        viewModelScope.launch {
            userPreferences.updateReminderTime(time)
        }
    }
    
    fun updateStudyGoalMinutes(minutes: Int) {
        viewModelScope.launch {
            userPreferences.updateStudyGoalMinutes(minutes)
        }
    }
    
    // Privacy and sync
    fun updateAnalyticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.updateAnalyticsEnabled(enabled)
        }
    }

    fun updateCloudSyncEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.updateCloudSyncEnabled(enabled)
        }
    }
    
    // Utility functions
    fun resetToDefaults() {
        viewModelScope.launch {
            // Reset all preferences to default values
            userPreferences.updateThemeMode(ThemeMode.SYSTEM)
            userPreferences.updateDynamicColor(true)
            userPreferences.updateFontSize(18f)
            userPreferences.updateLineSpacing(1.5f)
            userPreferences.updateTypographyStyle("default")
            userPreferences.updateAutoScrollSpeed(30)
            userPreferences.updateEnableAutoScroll(false)
            userPreferences.updateKeepScreenOn(false)
            userPreferences.updateEnableNightMode(false)
            userPreferences.updateEnableAudio(false)
            userPreferences.updateAudioSpeed(1.0f)
            userPreferences.updateAudioVolume(0.8f)
            userPreferences.updateHighlightEnabled(true)
            userPreferences.updateNotesEnabled(true)
            userPreferences.updateBookmarksEnabled(true)
            userPreferences.updateDailyReminderEnabled(false)
            userPreferences.updateReminderTime("08:00")
            userPreferences.updateStudyGoalMinutes(15)
            userPreferences.updateAnalyticsEnabled(false)
            userPreferences.updateCloudSyncEnabled(false)
        }
    }
    
    fun exportSettings(): String {
        // Export current settings as JSON for backup
        val currentState = _uiState.value
        return """
            {
                "themeMode": "${currentState.themeMode}",
                "dynamicColor": ${currentState.dynamicColor},
                "fontSize": ${currentState.fontSize},
                "lineSpacing": ${currentState.lineSpacing},
                "typographyStyle": "${currentState.typographyStyle}",
                "autoScrollSpeed": ${currentState.autoScrollSpeed},
                "enableAutoScroll": ${currentState.enableAutoScroll},
                "keepScreenOn": ${currentState.keepScreenOn},
                "enableNightMode": ${currentState.enableNightMode},
                "enableAudio": ${currentState.enableAudio},
                "audioSpeed": ${currentState.audioSpeed},
                "audioVolume": ${currentState.audioVolume},
                "highlightEnabled": ${currentState.highlightEnabled},
                "notesEnabled": ${currentState.notesEnabled},
                "bookmarksEnabled": ${currentState.bookmarksEnabled},
                "dailyReminderEnabled": ${currentState.dailyReminderEnabled},
                "reminderTime": "${currentState.reminderTime}",
                "studyGoalMinutes": ${currentState.studyGoalMinutes},
                "analyticsEnabled": ${currentState.analyticsEnabled},
                "cloudSyncEnabled": ${currentState.cloudSyncEnabled}
            }
        """.trimIndent()
    }
}
