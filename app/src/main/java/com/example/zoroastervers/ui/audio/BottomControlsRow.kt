package com.example.zoroastervers.ui.audio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun BottomControlsRow(
    onSleepTimer: () -> Unit,
    onChapters: () -> Unit,
    onBookmark: () -> Unit,
    onLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ControlIconButton(
            icon = Icons.Default.Person,
            contentDescription = "Characters",
            onClick = onChapters // Assuming characters and chapters are linked for now
        )

        ControlIconButton(
            icon = Icons.Default.Bookmark,
            contentDescription = "Bookmark",
            onClick = onBookmark
        )

        ControlIconButton(
            icon = Icons.Default.List,
            contentDescription = "Chapters",
            onClick = onChapters
        )

        ControlIconButton(
            icon = Icons.Default.Lock,
            contentDescription = "Lock",
            onClick = onLock
        )
    }
}

@Composable
fun ControlIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(24.dp)
        )
    }
}
