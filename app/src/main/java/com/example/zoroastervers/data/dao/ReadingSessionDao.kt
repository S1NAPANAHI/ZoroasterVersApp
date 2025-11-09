package com.example.zoroastervers.data.dao

import androidx.room.*
import com.example.zoroastervers.data.model.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO for reading session analytics and tracking
 */
@Dao
interface ReadingSessionDao {
    
    // Reading Sessions
    @Query("SELECT * FROM reading_sessions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getUserReadingSessionsFlow(userId: String): Flow<List<ReadingSession>>
    
    @Query("SELECT * FROM reading_sessions WHERE userId = :userId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentReadingSessions(userId: String, limit: Int = 10): List<ReadingSession>
    
    @Query("SELECT * FROM reading_sessions WHERE chapterId = :chapterId AND userId = :userId ORDER BY timestamp DESC")
    fun getChapterReadingSessionsFlow(chapterId: String, userId: String): Flow<List<ReadingSession>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadingSession(session: ReadingSession): Long
    
    @Update
    suspend fun updateReadingSession(session: ReadingSession): Int
    
    @Delete
    suspend fun deleteReadingSession(session: ReadingSession): Int
    
    // Reading Statistics Queries
    @Query("""
        SELECT 
            COALESCE(SUM(duration), 0) as totalReadingTime,
            COALESCE(SUM(wordsRead), 0) as totalWordsRead,
            COALESCE(AVG(readingSpeedWpm), 0.0) as averageReadingSpeedWpm,
            COUNT(*) as totalSessions,
            COALESCE(MAX(duration), 0) as longestSession,
            0 as currentStreak,
            0 as longestStreak,
            0 as chaptersCompleted,
            COALESCE(MAX(timestamp), 0) as lastReadingDate
        FROM reading_sessions 
        WHERE userId = :userId
    """)
    suspend fun getReadingStats(userId: String): ReadingStats
    
    @Query("""
        SELECT COUNT(DISTINCT DATE(timestamp/1000, 'unixepoch')) 
        FROM reading_sessions 
        WHERE userId = :userId 
        AND timestamp >= :startDate
    """)
    suspend fun getReadingDaysCount(userId: String, startDate: Long): Int
    
    @Query("""
        SELECT COUNT(DISTINCT chapterId) 
        FROM reading_sessions 
        WHERE userId = :userId 
        AND endPosition >= (SELECT wordCount FROM chapters WHERE id = chapterId) * 0.8
    """)
    suspend fun getCompletedChaptersCount(userId: String): Int
    
    @Query("""
        SELECT * FROM reading_sessions 
        WHERE userId = :userId 
        AND timestamp >= :startDate 
        AND timestamp <= :endDate
        ORDER BY timestamp DESC
    """)
    suspend fun getSessionsInDateRange(userId: String, startDate: Long, endDate: Long): List<ReadingSession>
    
    // Reading Goals
    @Query("SELECT * FROM reading_goals WHERE userId = :userId AND isActive = 1")
    fun getActiveGoalsFlow(userId: String): Flow<List<ReadingGoal>>
    
    @Query("SELECT * FROM reading_goals WHERE userId = :userId ORDER BY startDate DESC")
    fun getAllGoalsFlow(userId: String): Flow<List<ReadingGoal>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: ReadingGoal): Long
    
    @Update
    suspend fun updateGoal(goal: ReadingGoal): Int
    
    @Delete
    suspend fun deleteGoal(goal: ReadingGoal): Int
    
    @Query("UPDATE reading_goals SET isActive = 0 WHERE id = :goalId")
    suspend fun deactivateGoal(goalId: String): Int
    
    @Query("""
        UPDATE reading_goals 
        SET currentProgress = :progress, 
            isCompleted = CASE WHEN :progress >= targetValue THEN 1 ELSE 0 END
        WHERE id = :goalId
    """)
    suspend fun updateGoalProgress(goalId: String, progress: Int): Int
    
    // Daily reading streak calculation
    @Query("""
        WITH RECURSIVE date_series(date_val) AS (
            SELECT DATE('now')
            UNION ALL
            SELECT DATE(date_val, '-1 day')
            FROM date_series
            WHERE date_val > DATE('now', '-365 days')
        ),
        reading_dates AS (
            SELECT DISTINCT DATE(timestamp/1000, 'unixepoch') as reading_date
            FROM reading_sessions
            WHERE userId = :userId
        )
        SELECT COUNT(*) as streak
        FROM date_series ds
        LEFT JOIN reading_dates rd ON ds.date_val = rd.reading_date
        WHERE ds.date_val <= DATE('now')
        AND rd.reading_date IS NOT NULL
        ORDER BY ds.date_val DESC
    """)
    suspend fun getCurrentReadingStreak(userId: String): Int
    
    // Weekly reading summary
    @Query("""
        SELECT 
            COUNT(*) as sessions,
            SUM(duration) as totalTime,
            SUM(wordsRead) as totalWords,
            COUNT(DISTINCT chapterId) as chaptersRead,
            AVG(readingSpeedWpm) as averageSpeed
        FROM reading_sessions 
        WHERE userId = :userId 
        AND timestamp >= :weekStart
    """)
    suspend fun getWeeklyReadingSummary(userId: String, weekStart: Long): WeeklyReadingSummary
}