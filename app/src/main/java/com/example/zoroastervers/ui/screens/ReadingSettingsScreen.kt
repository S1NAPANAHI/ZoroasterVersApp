package com.example.zoroastervers.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.zoroastervers.ui.reader.ReaderSettingsViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReadingSettingsScreen(
    onNavigateBack: () -> Unit,
    readerSettingsViewModel: ReaderSettingsViewModel = hiltViewModel()
) {
    val readerSettings by readerSettingsViewModel.settings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reading Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    TextButton(onClick = onNavigateBack) {
                        Text("Done")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Typography Section
            item {
                ThemeSettingsSectionTitle("Typography")
            }

            // Font Size Setting
            item {
                FontSizeSlider(
                    label = "Reading Font Size",
                    fontSize = readerSettings.fontSize,
                    onFontSizeChanged = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(fontSize = it)) }
                )
            }

            // Line Spacing Setting
            item {
                LineSpacingSlider(
                    lineSpacing = readerSettings.lineHeight.value / readerSettings.fontSize.value,
                    onLineSpacingChanged = {
                        readerSettingsViewModel.onSettingsChanged(readerSettings.copy(lineHeight = (it * readerSettings.fontSize.value).sp))
                    }
                )
            }

            // Font Family Setting
            item {
                FontFamilySelector(
                    currentFontFamily = readerSettings.fontFamily,
                    onFontFamilySelected = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(fontFamily = it)) }
                )
            }

            // Content Padding Setting
            item {
                ContentPaddingSlider(
                    currentPadding = readerSettings.contentPadding.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr).value,
                    onPaddingChanged = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(contentPadding = PaddingValues(it.dp))) }
                )
            }

            // Paragraph Spacing Setting
            item {
                ParagraphSpacingSlider(
                    paragraphSpacing = readerSettings.paragraphSpacing.value,
                    onParagraphSpacingChanged = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(paragraphSpacing = it.dp)) }
                )
            }

            // Text Margins Setting
            item {
                TextMarginSlider(
                    textMargin = readerSettings.textMarginHorizontal.value,
                    onTextMarginChanged = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(textMarginHorizontal = it.dp)) }
                )
            }

            // Text Alignment Setting
            item {
                TextAlignmentSelector(
                    currentAlignment = readerSettings.textAlignment,
                    onAlignmentSelected = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(textAlignment = it)) }
                )
            }

            // Screen Orientation Setting
            item {
                ScreenOrientationSelector(
                    currentOrientation = readerSettings.screenOrientation,
                    onOrientationSelected = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(screenOrientation = it)) }
                )
            }

            // Vertical Scrolling Setting
            item {
                VerticalScrollingSwitch(
                    enabled = readerSettings.enableVerticalScroll,
                    onEnabledChanged = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(enableVerticalScroll = it)) }
                )
            }

            // TTS Speed Setting
            item {
                TTSSpeedSlider(
                    ttsSpeed = readerSettings.ttsSpeed,
                    onTtsSpeedChanged = { readerSettingsViewModel.onSettingsChanged(readerSettings.copy(ttsSpeed = it)) }
                )
            }

            // Preview Section
            item {
                ThemeSettingsSectionTitle("Preview")
            }

            item {
                ReadingPreview(
                    readerTheme = readerSettings.theme,
                    fontSize = readerSettings.fontSize,
                    lineSpacing = readerSettings.lineHeight.value / readerSettings.fontSize.value
                )
            }
        }
    }
}
