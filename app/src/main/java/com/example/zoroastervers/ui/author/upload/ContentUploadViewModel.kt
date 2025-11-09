package com.example.zoroastervers.ui.author.upload

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zoroastervers.ui.author.upload.UploadUiState
import com.example.zoroastervers.ui.author.upload.UploadType

import com.example.zoroastervers.data.model.NewContent
import com.example.zoroastervers.data.repository.ContentRepository
import com.example.zoroastervers.data.repository.StorageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ContentUploadViewModel @Inject constructor(
    private val contentResolver: ContentResolver,
    private val storageRepository: StorageRepository,
    private val contentRepository: ContentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadUiState())
    val uiState: StateFlow<UploadUiState> = _uiState

    private var uploadJob: Job? = null

    fun onTypeChange(type: UploadType) = _uiState.update { it.copy(type = type, error = null) }

    fun onPrimaryFilePicked(uri: Uri, allowed: List<String>) {
        val type = contentResolver.getType(uri)
        if (type != null && allowed.any { type.contains(it) }) {
            val name = queryDisplayName(uri) ?: "file"
            _uiState.update { it.copy(primaryFile = uri, primaryFileName = name, error = null) }
        } else {
            _uiState.update { it.copy(error = "Unsupported file type") }
        }
    }

    fun onCoverPicked(uri: Uri) {
        val name = queryDisplayName(uri) ?: "cover"
        _uiState.update { it.copy(coverFile = uri, coverFileName = name, error = null) }
    }

    fun onTranscriptPicked(uri: Uri) {
        val name = queryDisplayName(uri) ?: "transcript"
        _uiState.update { it.copy(transcriptFile = uri, transcriptFileName = name, error = null) }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value) }
    fun addTag(tag: String) = _uiState.update { it.copy(tags = it.tags + tag) }
    fun removeTag(tag: String) = _uiState.update { it.copy(tags = it.tags - tag) }
    fun onSeriesChange(value: String) = _uiState.update { it.copy(series = value) }
    fun onEpisodeChange(value: String) = _uiState.update { it.copy(episode = value) }
    fun onLanguageChange(value: String) = _uiState.update { it.copy(language = value) }
    fun onMatureChange(value: Boolean) = _uiState.update { it.copy(mature = value) }

    fun saveDraft() {
        // TODO: persist locally (Room) or remote (Supabase)
        _uiState.update { it.copy(error = null) }
    }

    fun publish(onSuccess: (String) -> Unit) {
        val state = _uiState.value
        if (!state.canPublish || state.primaryFile == null) {
            _uiState.update { it.copy(error = "Missing title or file") }
            return
        }

        uploadJob?.cancel()
        uploadJob = viewModelScope.launch {
            _uiState.update { it.copy(uploading = true, progress = 0f, error = null) }

            try {
                val uuid = UUID.randomUUID().toString()

                // Upload primary file
                val primaryUrl = storageRepository.uploadFile(
                    path = "content/$uuid/primary",
                    uri = state.primaryFile
                ) { progress ->
                    _uiState.update { it.copy(progress = progress * 0.7f) }
                }

                // Upload cover if present
                val coverUrl = state.coverFile?.let { coverUri ->
                    storageRepository.uploadFile(
                        path = "content/$uuid/cover",
                        uri = coverUri
                    ) { progress ->
                        _uiState.update { it.copy(progress = 0.7f + progress * 0.15f) }
                    }
                }

                // Upload transcript if present
                val transcriptUrl = state.transcriptFile?.let { transcriptUri ->
                    storageRepository.uploadFile(
                        path = "content/$uuid/transcript",
                        uri = transcriptUri
                    ) { progress ->
                        _uiState.update { it.copy(progress = 0.85f + progress * 0.15f) }
                    }
                }

                // Create content record
                val newContent = NewContent(
                    type = state.type,
                    title = state.title,
                    description = state.description,
                    tags = state.tags,
                    language = state.language,
                    mature = state.mature,
                    series = state.series,
                    episode = state.episode,
                    primaryUrl = primaryUrl,
                    coverUrl = coverUrl,
                    transcriptUrl = transcriptUrl
                )

                val contentId = contentRepository.createContent(newContent)

                // Publish the content
                contentRepository.publishContent(contentId)

                _uiState.update { it.copy(progress = 1.0f) }
                onSuccess(contentId)
                _uiState.update { it.copy(uploading = false) }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        uploading = false,
                        error = e.message ?: "Upload failed"
                    )
                }
            }
        }
    }

    fun cancelUpload() {
        uploadJob?.cancel()
        _uiState.update { it.copy(uploading = false, progress = 0f) }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            val projection = arrayOf(OpenableColumns.DISPLAY_NAME)
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIndex >= 0) cursor.getString(nameIndex) else null
            }
        } catch (_: Exception) { null }
    }
}
