package com.example.zoroastervers.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.zoroastervers.domain.actions.TimelineAction

@Composable
fun CollapsibleHistoryDrawer(
    undoStack: List<TimelineAction>,
    onJumpTo: (Int) -> Unit
) {
    var isOpen by remember { mutableStateOf(false) }
    var offsetX by remember { mutableStateOf(0f) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Scrim overlay
        if (isOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .clickable { isOpen = false } // tap scrim to close
            )
        }

        // Drawer
        AnimatedVisibility(
            visible = isOpen,
            enter = slideInHorizontally(initialOffsetX = { -it }),
            exit = slideOutHorizontally(targetOffsetX = { -it }),
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Column(
                modifier = Modifier
                    .width(220.dp)
                    .fillMaxHeight()
                    .background(Color(0xFFEFEFEF))
                    .padding(8.dp)
            ) {
                Text("History", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyColumn {
                    itemsIndexed(undoStack) { index, action ->
                        Text(
                            text = "${index + 1}. ${action.label}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onJumpTo(index) }
                                .padding(6.dp),
                            color = Color.Black
                        )
                    }
                }
            }
        }

        // Toggle button
        IconButton(
            onClick = { isOpen = !isOpen },
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(
                imageVector = if (isOpen) Icons.Default.ArrowBack else Icons.Default.Menu,
                contentDescription = "Toggle History"
            )
        }

        // Swipe gesture detection for the entire Box
        Box(modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        // Decide open/close based on drag distance
                        isOpen = offsetX > 50f
                        offsetX = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        offsetX += dragAmount
                    }
                )
            }
        ) { /* This Box is just for gesture detection, content is drawn by other Composables */ }
    }
}
