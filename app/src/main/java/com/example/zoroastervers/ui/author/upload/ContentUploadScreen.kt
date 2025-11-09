package com.example.zoroastervers.ui.author.upload

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentUploadScreen(
    onClose: () -> Unit,
    onPublished: (contentId: String) -> Unit,
    viewModel: ContentUploadViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val pickEpub = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.onPrimaryFilePicked(it, allowed = listOf("application/epub+zip", "application/pdf")) }
    }
    val pickAudio = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.onPrimaryFilePicked(it, allowed = listOf("audio/mpeg", "audio/mp4", "audio/aac", "audio/x-m4a")) }
    }
    val pickCover = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.onCoverPicked(it) }
    }
    val pickTranscript = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.onTranscriptPicked(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Upload Content") },
                navigationIcon = {
                    IconButton(onClick = onClose) { Icon(Icons.Default.Delete, contentDescription = "Close") }
                },
                actions = {
                    if (uiState.canSaveDraft) {
                        IconButton(onClick = { viewModel.saveDraft() }) {
                            Icon(Icons.Default.Save, contentDescription = "Save draft")
                        }
                    }
                    if (uiState.canPublish) {
                        IconButton(onClick = { viewModel.publish { id -> onPublished(id) } }) {
                            Icon(Icons.Default.Check, contentDescription = "Publish")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Type selector
            SegmentedButtons(
                type = uiState.type,
                onTypeChange = viewModel::onTypeChange
            )

            // Primary file
            FilePickerRow(
                label = when (uiState.type) {
                    UploadType.EBOOK -> "Select EPUB/PDF"
                    UploadType.AUDIOBOOK -> "Select audio file"
                    UploadType.PODCAST -> "Select episode audio"
                },
                picked = uiState.primaryFileName,
                onPick = {
                    when (uiState.type) {
                        UploadType.EBOOK -> pickEpub.launch("*/*")
                        UploadType.AUDIOBOOK, UploadType.PODCAST -> pickAudio.launch("audio/*")
                    }
                }
            )

            if (uiState.type == UploadType.AUDIOBOOK || uiState.type == UploadType.PODCAST) {
                // Optional transcript
                FilePickerRow(
                    label = "Select transcript file (optional)",
                    picked = uiState.transcriptFileName,
                    onPick = { pickTranscript.launch("text/*") },
                    leading = { Icon(Icons.Default.Description, contentDescription = null) }
                )
            }

            if (uiState.type != UploadType.EBOOK) {
                // Optional cover
                FilePickerRow(
                    label = "Select cover image (optional)",
                    picked = uiState.coverFileName,
                    onPick = { pickCover.launch("image/*") },
                    leading = { Icon(Icons.Default.Image, contentDescription = null) }
                )
            }

            // Metadata
            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::onTitleChange,
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words
                )
            )
            OutlinedTextField(
                value = uiState.description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text("Description") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            TagEditor(
                tags = uiState.tags,
                onAdd = viewModel::addTag,
                onRemove = viewModel::removeTag
            )

            SeriesSection(
                type = uiState.type,
                series = uiState.series,
                episode = uiState.episode,
                onSeriesChange = viewModel::onSeriesChange,
                onEpisodeChange = viewModel::onEpisodeChange
            )

            LanguageAndMaturity(
                language = uiState.language,
                onLanguageChange = viewModel::onLanguageChange,
                mature = uiState.mature,
                onMatureChange = viewModel::onMatureChange
            )

            // Upload progress
            if (uiState.uploading) {
                LinearProgressIndicator(progress = { uiState.progress })
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("${(uiState.progress * 100).toInt()}% ")
                    TextButton(onClick = viewModel::cancelUpload) { Text("Cancel") }
                }
            }

            // Actions
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { viewModel.publish { id -> onPublished(id) } },
                    enabled = uiState.canPublish,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CloudUpload, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Publish")
                }
                OutlinedButton(
                    onClick = viewModel::saveDraft,
                    enabled = uiState.canSaveDraft,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Visibility, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Save draft")
                }
            }

            uiState.error?.let {
                AssistChip(onClick = {}, label = { Text(it) })
            }
        }
    }
}

@Composable
private fun FilePickerRow(
    label: String,
    picked: String?,
    onPick: () -> Unit,
    leading: @Composable (() -> Unit)? = null
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leading?.invoke()
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                if (picked != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(picked, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = onPick) { Text("Choose") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SegmentedButtons(
    type: UploadType,
    onTypeChange: (UploadType) -> Unit
) {
    SingleChoiceSegmentedButtonRow {
        SegmentedButton(
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
            selected = type == UploadType.EBOOK,
            onClick = { onTypeChange(UploadType.EBOOK) },
            label = { Text("eBook") }
        )
        SegmentedButton(
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
            selected = type == UploadType.AUDIOBOOK,
            onClick = { onTypeChange(UploadType.AUDIOBOOK) },
            label = { Text("Audiobook") }
        )
        SegmentedButton(
            shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
            selected = type == UploadType.PODCAST,
            onClick = { onTypeChange(UploadType.PODCAST) },
            label = { Text("Podcast") }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagEditor(
    tags: List<String>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Tags")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tags.forEach { tag ->
                InputChip(
                    selected = false,
                    onClick = { onRemove(tag) },
                    label = { Text(tag) }
                )
            }
        }
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            placeholder = { Text("Add a tag and press Add") },
            trailingIcon = {
                TextButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onAdd(input.trim())
                            input = ""
                        }
                    }
                ) { Text("Add") }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SeriesSection(
    type: UploadType,
    series: String?,
    episode: String?,
    onSeriesChange: (String) -> Unit,
    onEpisodeChange: (String) -> Unit
) {
    if (type != UploadType.EBOOK) {
        OutlinedTextField(
            value = series ?: "",
            onValueChange = onSeriesChange,
            label = { Text("Series") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = episode ?: "",
            onValueChange = onEpisodeChange,
            label = { Text("Episode") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun LanguageAndMaturity(
    language: String,
    onLanguageChange: (String) -> Unit,
    mature: Boolean,
    onMatureChange: (Boolean) -> Unit
) {
    OutlinedTextField(
        value = language,
        onValueChange = onLanguageChange,
        label = { Text("Language") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Checkbox(checked = mature, onCheckedChange = onMatureChange)
        Text("Contains mature content")
    }
}
