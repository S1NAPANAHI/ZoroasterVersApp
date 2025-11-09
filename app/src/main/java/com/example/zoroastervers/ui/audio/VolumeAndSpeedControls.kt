
package com.example.zoroastervers.ui.audio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import com.example.zoroastervers.ui.components.VerticalSlider

@Composable
fun VolumeAndSpeedControls(
    volume: Int,
    playbackSpeed: Float,
    onVolumeChange: (Int) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onBookmark: () -> Unit,
    onLock: () -> Unit,
    onChapters: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showVolumeSlider by remember { mutableStateOf(false) }
    var showSpeedSlider by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val marginPx = with(LocalDensity.current) { 16.dp.roundToPx() }
        val sliderPopupPositionProvider = remember(marginPx) {
            object : PopupPositionProvider {
                override fun calculatePosition(
                    anchorBounds: IntRect,
                    windowSize: IntSize,
                    layoutDirection: LayoutDirection,
                    popupContentSize: IntSize
                ): IntOffset {
                    return IntOffset(
                        x = anchorBounds.left - (popupContentSize.width - anchorBounds.width) / 2,
                        y = anchorBounds.top - popupContentSize.height - marginPx
                    )
                }
            }
        }

        Box {
            IconButton(onClick = { showVolumeSlider = true }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Volume",
                    tint = Color.White
                )
            }
            if (showVolumeSlider) {
                Popup(
                    onDismissRequest = { showVolumeSlider = false },
                    popupPositionProvider = sliderPopupPositionProvider
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                        tonalElevation = 0.dp
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                        ) {
                            Text(text = volume.toString(), color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(Modifier.height(8.dp))
                            VerticalSlider(
                                value = volume.toFloat(),
                                onValueChange = { onVolumeChange(it.toInt()) },
                                valueRange = 0f..100f,
                                steps = 10,
                                modifier = Modifier.height(120.dp)
                            )
                        }
                    }
                }
            }
        }

        ControlIconButton(
            icon = Icons.Default.Person,
            contentDescription = "Characters",
            onClick = onChapters
        )

        ControlIconButton(
            icon = Icons.Default.Bookmark,
            contentDescription = "Bookmark",
            onClick = onBookmark
        )

        ControlIconButton(
            icon = Icons.AutoMirrored.Filled.List,
            contentDescription = "Chapters",
            onClick = onChapters
        )

        ControlIconButton(
            icon = Icons.Default.Lock,
            contentDescription = "Lock",
            onClick = onLock
        )

        Box {
            IconButton(onClick = { showSpeedSlider = true }) {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = "Playback Speed",
                    tint = Color.White
                )
            }
            if (showSpeedSlider) {
                Popup(
                    onDismissRequest = { showSpeedSlider = false },
                    popupPositionProvider = sliderPopupPositionProvider
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                        tonalElevation = 0.dp
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                        ) {
                            Text(text = "${playbackSpeed}x", color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(Modifier.height(8.dp))
                            VerticalSlider(
                                value = playbackSpeed,
                                onValueChange = onSpeedChange,
                                valueRange = 0.5f..3.0f,
                                steps = 9,
                                modifier = Modifier.height(120.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
