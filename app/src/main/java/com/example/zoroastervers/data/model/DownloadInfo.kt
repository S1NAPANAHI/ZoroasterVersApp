package com.example.zoroastervers.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "download_info")
data class DownloadInfo(
    @PrimaryKey val episodeId: String,
    val localFilePath: String,
    val downloadStatus: DownloadStatus,
    val progress: Int = 0, // Percentage 0-100
    val totalBytes: Long = 0L,
    val downloadedBytes: Long = 0L,
    val timestamp: Long = System.currentTimeMillis()
)

enum class DownloadStatus {
    PENDING,
    DOWNLOADING,
    COMPLETED,
    FAILED,
    CANCELLED
}
