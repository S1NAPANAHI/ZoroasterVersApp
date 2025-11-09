package com.example.zoroastervers.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.zoroastervers.data.local.entity.Chapter
import com.example.zoroastervers.data.model.ReadingSession
import com.example.zoroastervers.data.model.AudioPlaybackState
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import com.example.zoroastervers.ui.reader.ReaderSettings
import com.example.zoroastervers.ui.reader.ScreenOrientation
import com.example.zoroastervers.data.local.entity.BookmarkType
import com.example.zoroastervers.data.model.HighlightColor
import com.example.zoroastervers.ui.reader.ReadingTheme // Added import
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

/**
 * Audio Controls Bar - Persistent audio playback controls
 */
@Composable
fun AudioControlsBar(
    audioState: AudioPlaybackState,
    onPlayPause: () -> Unit,
    onStop: () -> Unit,
    onSeek: (Float) -> Unit,
    onSpeedChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Progress and time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatTime(audioState.currentPosition.toLong()),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = formatTime(audioState.duration),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            // Progress slider
            Slider(
                value = if (audioState.duration > 0) {
                    audioState.currentPosition.toFloat() / audioState.duration.toFloat()
                } else 0f,
                onValueChange = { progress ->
                    onSeek(progress * audioState.duration)
                },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Control buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speed control
                TextButton(
                    onClick = {
                        val newSpeed = when (audioState.playbackSpeed) {
                            0.5f -> 0.75f
                            0.75f -> 1.0f
                            1.0f -> 1.25f
                            1.25f -> 1.5f
                            1.5f -> 2.0f
                            else -> 0.5f
                        }
                        onSpeedChange(newSpeed)
                    }
                ) {
                    Text("${audioState.playbackSpeed}x")
                }
                
                // Previous (rewind 15s)
                IconButton(
                    onClick = {
                        onSeek((audioState.currentPosition - 15000).coerceAtLeast(0).toFloat())
                    }
                ) {
                    Icon(Icons.Default.Replay10, "Rewind")
                }
                
                // Play/Pause
                FilledIconButton(
                    onClick = onPlayPause,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        "Play/Pause",
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                // Next (forward 15s)
                IconButton(
                    onClick = {
                        onSeek((audioState.currentPosition + 15000L).coerceAtMost(audioState.duration).toFloat())
                    }
                ) {
                    Icon(Icons.Default.Forward10, "Forward")
                }
                
                // Stop
                IconButton(onClick = onStop) {
                    Icon(Icons.Default.Stop, "Stop")
                }
            }
        }
    }
}

/**
 * Reading Analytics Panel - Shows reading statistics and progress
 */
@Composable
fun ReadingAnalyticsPanel(
    readingSession: ReadingSession?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Reading Analytics",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, "Close")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            readingSession?.let { session ->
                // Current session stats
                AnalyticsCard(
                    title = "Current Session",
                    icon = Icons.Default.AccessTime
                ) {
                    StatItem("Duration", "${session.readingTimeMinutes} min")
                    StatItem("Verses Read", session.versesRead.toString())
                    StatItem("Reading Speed", "${session.wordsPerMinute} WPM")
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Progress visualization
                AnalyticsCard(
                    title = "Progress",
                    icon = Icons.Default.TrendingUp
                ) {
                    // Chapter progress
                    LinearProgressIndicator(
                        progress = session.chapterProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "${(session.chapterProgress * 100).toInt()}% Complete",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Reading streak
                AnalyticsCard(
                    title = "Reading Streak",
                    icon = Icons.Default.Star
                ) {
                    Text(
                        text = "${session.streakDays}",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Days",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Reader Settings Panel - Reading preferences and customization
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSettingsPanel(
    settings: ReaderSettings,
    onUpdateSettings: (ReaderSettings) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Reading Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, "Close")
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Font Size
            SettingSection(
                title = "Font Size",
                icon = Icons.Default.FormatSize
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("12", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = settings.fontSize.value,
                        onValueChange = { newValue -> onUpdateSettings(settings.copy(fontSize = newValue.sp)) },
                        valueRange = 12f..24f,
                        modifier = Modifier.weight(1f)
                    )
                    Text("24", style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    text = "Current: ${settings.fontSize.value.toInt()}sp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Line Height
            SettingSection(
                title = "Line Spacing",
                icon = Icons.Default.FormatLineSpacing
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("1.0", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = settings.lineHeight.value / settings.fontSize.value,
                        onValueChange = { newValue -> onUpdateSettings(settings.copy(lineHeight = (newValue * settings.fontSize.value).sp)) },
                        valueRange = 1.0f..2.5f,
                        steps = 14,
                        modifier = Modifier.weight(1f)
                    )
                    Text("2.5", style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    text = "Current: ${String.format("%.1f", settings.lineHeight.value / settings.fontSize.value)}x",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Reading Theme
            SettingSection(
                title = "Reading Theme",
                icon = Icons.Default.Palette
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ReadingTheme.values()) { theme ->
                        ThemeOption(
                            theme = theme,
                            isSelected = settings.theme == theme,
                            onClick = { onUpdateSettings(settings.copy(theme = theme)) }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Horizontal Padding
            SettingSection(
                title = "Horizontal Padding",
                icon = Icons.Default.HorizontalDistribute
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("0dp", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = settings.contentPadding.calculateLeftPadding(LayoutDirection.Ltr).value,
                        onValueChange = { newValue -> onUpdateSettings(settings.copy(contentPadding = PaddingValues(newValue.dp))) },
                        valueRange = 0f..32f,
                        steps = 31,
                        modifier = Modifier.weight(1f)
                    )
                    Text("32dp", style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    text = "Current: ${settings.contentPadding.calculateLeftPadding(LayoutDirection.Ltr).value.toInt()}dp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Vertical Padding
            SettingSection(
                title = "Vertical Padding",
                icon = Icons.Default.VerticalDistribute
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("0dp", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = settings.contentPadding.calculateTopPadding().value,
                        onValueChange = { newValue -> onUpdateSettings(settings.copy(contentPadding = PaddingValues(newValue.dp))) },
                        valueRange = 0f..32f,
                        steps = 31,
                        modifier = Modifier.weight(1f)
                    )
                    Text("32dp", style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    text = "Current: ${settings.contentPadding.calculateTopPadding().value.toInt()}dp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Text Alignment
            SettingSection(
                title = "Text Alignment",
                icon = Icons.Default.FormatAlignLeft
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextAlign.values().forEach { alignment ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            RadioButton(
                                selected = settings.textAlignment == alignment,
                                onClick = { onUpdateSettings(settings.copy(textAlignment = alignment)) }
                            )
                            Text(alignment.toString().replace("Align", ""), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Screen Orientation
            SettingSection(
                title = "Screen Orientation",
                icon = Icons.Default.ScreenRotation
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ScreenOrientation.values().forEach { orientation: ScreenOrientation ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            RadioButton(
                                selected = settings.screenOrientation == orientation,
                                onClick = { onUpdateSettings(settings.copy(screenOrientation = orientation)) }
                            )
                            Text(orientation.toString(), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Chapter Navigation Card - Navigate between chapters
 */
@Composable
fun ChapterNavigationCard(
    currentChapter: Chapter,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Chapter Navigation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Previous Chapter
                OutlinedButton(
                    onClick = onPreviousChapter,
                    enabled = currentChapter.previousChapterId != null
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Previous")
                }
                
                // Next Chapter
                Button(
                    onClick = onNextChapter,
                    enabled = currentChapter.nextChapterId != null
                ) {
                    Text("Next")
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

/**
 * Add Bookmark Dialog
 */
@Composable
fun AddBookmarkDialog(
    initialText: String,
    onDismiss: () -> Unit,
    onConfirm: (BookmarkType, String, List<String>) -> Unit
) {
    var selectedType by remember { mutableStateOf(BookmarkType.STANDARD) }
    var note by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Bookmark") },
        text = {
            Column {
                // Bookmark type selection
                Text(
                    text = "Bookmark Type",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    items(BookmarkType.values()) { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.toString()) }
                        )
                    }
                }
                
                // Note input
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Tags input
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (comma-separated)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        selectedType,
                        note,
                        tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    )
                }
            ) {
                Text("Add Bookmark")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Add Highlight Dialog
 */
@Composable
fun AddHighlightDialog(
    selectedText: String,
    onDismiss: () -> Unit,
    onConfirm: (HighlightColor, String, String) -> Unit
) {
    var selectedColor by remember { mutableStateOf(HighlightColor.YELLOW) }
    var note by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Highlight") },
        text = {
            Column {
                // Selected text preview
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = selectedText,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                
                // Color selection
                Text(
                    text = "Highlight Color",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    items(HighlightColor.values()) { color ->
                        ColorOption(
                            color = color.color,
                            isSelected = selectedColor == color,
                            onClick = { selectedColor = color }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        selectedColor,
                        note,
                        category
                    )
                }
            ) {
                Text("Add Highlight")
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
fun ColorOption(color: Color, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(
                onClick = onClick,
                indication = null,
                interactionSource = remember { MutableInteractionSource() })
            .border(
                width = 2.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = CircleShape
            )
    )
}

fun formatTime(timeMs: Long): String {
    val totalSeconds = timeMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}

@Composable
fun AnalyticsCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SettingSection(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        content()
    }
}

@Composable
fun ThemeOption(
    theme: ReadingTheme,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(
            onClick = onClick,
            indication = null,
            interactionSource = remember { MutableInteractionSource() })
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(theme.backgroundColor)
                .border(
                    width = 2.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("Aa", color = theme.textColor, fontSize = 24.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = theme.name.lowercase().replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.bodySmall,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
