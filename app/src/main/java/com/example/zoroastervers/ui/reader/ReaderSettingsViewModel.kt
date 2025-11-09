
package com.example.zoroastervers.ui.reader

import android.net.Uri
import android.app.Application
import android.content.ComponentName
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReaderSettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val application: Application
) : ViewModel() {

    val settings: StateFlow<ReaderSettings> = settingsRepository.getReaderSettings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ReaderSettings.default()
        )

    fun onSettingsChanged(settings: ReaderSettings) {
        viewModelScope.launch {
            settingsRepository.saveReaderSettings(settings)
        }
    }

    fun updateWallpaperUri(uri: Uri?) {
        viewModelScope.launch {
            val currentSettings = settings.value
            settingsRepository.saveReaderSettings(currentSettings.copy(wallpaperUri = uri?.toString(), wallpaperPreset = null))
        }
    }

    fun updateWallpaperPreset(presetName: String) {
        viewModelScope.launch {
            val currentSettings = settings.value
            settingsRepository.saveReaderSettings(currentSettings.copy(wallpaperUri = null, wallpaperPreset = presetName))
        }
    }

    fun updateAppIcon(iconName: String) {
        viewModelScope.launch {
            val currentSettings = settings.value
            settingsRepository.saveReaderSettings(currentSettings.copy(appIcon = iconName))

            val packageManager = application.packageManager
            val packageName = application.packageName

            val componentNameDefault = ComponentName(packageName, "$packageName.MainActivity")
            val componentNameAlias1 = ComponentName(packageName, "$packageName.MainActivityAlias1")
            val componentNameAlias2 = ComponentName(packageName, "$packageName.MainActivityAlias2")

            val components = listOf(componentNameDefault, componentNameAlias1, componentNameAlias2)

            components.forEach { component ->
                val newState = if (component.className.contains(iconName, ignoreCase = true) || (iconName == "Default" && component == componentNameDefault)) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                }
                if (packageManager.getComponentEnabledSetting(component) != newState) {
                    packageManager.setComponentEnabledSetting(
                        component,
                        newState,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
        }
    }

    fun resetSettings() {
        viewModelScope.launch {
            settingsRepository.resetReaderSettings()
        }
    }
}
