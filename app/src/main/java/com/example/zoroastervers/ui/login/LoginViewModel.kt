package com.example.zoroastervers.ui.login

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.preferences.WallpaperRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val wallpaperRepository: WallpaperRepository
) : ViewModel() {
    val wallpaperUri = wallpaperRepository.wallpaperUriFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val presetName = wallpaperRepository.presetNameFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    suspend fun setWallpaperUri(uri: Uri?) {
        wallpaperRepository.setWallpaperUri(uri)
    }

    suspend fun setPreset(name: String?) {
        wallpaperRepository.setPreset(name)
    }
}
