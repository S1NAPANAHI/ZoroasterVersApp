package com.example.zoroastervers.ui.author.upload

import android.net.Uri

enum class UploadType { EBOOK, AUDIOBOOK, PODCAST }

data class UploadUiState(
    val type: UploadType = UploadType.EBOOK,
    val primaryFile: Uri? = null,
    val primaryFileName: String? = null,
    val coverFile: Uri? = null,
    val coverFileName: String? = null,
    val transcriptFile: Uri? = null,
    val transcriptFileName: String? = null,

    val title: String = "",
    val description: String = "",
    val tags: List<String> = emptyList(),

    val series: String? = null,
    val episode: String? = null,

    val language: String = "en",
    val mature: Boolean = false,

    val uploading: Boolean = false,
    val progress: Float = 0f,

    val error: String? = null
) {
    val canSaveDraft: Boolean
        get() = title.isNotBlank() || description.isNotBlank() || primaryFile != null

    val canPublish: Boolean
        get() = title.isNotBlank() && primaryFile != null
}