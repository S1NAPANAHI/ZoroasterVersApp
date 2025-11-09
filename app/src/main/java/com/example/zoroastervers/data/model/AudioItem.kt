package com.example.zoroastervers.data.model

import android.net.Uri

data class AudioItem(
    val id: String,
    val title: String,
    val artist: String,
    val uri: Uri,
    val duration: Long // in milliseconds
)