package com.example.zoroastervers.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import androidx.room.ForeignKey
import com.example.zoroastervers.data.Chapter

/**
 * Represents a reading session for analytics and tracking
 */
@Entity(
    tableName = "reading_sessions",
    indices = [
        Index(value = ["chapterId"]),
        Index(value = ["userId"]),
        Index(value = ["timestamp"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = Chapter::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ReadingSession(
    @PrimaryKey
    val id: String,
    val chapterId: String,
    val userId: String,
    val startTime: Long,
    val endTime: Long,
    val duration: Long, // in milliseconds
    val wordsRead: Int,
    val startPosition: Int,
    val endPosition: Int,
    val readingSpeedWpm: Float, // words per minute
    val timestamp: Long = System.currentTimeMillis(),
    val readingTimeMinutes: Int = 0,
    val versesRead: Int = 0,
    val wordsPerMinute: Float = 0f,
    val chapterProgress: Float = 0f,
    val streakDays: Int = 0
)

/**
 * Reading statistics aggregated data
 */
data class ReadingStats(
    val totalReadingTime: Long, // in milliseconds
    val totalWordsRead: Int,
    val averageReadingSpeedWpm: Float,
    val totalSessions: Int,
    val longestSession: Long, // in milliseconds
    val currentStreak: Int, // consecutive days
    val longestStreak: Int,
    val chaptersCompleted: Int,
    val lastReadingDate: Long
)

/**
 * Reading goal and progress tracking
 */
@Entity(
    tableName = "reading_goals",
    indices = [Index(value = ["userId"])]
)
data class ReadingGoal(
    @PrimaryKey
    val id: String,
    val userId: String,
    val goalType: GoalType,
    val targetValue: Int, // minutes for daily, chapters for weekly/monthly
    val currentProgress: Int,
    val startDate: Long,
    val endDate: Long,
    val isActive: Boolean = true,
    val isCompleted: Boolean = false
)

enum class GoalType {
    DAILY_MINUTES,
    WEEKLY_CHAPTERS,
    MONTHLY_CHAPTERS,
    YEARLY_BOOKS
}

/**
 * Weekly reading summary data
 */
data class WeeklyReadingSummary(
    val sessions: Int,
    val totalTime: Long,
    val totalWords: Int,
    val chaptersRead: Int,
    val averageSpeed: Float
)

/**
 * Audio playback state for reader controls
 */
data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val playbackSpeed: Float = 1.0f
)
