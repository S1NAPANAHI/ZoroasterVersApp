package com.example.zoroastervers.ui.screens

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.data.local.entity.BookmarkType
import com.example.zoroastervers.data.local.entity.Chapter
import com.example.zoroastervers.data.local.entity.ReadingProgress
import com.example.zoroastervers.data.model.HighlightColor
import com.example.zoroastervers.data.model.ReadingHighlight
import com.example.zoroastervers.data.preferences.UserPreferences
import com.example.zoroastervers.ui.components.AddBookmarkDialog
import com.example.zoroastervers.ui.components.AddHighlightDialog
import com.example.zoroastervers.ui.reader.ReaderSettings
import com.example.zoroastervers.ui.reader.ReaderSettingsViewModel
import com.example.zoroastervers.ui.reader.ReaderViewModel
import com.example.zoroastervers.ui.reader.TTSState
import com.example.zoroastervers.ui.reader.ReaderUiState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@Composable
fun CustomTextSelectionToolbar(
    onHighlightClick: () -> Unit,
    onAddNoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onHighlightClick) {
                Icon(Icons.Default.Colorize, contentDescription = "Highlight")
            }
            IconButton(onClick = onAddNoteClick) {
                Icon(Icons.Default.NoteAdd, contentDescription = "Add Note")
            }
            // Add other actions like Copy, Share if needed
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterSelectionBottomSheet(
    chapters: List<Chapter>,
    currentChapterId: String,
    onChapterSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Chapters",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp)
            )
            LazyColumn {
                itemsIndexed(chapters) { index, chapter ->
                    val isSelected = chapter.id == currentChapterId
                    ListItem(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = { onChapterSelected(chapter.id) }),
                        colors = ListItemDefaults.colors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        ),
                        headlineContent = { Text(chapter.title) },
                        leadingContent = {
                            if (isSelected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                    if (index < chapters.lastIndex) {
                        Divider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    chapterId: String,
    viewModel: ReaderViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val readerSettings by viewModel.readingPreferences.collectAsStateWithLifecycle()
    val highlights by viewModel.chapterHighlights.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()

    var showBars by remember { mutableStateOf(true) }
    var showChapterSelectionSheet by remember { mutableStateOf(false) }

    LaunchedEffect(chapterId) {
        viewModel.loadChapter(chapterId)
    }

    Scaffold(
        topBar = {
            AnimatedVisibility(
                visible = showBars,
                enter = slideInVertically(initialOffsetY = { -it }),
                exit = slideOutVertically(targetOffsetY = { -it })
            ) {
                ReaderTopBar(
                    title = uiState.currentChapter?.title ?: "",
                    onBackClick = onNavigateBack,
                    onSettingsClick = onNavigateToSettings,
                    onBookmarkClick = { /* TODO: Implement bookmarking */ },
                    onPreviousChapterClick = { /*viewModel.loadPreviousChapter()*/ },
                    onNextChapterClick = { /*viewModel.loadNextChapter()*/ },
                    onTitleClick = { showChapterSelectionSheet = true }
                )
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = showBars,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                ReaderBottomBar(
                    progress = uiState.currentPosition,
                    ttsState = ttsState,
                    onPlayPauseTTS = {
                        if (ttsState.isPlaying) viewModel.pauseTTS() else viewModel.startTTS()
                    },
                    onStopTTS = viewModel::stopTTS,
                    onSkipToNextSentence = viewModel::skipToNext,
                    onSkipToPreviousSentence = viewModel::skipToPrevious,
                    ttsSpeed = readerSettings.ttsSpeed,
                    onTtsSpeedChanged = viewModel::setTTSSpeed
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { showBars = !showBars })
                }
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage ?: "Unknown error",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                ReaderContent(
                    chapter = uiState.currentChapter,
                    settings = readerSettings,
                    highlights = highlights,
                    onAddHighlight = { verse, start, end, color, note, category -> viewModel.addHighlight(verse, start, end, color, note, category) },
                    backgroundTexture = readerSettings.backgroundTexture,
                    paragraphSpacing = readerSettings.paragraphSpacing,
                    textMarginHorizontal = readerSettings.textMarginHorizontal,
                    enableVerticalScroll = readerSettings.enableVerticalScroll
                )
            }
        }

        if (showChapterSelectionSheet) {
            ChapterSelectionBottomSheet(
                chapters = emptyList(), // Dummy data
                currentChapterId = chapterId,
                onChapterSelected = { newChapterId ->
                    viewModel.loadChapter(newChapterId)
                    showChapterSelectionSheet = false
                },
                onDismiss = { showChapterSelectionSheet = false }
            )
        }
    }
}


@Composable
fun ReaderContent(
    chapter: Chapter?,
    settings: ReaderSettings,
    highlights: List<ReadingHighlight>,
    onAddHighlight: (Int, Int, Int, HighlightColor, String, String) -> Unit,
    backgroundTexture: String,
    paragraphSpacing: androidx.compose.ui.unit.Dp,
    textMarginHorizontal: androidx.compose.ui.unit.Dp,
    enableVerticalScroll: Boolean,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var showHighlightDialog by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    val backgroundModifier = when (backgroundTexture) {
        "Paper" -> Modifier.background(Color(0xFFF5F5DC)) // Light beige
        "Linen" -> Modifier.background(Color(0xFFFAF0E6)) // Linen color
        else -> Modifier.background(MaterialTheme.colorScheme.surface)
    }

    SelectionContainer {
        val annotatedString = remember(chapter?.content, highlights, paragraphSpacing) {
            buildAnnotatedString {
                append(chapter?.content ?: "")
                highlights.forEach { highlight ->
                    addStyle(
                        SpanStyle(background = Color(highlight.color).copy(alpha = 0.3f)),
                        start = highlight.startPosition,
                        end = highlight.endPosition
                    )
                }
                addStyle(ParagraphStyle(lineHeight = settings.lineHeight), 0, length)
            }
        }

        Text(
            text = annotatedString,
            modifier = modifier
                .fillMaxSize()
                .then(backgroundModifier)
                .padding(horizontal = textMarginHorizontal)
                .padding(settings.contentPadding)
                .then(if (enableVerticalScroll) Modifier.verticalScroll(scrollState) else Modifier),
            style = TextStyle(
                fontSize = settings.fontSize,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = settings.fontFamily,
                textAlign = settings.textAlignment
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderTopBar(
    title: String,
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onPreviousChapterClick: () -> Unit,
    onNextChapterClick: () -> Unit,
    onTitleClick: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { onTitleClick() }
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }
        },
        actions = {
            IconButton(onClick = onPreviousChapterClick) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Previous Chapter"
                )
            }
            IconButton(onClick = onNextChapterClick) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Next Chapter"
                )
            }
            IconButton(onClick = onBookmarkClick) {
                Icon(
                    imageVector = Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark"
                )
            }
            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
        )
    )
}

@Composable
fun ReaderBottomBar(
    progress: Int,
    ttsState: TTSState,
    onPlayPauseTTS: () -> Unit,
    onStopTTS: () -> Unit,
    onSkipToNextSentence: () -> Unit,
    onSkipToPreviousSentence: () -> Unit,
    ttsSpeed: Float,
    onTtsSpeedChanged: (Float) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            LinearProgressIndicator(
                progress = progress / 100f,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onSkipToPreviousSentence, enabled = ttsState.canGoPrevious) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Skip Previous")
                }
                IconButton(onClick = onPlayPauseTTS) {
                    Icon(
                        imageVector = if (ttsState.isPlaying) Icons.Default.PauseCircleFilled else Icons.Default.PlayCircleFilled,
                        contentDescription = if (ttsState.isPlaying) "Pause TTS" else "Play TTS",
                        modifier = Modifier.size(48.dp)
                    )
                }
                IconButton(onClick = onSkipToNextSentence, enabled = ttsState.canGoNext) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Skip Next")
                }
                IconButton(onClick = onStopTTS, enabled = ttsState.isPlaying) {
                    Icon(Icons.Default.StopCircle, contentDescription = "Stop TTS")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("TTS Speed", style = MaterialTheme.typography.labelSmall)
                Slider(
                    value = ttsSpeed,
                    onValueChange = onTtsSpeedChanged,
                    valueRange = 0.5f..2.0f,
                    steps = 14,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )
                Text("${String.format("%.1f", ttsSpeed)}x", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
