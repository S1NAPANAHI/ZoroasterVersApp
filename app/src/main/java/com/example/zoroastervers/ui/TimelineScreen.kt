package com.example.zoroastervers.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zoroastervers.domain.TimelineViewModel

@Composable
fun TimelineScreen(viewModel: TimelineViewModel = viewModel()) {
    val nodes = viewModel.nodes
    val snapTarget by viewModel.snapTarget.collectAsState()
    val startNode by viewModel.startNode.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        TimelineCanvas(
            nodes = nodes,
            snapTarget = snapTarget,
            startNode = startNode,
            onDragStart = { offset -> viewModel.onDragStart(offset) },
            onDrag = { offset -> viewModel.onDrag(offset) },
            onDragEnd = { strokePoints -> viewModel.onDragEnd(strokePoints) }
        )

        Column(Modifier.align(Alignment.BottomCenter)) {
            // Undo/Redo buttons
            Row() {
                Button(onClick = { viewModel.undo() }) { Text("Undo") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { viewModel.redo() }) { Text("Redo") }
            }
            Spacer(Modifier.width(8.dp))
            // Export/Import controls
            TimelineControls(viewModel = viewModel)
        }

        // History Drawer
        CollapsibleHistoryDrawer(
            undoStack = viewModel.undoRedoManager.getUndoHistory(),
            onJumpTo = { index -> viewModel.undoRedoManager.jumpTo(index, viewModel.nodes as MutableList) }
        )
    }
}