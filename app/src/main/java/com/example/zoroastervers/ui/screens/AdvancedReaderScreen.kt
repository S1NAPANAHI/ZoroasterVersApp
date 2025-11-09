package com.example.zoroastervers.ui.screens

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.zoroastervers.data.local.entity.BookmarkType
import com.example.zoroastervers.data.model.ReadingBookmark
import com.example.zoroastervers.data.model.ReadingHighlight
import com.example.zoroastervers.data.model.ReadingSession
import com.example.zoroastervers.ui.components.AddBookmarkDialog
import com.example.zoroastervers.ui.components.AddHighlightDialog
import com.example.zoroastervers.ui.components.AudioControlsBar
import com.example.zoroastervers.ui.components.ChapterNavigationCard
import com.example.zoroastervers.ui.components.ReaderSettingsPanel
import com.example.zoroastervers.ui.components.ReadingAnalyticsPanel
import com.example.zoroastervers.ui.reader.ReaderViewModel
import com.example.zoroastervers.ui.toReadingSession
import com.example.zoroastervers.data.model.AudioPlaybackState
import com.example.zoroastervers.ui.reader.TTSState
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerseCard(
    verse: String,
    highlights: List<ReadingHighlight>,
    bookmarks: List<ReadingBookmark>,
    isCurrentAudioPosition: Boolean,
    onBookmarkTapped: (ReadingBookmark) -> Unit,
    onHighlightTapped: (ReadingHighlight) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentAudioPosition) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Bookmark indicators
            if (bookmarks.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    bookmarks.forEach { bookmark ->
                        val iconVector = when (bookmark.type) {
                            BookmarkType.NOTE -> Icons.Default.Note
                            BookmarkType.PRAYER -> Icons.Default.Star
                            BookmarkType.STUDY -> Icons.Default.MenuBook
                            BookmarkType.REFERENCE -> Icons.Default.Link
                            else -> Icons.Default.Bookmark
                        }

                        val iconTint = when (bookmark.type) {
                            BookmarkType.NOTE -> MaterialTheme.colorScheme.tertiary
                            BookmarkType.PRAYER -> MaterialTheme.colorScheme.secondary
                            BookmarkType.STUDY -> MaterialTheme.colorScheme.primary
                            BookmarkType.REFERENCE -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        }

                        Icon(
                            imageVector = iconVector,
                            contentDescription = "Bookmark: ${bookmark.type}",
                            tint = iconTint,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable(
                                    onClick = { onBookmarkTapped(bookmark) },
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() })
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Verse text with highlights
            val annotatedText = buildAnnotatedString {
                var lastIndex = 0

                highlights.sortedBy { it.startPosition }.forEach { highlight ->
                    // Add text before highlight
                    if (highlight.startPosition > lastIndex) {
                        append(verse.substring(lastIndex, highlight.startPosition))
                    }

                    // Add highlighted text
                    withStyle(
                        style = SpanStyle(
                            background = Color(highlight.color).copy(alpha = 0.3f)
                        )
                    ) {
                        append(verse.substring(highlight.startPosition, highlight.endPosition))
                    }

                    lastIndex = highlight.endPosition
                }

                // Add remaining text
                if (lastIndex < verse.length) {
                    append(verse.substring(lastIndex))
                }
            }

            SelectionContainer {
                Text(
                    text = annotatedText,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 28.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Highlight notes (if any)
            highlights.filter { it.note.isNotEmpty() }.forEach { highlight ->
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            onClick = { onHighlightTapped(highlight) },
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() })
                ) {
                    Text(
                        text = highlight.note,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedReaderScreen(
    chapterId: String,
    onNavigateBack: () -> Unit,
    onNavigateToChapter: (String) -> Unit,
    viewModel: ReaderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val readingSession by viewModel.readingSession.collectAsStateWithLifecycle()
    val bookmarks by viewModel.chapterBookmarks.collectAsStateWithLifecycle()
    val highlights by viewModel.chapterHighlights.collectAsStateWithLifecycle()
    val audioState by viewModel.ttsState.collectAsStateWithLifecycle()
    
    var showBookmarkDialog by remember { mutableStateOf(false) }
    var showHighlightDialog by remember { mutableStateOf(false) }
    var showSettingsPanel by remember { mutableStateOf(false) }
    var showAnalyticsPanel by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var selectedText by remember { mutableStateOf("") }
    var selectedTextRange by remember { mutableStateOf(0 to 0) }
    
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    
    LaunchedEffect(chapterId) {
        viewModel.loadChapter(chapterId)
        // Wait for the chapter to be loaded before starting the reading session
        snapshotFlow { uiState.currentChapter }
            .filterNotNull()
            .first { chapter ->
                viewModel.startReading(chapter, "user123")
                true // Return true to satisfy the predicate requirement of 'first'
            }
        viewModel.loadBookmarksAndHighlights(chapterId)
    }
    
    // Auto-scroll for audio playback
    LaunchedEffect(audioState.currentPosition) {
        if (audioState.isPlaying && audioState.currentPosition > 0) {
            val targetIndex = audioState.currentPosition.toInt() / 100 // Approximate verse position
            coroutineScope.launch {
                listState.animateScrollToItem(targetIndex)
            }
        }
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Enhanced Top Bar with Analytics
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = uiState.currentChapter?.title ?: "Loading...",
                            style = MaterialTheme.typography.titleMedium
                        )
                        readingSession?.let { session ->
                            val readingTimeMinutes = ((System.currentTimeMillis() - session.startTime) / 60000).toInt()
                            val versesRead = session.currentPosition
                            Text(
                                text = "$readingTimeMinutes min • $versesRead verses",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.finishReading()
                        onNavigateBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    // Audio Controls
                    IconButton(
                        onClick = {
                            if (audioState.isPlaying) viewModel.pauseTTS()
                            else viewModel.startTTS()
                        }
                    ) {
                        Icon(
                            if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            "Audio"
                        )
                    }

                    // More Options
                    IconButton(onClick = { showMoreMenu = true }) {
                        Icon(Icons.Default.MoreVert, "More Options")
                    }

                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Share") },
                            onClick = {
                                /* viewModel.shareChapter(uiState.currentChapter) */
                                showMoreMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Analytics") },
                            onClick = {
                                showAnalyticsPanel = true
                                showMoreMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Settings") },
                            onClick = {
                                showSettingsPanel = true
                                showMoreMenu = false
                            }
                        )
                    }
                }
            )
            
            // Reading Progress Bar
            uiState.currentChapter?.let { chapter ->
                LinearProgressIndicator(
                    progress = viewModel.getReadingProgress(chapter.id),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                )
            }
            
            Box(modifier = Modifier.weight(1f)) {
                // Main Reading Content
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    uiState.currentChapter?.let { chapter ->
                        items(chapter.verses.size) { index ->
                            val verse = chapter.verses[index]
                            val verseHighlights = highlights.filter { it.verseNumber == index }
                            val verseBookmarks = bookmarks.filter { it.verseNumber == index }
                            
                            VerseCard(
                                verse = verse,
                                highlights = verseHighlights,
                                bookmarks = verseBookmarks,
                                isCurrentAudioPosition = audioState.isPlaying && 
                                    audioState.currentPosition.toInt() == index,
                                onBookmarkTapped = { _ ->
                                    /* viewModel.toggleBookmark(bookmark) */
                                },
                                onHighlightTapped = { _ ->
                                    /* viewModel.editHighlight(highlight) */
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        
                        // Chapter Navigation
                        item {
                            ChapterNavigationCard(
                                currentChapter = chapter,
                                onPreviousChapter = {
                                    chapter.previousChapterId?.let(onNavigateToChapter)
                                },
                                onNextChapter = {
                                    chapter.nextChapterId?.let(onNavigateToChapter)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                
                // Floating Action Buttons
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Quick Bookmark
                    FloatingActionButton(
                        onClick = { showBookmarkDialog = true },
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Default.Bookmark,
                            "Add Bookmark",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            
            // Audio Controls Bar (when playing)
            AnimatedVisibility(
                visible = audioState.isPlaying || audioState.isPaused,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                AudioControlsBar(
                    audioState = audioState.toAudioPlaybackState(),
                    onPlayPause = {
                        if (audioState.isPlaying) viewModel.pauseTTS()
                        else viewModel.resumeTTS()
                    },
                    onStop = { viewModel.stopTTS() },
                    onSeek = { _ -> /* viewModel.seekAudio(position.toInt()) */ },
                    onSpeedChange = { speed -> viewModel.setTTSSpeed(speed) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        
        // Side Panels
        AnimatedVisibility(
            visible = showAnalyticsPanel,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            val session = readingSession
            if (session != null) {
                ReadingAnalyticsPanel(
                    readingSession = session.toReadingSession(),
                    onClose = { showAnalyticsPanel = false },
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(320.dp)
                )
            }
        }
        
        val readerSettingsViewModel: com.example.zoroastervers.ui.reader.ReaderSettingsViewModel = hiltViewModel()
        val readerSettings by readerSettingsViewModel.settings.collectAsStateWithLifecycle()

        AnimatedVisibility(
            visible = showSettingsPanel,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            ReaderSettingsPanel(
                settings = readerSettings,
                onUpdateSettings = { updatedSettings ->
                    readerSettingsViewModel.onSettingsChanged(updatedSettings)
                },
                onClose = { showSettingsPanel = false },
                modifier = Modifier
                    .fillMaxHeight()
                    .width(300.dp)
            )
        }
    }
    
    // Dialogs
    if (showBookmarkDialog) {
        AddBookmarkDialog(
            initialText = selectedText,
            onDismiss = { showBookmarkDialog = false },
            onConfirm = { type, noteFromDialog, tagsFromDialog -> // Update signature here
                viewModel.addBookmark(
                    bookmarkType = type,
                    note = noteFromDialog,
                    tags = tagsFromDialog
                )
                showBookmarkDialog = false
            }
        )
    }
    
    if (showHighlightDialog) {
        AddHighlightDialog(
            selectedText = selectedText,
            onDismiss = { showHighlightDialog = false },
            onConfirm = { color, note, category ->
                viewModel.addHighlight(
                    verseIndex = selectedTextRange.first, // Assuming highlight is within a single verse
                    startPosition = selectedTextRange.first,
                    endPosition = selectedTextRange.second,
                    color = color,
                    note = note,
                    categoryId = category
                )
                showHighlightDialog = false
            }
        )
    }
}

fun TTSState.toAudioPlaybackState(): AudioPlaybackState {
    return AudioPlaybackState(
        isPlaying = isPlaying,
        currentPosition = currentPosition.toLong(),
        duration = totalLength.toLong(),
        playbackSpeed = 1.0f // Default playback speed, you might want to get this from your viewModel
    )
}
