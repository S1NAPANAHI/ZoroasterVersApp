package com.example.zoroastervers.ui.audio

import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.media.audiofx.Visualizer
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.zoroastervers.util.formatMillis
import kotlinx.coroutines.launch

@Composable
fun ModernAudioPlayerScreen(onBack: () -> Unit) {
    val viewModel: AudioPlayerViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current // Get context

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        PlayerHeader(onBack, uiState.audiobook?.title ?: "Unknown Title")
        Spacer(modifier = Modifier.height(32.dp))
        CoverArt(uiState.audiobook?.coverArtUrl)
        Spacer(modifier = Modifier.height(16.dp))
        TrackInfo(uiState.audiobook?.title ?: "", uiState.audiobook?.author ?: "")
        Spacer(modifier = Modifier.height(16.dp))
        PlaybackProgress(
            currentPosition = uiState.currentPosition,
            duration = uiState.duration,
            selectionStart = uiState.selectionStart,
            selectionEnd = uiState.selectionEnd,
            onSelectionStartChange = viewModel::setSelectionStart,
            onSelectionEndChange = viewModel::setSelectionEnd
        )
        Spacer(modifier = Modifier.height(8.dp))
        PlaybackControls(isPlaying = uiState.isPlaying, onTogglePlayPause = viewModel::togglePlayPause)
        Spacer(modifier = Modifier.height(24.dp))
        ActionButtons(onBookmark = viewModel::addBookmark, onSpeedChange = { viewModel.setPlaybackSpeed(it) }, onSeekBack = { viewModel.seekBack() }, onSeekForward = { viewModel.seekForward() })
        Spacer(modifier = Modifier.height(24.dp))
        AudioVisualizer(isPlaying = uiState.isPlaying, audioSessionId = uiState.audioSessionId)
        TranscriptView(
            isPlaying = uiState.isPlaying,
            transcriptLines = uiState.generatedTranscript,
            highlightedLineIndex = uiState.highlightedTranscriptLine,
            onGenerateTranscriptClick = viewModel::generateTranscript,
            isGeneratingTranscript = uiState.isGeneratingTranscript
        )
    }

    // Observe videoClipOutputUri and show dialog
    uiState.videoClipOutputUri?.let { outputUri ->
        AlertDialog(
            onDismissRequest = { viewModel.clearVideoClipOutputUri() },
            title = { Text("Video Clip Generated!") },
            text = { Text("Your audio clip has been successfully generated. What would you like to do?") },
            confirmButton = {
                TextButton(onClick = {
                    // Share video
                    val shareIntent: Intent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_STREAM, outputUri)
                        type = "video/mp4"
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share video to..."))
                    viewModel.clearVideoClipOutputUri()
                }) {
                    Text("Share Video")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    // Save to gallery
                    MediaScannerConnection.scanFile(
                        context,
                        arrayOf(outputUri.path),
                        arrayOf("video/mp4")
                    ) { path, uri ->
                        // Optionally show a toast or notification that the file is saved
                    }
                    viewModel.clearVideoClipOutputUri()
                }) {
                    Text("Save to Gallery")
                }
            }
        )
    }
}

@Composable
fun PlayerHeader(onBack: () -> Unit, title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        IconButton(onClick = { /* More options */ }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More options")
        }
    }
}

@Composable
fun CoverArt(coverArtUrl: String?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(MaterialTheme.shapes.medium)
            .background(Color.Gray.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
    ) {
        if (coverArtUrl != null) {
            Image(
                painter = rememberAsyncImagePainter(coverArtUrl),
                contentDescription = "Cover Art",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                Icons.Default.Add,
                contentDescription = "No cover art",
                modifier = Modifier.size(100.dp),
                tint = Color.White
            )
        }
    }
}

@Composable
fun TrackInfo(title: String, author: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = author,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun PlaybackProgress(
    currentPosition: Long,
    duration: Long,
    selectionStart: Long,
    selectionEnd: Long,
    onSelectionStartChange: (Long) -> Unit,
    onSelectionEndChange: (Long) -> Unit
) {
    Column {
        RangeSlider(
            value = selectionStart.toFloat()..selectionEnd.toFloat(),
            onValueChange = { range ->
                onSelectionStartChange(range.start.toLong())
                onSelectionEndChange(range.endInclusive.toLong())
            },
            valueRange = 0f..duration.toFloat().coerceAtLeast(1f),
            modifier = Modifier.fillMaxWidth()
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = formatMillis(selectionStart), style = MaterialTheme.typography.labelSmall)
            Text(text = formatMillis(selectionEnd), style = MaterialTheme.typography.labelSmall)
        }
    }
}


@Composable
fun PlaybackControls(isPlaying: Boolean, onTogglePlayPause: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { /* TODO */ }) { Icon(Icons.Default.SkipPrevious, "Previous", modifier = Modifier.size(42.dp)) }
        IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(64.dp)) {
            // Use a play/pause icon based on isPlaying state
        }
        IconButton(onClick = { /* TODO */ }) { Icon(Icons.Default.SkipPrevious, "Next", modifier = Modifier.size(42.dp)) }
    }
}

@Composable
fun ActionButtons(onBookmark: () -> Unit, onSpeedChange: (Float) -> Unit, onSeekBack: () -> Unit, onSeekForward: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        IconButton(onClick = onSeekBack) { Text("-10s") }
        IconButton(onClick = onBookmark) { Icon(Icons.Default.Bookmark, "Bookmark") }
        IconButton(onClick = { onSpeedChange(1.5f) }) { Text("1.5x") }
        IconButton(onClick = onSeekForward) { Text("+30s") }
    }
}

@Composable
fun TranscriptView(
    isPlaying: Boolean,
    transcriptLines: List<String>,
    highlightedLineIndex: Int,
    onGenerateTranscriptClick: () -> Unit,
    isGeneratingTranscript: Boolean
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (isGeneratingTranscript) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (transcriptLines.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Button(onClick = onGenerateTranscriptClick) {
                    Text("Generate Transcript")
                }
            }
        } else {
            LazyColumn {
                itemsIndexed(transcriptLines) { index, line ->
                    val backgroundColor by animateColorAsState(
                        targetValue = if (index == highlightedLineIndex) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent,
                        animationSpec = tween(durationMillis = 300)
                    )
                    val textColor by animateColorAsState(
                        targetValue = if (index == highlightedLineIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        animationSpec = tween(durationMillis = 300)
                    )

                    Text(
                        text = line,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .background(backgroundColor)
                            .animateContentSize(),
                        color = textColor
                    )
                }
            }
        }
    }
}

@Composable
fun AudioVisualizer(isPlaying: Boolean, audioSessionId: Int) {
    val waveform = remember { mutableStateOf(ByteArray(0)) }
    val scope = rememberCoroutineScope()

    DisposableEffect(audioSessionId) {
        var visualizer: Visualizer? = null
        if (audioSessionId != 0) {
            visualizer = Visualizer(audioSessionId).apply {
                captureSize = Visualizer.getCaptureSizeRange()[1]
                setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(
                        visualizer: Visualizer?,
                        bytes: ByteArray?,
                        samplingRate: Int
                    ) {
                        bytes?.let {
                            scope.launch {
                                waveform.value = it
                            }
                        }
                    }

                    override fun onFftDataCapture(
                        visualizer: Visualizer?,
                        bytes: ByteArray?,
                        samplingRate: Int
                    ) {
                        // Not used for waveform visualization
                    }
                }, Visualizer.getMaxCaptureRate() / 2, true, false)
                enabled = isPlaying
            }
        }

        onDispose {
            visualizer?.enabled = false
            visualizer?.release()
        }
    }

    DisposableEffect(isPlaying) {
        waveform.value = ByteArray(0) // Clear waveform when play state changes
        onDispose { }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        if (waveform.value.isNotEmpty()) {
            val path = androidx.compose.ui.graphics.Path() // Use Compose's Path
            val width = size.width
            val height = size.height
            val centerY = height / 2f

            waveform.value.forEachIndexed { index, byte ->
                val x = index * width / waveform.value.size
                val y = centerY + byte.toFloat() * (height / 2f) / 128f // Scale byte to height
                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }
            drawPath(
                path = path,
                color = androidx.compose.ui.graphics.Color.White,
                style = Stroke(width = 2f)
            )
        }
    }
}