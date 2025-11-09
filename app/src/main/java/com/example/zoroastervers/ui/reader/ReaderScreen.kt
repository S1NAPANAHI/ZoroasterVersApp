package com.example.zoroastervers.ui.reader

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.zoroastervers.service.CuratedVoice

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    bookId: String?,
    viewModel: ReaderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val voices by viewModel.voices.collectAsStateWithLifecycle()
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(bookId) {
        bookId?.let { viewModel.loadChapter(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.currentChapter?.title ?: "") },
                actions = {
                    IconButton(onClick = { showSettings = !showSettings }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar {
                IconButton(onClick = { viewModel.startTTS() }) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play")
                }
                IconButton(onClick = { viewModel.pauseTTS() }) {
                    Icon(Icons.Default.Pause, contentDescription = "Pause")
                }
                IconButton(onClick = { viewModel.stopTTS() }) {
                    Icon(Icons.Default.Stop, contentDescription = "Stop")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (showSettings) {
                TtsSettings(
                    voices = voices,
                    onVoiceSelected = { viewModel.setVoice(it) },
                    onSpeedChange = { viewModel.setTTSSpeed(it) },
                    onPitchChange = { viewModel.setPitch(it) }
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp)
            ) {
                item {
                    Text(uiState.currentChapter?.content ?: "")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TtsSettings(
    voices: List<CuratedVoice>,
    onVoiceSelected: (CuratedVoice) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit
) {
    var speed by remember { mutableStateOf(1f) }
    var pitch by remember { mutableStateOf(1f) }
    var expanded by remember { mutableStateOf(false) }
    var selectedVoice by remember { mutableStateOf<CuratedVoice?>(null) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Voice Selection", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(voices) { voice ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(8.dp)
                        .clickable(
                            onClick = {
                                selectedVoice = voice
                                onVoiceSelected(voice)
                            },
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() })
                ) {
                    Icon(imageVector = voice.icon, contentDescription = voice.name, modifier = Modifier.size(48.dp).clip(CircleShape))
                    Text(voice.name, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Speed: ${String.format("%.1fx", speed)}", style = MaterialTheme.typography.titleMedium)
        Slider(
            value = speed,
            onValueChange = { 
                speed = it
                onSpeedChange(it)
            },
            valueRange = 0.5f..2.0f,
            steps = 5
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Pitch: ${String.format("%.1fx", pitch)}", style = MaterialTheme.typography.titleMedium)
        Slider(
            value = pitch,
            onValueChange = { 
                pitch = it 
                onPitchChange(it)
            },
            valueRange = 0.5f..2.0f,
            steps = 5
        )
    }
}