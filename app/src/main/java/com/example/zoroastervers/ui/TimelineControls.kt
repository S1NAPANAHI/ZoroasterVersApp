package com.example.zoroastervers.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.zoroastervers.domain.TimelineViewModel

@Composable
fun TimelineControls(viewModel: TimelineViewModel) {
    val context = LocalContext.current
    val launcherExport = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportGraph(uri, context)
    }

    val launcherImport = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importGraph(uri, context)
    }

    Row {
        Button(onClick = { launcherExport.launch("timeline.json") }) {
            Text("Export")
        }
        Spacer(Modifier.width(8.dp))
        Button(onClick = { launcherImport.launch(arrayOf("application/json")) }) {
            Text("Import")
        }
    }
}
