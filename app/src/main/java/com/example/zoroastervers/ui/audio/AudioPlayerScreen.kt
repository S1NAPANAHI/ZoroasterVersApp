
package com.example.zoroastervers.ui.audio

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.zoroastervers.ui.audio.AudioPlayerUiState
import com.example.zoroastervers.ui.audio.AudioPlayerViewModel
import java.util.Locale

enum class CoverArtDisplayMode {
    Cover, Visualizer, Transcript
}

@Composable
fun AudioPlayerScreen(navController: NavController, episodeId: String) {
    val viewModel: AudioPlayerViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    var showSleepTimer by remember { mutableStateOf(false) }
    var showChapters by remember { mutableStateOf(false) }
    var showEqualizer by remember { mutableStateOf(false) }
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var displayMode by remember { mutableStateOf(CoverArtDisplayMode.Cover) }

    val cycleDisplayMode = {
        displayMode = when (displayMode) {
            CoverArtDisplayMode.Cover -> CoverArtDisplayMode.Visualizer
            CoverArtDisplayMode.Visualizer -> CoverArtDisplayMode.Transcript
            CoverArtDisplayMode.Transcript -> CoverArtDisplayMode.Cover
        }
    }

    LaunchedEffect(episodeId) {
        viewModel.loadAudio(episodeId)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Dynamic Background
            DynamicBackgroundFromCover(
                coverArtUrl = uiState.audiobook?.coverArtUrl,
                modifier = Modifier.fillMaxSize()
            )

            // Main Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                PlayerTopAppBar(
                    navController = navController,
                    title = uiState.currentChapter?.title ?: "Chapter 1",
                    uiState = uiState,
                    onSleepTimerClick = { showSleepTimer = true },
                    onCastClick = { /*TODO*/ },
                    onEqualizerClick = { showEqualizer = true },
                    viewModel = viewModel
                )

                val coverArtWeight by animateFloatAsState(
                    targetValue = if (displayMode == CoverArtDisplayMode.Cover) 1f else 0.5f,
                    animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
                    label = ""
                )

                val placeholderWeight by animateFloatAsState(
                    targetValue = if (displayMode == CoverArtDisplayMode.Cover) 0f else 0.5f,
                    animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
                    label = ""
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (coverArtWeight > 0f) {
                        CoverArtSection(
                            coverArtUrl = uiState.audiobook?.coverArtUrl,
                            bookTitle = if (displayMode == CoverArtDisplayMode.Cover) uiState.audiobook?.title ?: "The Count of Monte Cristo" else "",
                            author = if (displayMode == CoverArtDisplayMode.Cover) uiState.audiobook?.author ?: "Alexandre Dumas" else "",
                            onClick = cycleDisplayMode,
                            modifier = Modifier.weight(coverArtWeight)
                        )
                    }

                    if (placeholderWeight > 0f) {
                        Box(modifier = Modifier
                            .weight(placeholderWeight)
                            .alpha(if (displayMode == CoverArtDisplayMode.Cover) 0f else 1f)) {
                            when (displayMode) {
                                CoverArtDisplayMode.Visualizer -> AudioVisualizer(isPlaying = uiState.isPlaying)
                                CoverArtDisplayMode.Transcript -> TranscriptView(
                                    isPlaying = uiState.isPlaying,
                                    transcriptLines = uiState.generatedTranscript,
                                    highlightedLineIndex = uiState.highlightedTranscriptLine,
                                    onGenerateTranscriptClick = { viewModel.generateTranscript() },
                                    isGeneratingTranscript = uiState.isGeneratingTranscript
                                )
                                else -> {}
                            }
                        }
                    }
                }


                ProgressSection(
                    currentPosition = uiState.currentPosition,
                    duration = uiState.duration,
                    onSeek = viewModel::seekTo,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                MainControlsSection(
                    isPlaying = uiState.isPlaying,
                    onPlayPause = viewModel::togglePlayPause,
                    onRewind = { viewModel.rewindBy(1000L) },
                    onFastForward = { viewModel.fastForwardBy(1000L) },
                    onSkipToPrevious = { viewModel.skipToPrevious() },
                    onSkipToNext = { viewModel.skipToNext() },
                    modifier = Modifier.padding(vertical = 24.dp)
                )

                VolumeAndSpeedControls(
                    volume = uiState.volume,
                    playbackSpeed = uiState.playbackSpeed,
                    onVolumeChange = viewModel::setVolume,
                    onSpeedChange = viewModel::setPlaybackSpeed,
                    onBookmark = viewModel::addBookmark,
                    onLock = { viewModel.togglePlayerLock() },
                    onChapters = { showChapters = true },
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )
            }
        }

        if (showSleepTimer) {
            SleepTimerDialog(
                onDismiss = { showSleepTimer = false },
                onSetTimer = { viewModel.startSleepTimer(it * 60 * 1000L) }
            )
        }

        /*if (showChapters) {
            ChapterNavigationDialog(
                chapters = uiState.chapters,
                currentChapter = uiState.currentChapter,
                onChapterSelected = { viewModel.seekToChapter(it); showChapters = false },
                onDismiss = { showChapters = false }
            )
        }
        if (showEqualizer) {
            EqualizerDialog(
                onDismiss = { showEqualizer = false },
                viewModel = viewModel,
                onSavePresetClick = { showSavePresetDialog = true }
            )
        }

        if (showSavePresetDialog) {
            SavePresetDialog(
                onDismiss = { showSavePresetDialog = false },
                onSave = { viewModel.savePreset(it) },
                existingNames = uiState.presets.map { it.name }
            )
        }*/
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerTopAppBar(
    navController: NavController,
    title: String,
    uiState: AudioPlayerUiState,
    onSleepTimerClick: () -> Unit,
    onCastClick: () -> Unit,
    onEqualizerClick: () -> Unit,
    viewModel: AudioPlayerViewModel
) {
    var sleepTimerIndex by remember { mutableIntStateOf(0) }
    val sleepTimerDurations = listOf(0, 5, 10, 15, 30, 60) // in minutes
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.Default.SkipPrevious, contentDescription = "Back")
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            BadgedBox(badge = {
                if (uiState.sleepTimerState.remainingTime > 0) {
                    Badge(
                        modifier = Modifier.offset(x = (-8).dp, y = (-8).dp)
                    ) {
                        Text(text = formatMillis(uiState.sleepTimerState.remainingTime))
                    }
                }
            }) {
                Icon(
                    imageVector = Icons.Default.NightsStay,
                    contentDescription = "Sleep Timer",
                    modifier = Modifier
                        .combinedClickable(
                            onClick = {
                                sleepTimerIndex = (sleepTimerIndex + 1) % sleepTimerDurations.size
                                val duration = sleepTimerDurations[sleepTimerIndex]
                                viewModel.startSleepTimer(duration * 60 * 1000L)
                                val message =
                                    if (duration > 0) "Sleep timer set to $duration minutes" else "Sleep timer off"
                                Toast
                                    .makeText(context, message, Toast.LENGTH_SHORT)
                                    .show()
                            },
                            onLongClick = { onSleepTimerClick() }
                        )
                        .padding(8.dp)
                )
            }
            IconButton(onClick = onCastClick) {
                Icon(Icons.Default.Cast, contentDescription = "Cast to device")
            }
            IconButton(onClick = onEqualizerClick) {
                Icon(Icons.Default.Equalizer, contentDescription = "Equalizer")
            }
        }
    }
}


@Composable
fun SleepTimerDialog(
    onDismiss: () -> Unit,
    onSetTimer: (Long) -> Unit
) {
    var customMinutes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sleep Timer") },
        text = {
            Column {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickTimerButton(5) { onSetTimer(5); onDismiss() }
                    QuickTimerButton(10) { onSetTimer(10); onDismiss() }
                    QuickTimerButton(15) { onSetTimer(15); onDismiss() }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = customMinutes,
                    onValueChange = { customMinutes = it },
                    label = { Text("Custom (minutes)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    customMinutes.toLongOrNull()?.let { onSetTimer(it) }
                    onDismiss()
                },
                enabled = customMinutes.toIntOrNull() != null
            ) {
                Text("Set Custom")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun QuickTimerButton(minutes: Int, onClick: () -> Unit) {
    Button(onClick = onClick) {
        Text("$minutes min")
    }
}

fun formatMillis(millis: Long): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}
