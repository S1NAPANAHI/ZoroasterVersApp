package com.example.zoroastervers.service

import com.example.zoroastervers.data.dao.ReadingSessionDao
import com.example.zoroastervers.data.model.*
import com.example.zoroastervers.data.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager for reading analytics, session tracking, and reading insights
 */
@Singleton
class ReadingAnalyticsManager @Inject constructor(
    private val readingSessionDao: ReadingSessionDao,
    private val userPreferences: UserPreferences
) {
    
    /**
     * Record a new reading session
     */
    suspend fun recordSession(
        chapterId: String,
        userId: String,
        startTime: Long,
        endTime: Long,
        startPosition: Int,
        endPosition: Int,
        totalWords: Int
    ) {
        val duration = endTime - startTime
        val wordsRead = calculateWordsRead(startPosition, endPosition, totalWords)
        val readingSpeedWpm = calculateReadingSpeed(wordsRead, duration)
        
        val session = ReadingSession(
            id = UUID.randomUUID().toString(),
            chapterId = chapterId,
            userId = userId,
            startTime = startTime,
            endTime = endTime,
            duration = duration,
            wordsRead = wordsRead,
            startPosition = startPosition,
            endPosition = endPosition,
            readingSpeedWpm = readingSpeedWpm
        )
        
        readingSessionDao.insertReadingSession(session)
        updateReadingGoals(userId, duration, wordsRead, chapterId)
    }
    
    /**
     * Get reading statistics for a user
     */
    suspend fun getReadingStats(userId: String): ReadingStats {
        val baseStats = readingSessionDao.getReadingStats(userId)
        val currentStreak = readingSessionDao.getCurrentReadingStreak(userId)
        val chaptersCompleted = readingSessionDao.getCompletedChaptersCount(userId)
        
        // Calculate longest streak (simplified implementation)
        val longestStreak = calculateLongestStreak(userId)
        
        return baseStats.copy(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            chaptersCompleted = chaptersCompleted
        )
    }
    
    /**
     * Get reading sessions flow for a user
     */
    fun getReadingSessionsFlow(userId: String): Flow<List<ReadingSession>> {
        return readingSessionDao.getUserReadingSessionsFlow(userId)
    }
    
    /**
     * Get weekly reading summary
     */
    suspend fun getWeeklyReadingSummary(userId: String): WeeklyReadingSummary {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val weekStart = calendar.timeInMillis
        
        return readingSessionDao.getWeeklyReadingSummary(userId, weekStart)
    }
    
    /**
     * Get reading insights and recommendations
     */
    suspend fun getReadingInsights(userId: String): ReadingInsights {
        val stats = getReadingStats(userId)
        val weeklyStats = getWeeklyReadingSummary(userId)
        val recentSessions = readingSessionDao.getRecentReadingSessions(userId, 7)
        
        return ReadingInsights(
            averageSessionDuration = if (stats.totalSessions > 0) 
                stats.totalReadingTime / stats.totalSessions else 0L,
            readingConsistency = calculateReadingConsistency(recentSessions),
            peakReadingTime = findPeakReadingTime(recentSessions),
            readingSpeedTrend = calculateSpeedTrend(recentSessions),
            achievements = calculateAchievements(stats),
            recommendations = generateRecommendations(stats, weeklyStats)
        )
    }
    
    /**
     * Track reading goal progress
     */
    suspend fun createReadingGoal(
        userId: String,
        goalType: GoalType,
        targetValue: Int,
        startDate: Long,
        endDate: Long
    ) {
        val goal = ReadingGoal(
            id = UUID.randomUUID().toString(),
            userId = userId,
            goalType = goalType,
            targetValue = targetValue,
            currentProgress = 0,
            startDate = startDate,
            endDate = endDate
        )
        
        readingSessionDao.insertGoal(goal)
    }
    
    /**
     * Get active reading goals
     */
    fun getActiveGoalsFlow(userId: String): Flow<List<ReadingGoalWithProgress>> {
        return readingSessionDao.getActiveGoalsFlow(userId).map { goals ->
            goals.map { goal ->
                val progress = calculateGoalProgress(goal, userId)
                ReadingGoalWithProgress(
                    goal = goal,
                    progressPercentage = (progress.toFloat() / goal.targetValue.toFloat()) * 100f,
                    daysRemaining = calculateDaysRemaining(goal.endDate),
                    isOnTrack = isGoalOnTrack(goal, progress)
                )
            }
        }
    }
    
    /**
     * Update reading goals based on new session
     */
    private suspend fun updateReadingGoals(
        userId: String,
        sessionDuration: Long,
        wordsRead: Int,
        chapterId: String
    ) {
        val activeGoals = readingSessionDao.getActiveGoalsFlow(userId).first()
        
        activeGoals.forEach { goal ->
            val progressToAdd = when (goal.goalType) {
                GoalType.DAILY_MINUTES -> (sessionDuration / (1000 * 60)).toInt() // Convert to minutes
                GoalType.WEEKLY_CHAPTERS -> if (isChapterCompleted(chapterId, userId)) 1 else 0
                GoalType.MONTHLY_CHAPTERS -> if (isChapterCompleted(chapterId, userId)) 1 else 0
                GoalType.YEARLY_BOOKS -> 0 // Handle book completion separately
            }
            
            if (progressToAdd > 0) {
                val newProgress = goal.currentProgress + progressToAdd
                readingSessionDao.updateGoalProgress(goal.id, newProgress)
            }
        }
    }
    
    private fun calculateWordsRead(startPos: Int, endPos: Int, totalWords: Int): Int {
        return if (totalWords > 0) {
            val percentage = (endPos - startPos).toFloat() / totalWords.toFloat()
            (totalWords * percentage).toInt()
        } else {
            (endPos - startPos) / 5 // Approximate: 5 characters per word
        }
    }
    
    private fun calculateReadingSpeed(wordsRead: Int, durationMs: Long): Float {
        val durationMinutes = durationMs / (1000 * 60).toFloat()
        return if (durationMinutes > 0) wordsRead / durationMinutes else 0f
    }
    
    private suspend fun calculateLongestStreak(userId: String): Int {
        // Simplified implementation - in production, this would be more sophisticated
        val sessions = readingSessionDao.getRecentReadingSessions(userId, 365)
        // Calculate longest consecutive days with reading sessions
        return sessions.groupBy { session ->
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = session.timestamp
            calendar.get(Calendar.DAY_OF_YEAR)
        }.size // Simplified count
    }
    
    private fun calculateReadingConsistency(sessions: List<ReadingSession>): Float {
        if (sessions.isEmpty()) return 0f
        
        val daysWithSessions = sessions.groupBy { session ->
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = session.timestamp
            calendar.get(Calendar.DAY_OF_YEAR)
        }.size
        
        return daysWithSessions / 7.0f // Out of 7 days
    }
    
    private fun findPeakReadingTime(sessions: List<ReadingSession>): Int {
        if (sessions.isEmpty()) return 20 // Default to 8 PM
        
        val hourCounts = sessions.groupingBy { session ->
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = session.startTime
            calendar.get(Calendar.HOUR_OF_DAY)
        }.eachCount()
        
        return hourCounts.maxByOrNull { it.value }?.key ?: 20
    }
    
    private fun calculateSpeedTrend(sessions: List<ReadingSession>): Float {
        if (sessions.size < 2) return 0f
        
        val firstHalf = sessions.take(sessions.size / 2)
        val secondHalf = sessions.drop(sessions.size / 2)
        
        val firstHalfAvg = firstHalf.map { it.readingSpeedWpm }.average().toFloat()
        val secondHalfAvg = secondHalf.map { it.readingSpeedWpm }.average().toFloat()
        
        return secondHalfAvg - firstHalfAvg
    }
    
    private fun calculateAchievements(stats: ReadingStats): List<Achievement> {
        val achievements = mutableListOf<Achievement>()
        
        if (stats.currentStreak >= 7) {
            achievements.add(Achievement.WEEK_STREAK)
        }
        if (stats.currentStreak >= 30) {
            achievements.add(Achievement.MONTH_STREAK)
        }
        if (stats.chaptersCompleted >= 10) {
            achievements.add(Achievement.CHAPTER_MASTER)
        }
        if (stats.totalReadingTime >= 36000000L) { // 10 hours
            achievements.add(Achievement.DEDICATED_READER)
        }
        
        return achievements
    }
    
    private fun generateRecommendations(stats: ReadingStats, weeklyStats: WeeklyReadingSummary): List<String> {
        val recommendations = mutableListOf<String>()
        
        if (stats.currentStreak == 0) {
            recommendations.add("Start your reading journey! Even 10 minutes a day makes a difference.")
        } else if (stats.currentStreak < 7) {
            recommendations.add("Great start! Try to read for ${7 - stats.currentStreak} more days to build a habit.")
        }
        
        if (stats.averageReadingSpeedWpm < 200) {
            recommendations.add("Take your time to fully absorb the sacred texts. Quality over speed!")
        }
        
        if (weeklyStats.totalTime < 3600000L) { // Less than 1 hour per week
            recommendations.add("Consider setting aside more time for daily reading to deepen your understanding.")
        }
        
        return recommendations
    }
    
    private suspend fun calculateGoalProgress(goal: ReadingGoal, userId: String): Int {
        return when (goal.goalType) {
            GoalType.DAILY_MINUTES -> {
                val today = Calendar.getInstance()
                today.set(Calendar.HOUR_OF_DAY, 0)
                today.set(Calendar.MINUTE, 0)
                today.set(Calendar.SECOND, 0)
                today.set(Calendar.MILLISECOND, 0)
                val startOfDay = today.timeInMillis
                val endOfDay = startOfDay + 86400000L // 24 hours
                
                val todaySessions = readingSessionDao.getSessionsInDateRange(userId, startOfDay, endOfDay)
                (todaySessions.sumOf { it.duration } / (1000 * 60)).toInt() // Convert to minutes
            }
            else -> goal.currentProgress
        }
    }
    
    private fun calculateDaysRemaining(endDate: Long): Int {
        val now = System.currentTimeMillis()
        return ((endDate - now) / 86400000L).toInt() // Convert to days
    }
    
    private fun isGoalOnTrack(goal: ReadingGoal, currentProgress: Int): Boolean {
        val totalDays = ((goal.endDate - goal.startDate) / 86400000L).toInt()
        val daysPassed = ((System.currentTimeMillis() - goal.startDate) / 86400000L).toInt()
        val expectedProgress = (goal.targetValue * daysPassed) / totalDays
        
        return currentProgress >= expectedProgress * 0.8 // 80% of expected progress
    }
    
    private suspend fun isChapterCompleted(chapterId: String, userId: String): Boolean {
        // Check if user has read more than 80% of the chapter
        val sessions = readingSessionDao.getChapterReadingSessionsFlow(chapterId, userId).first()
        val maxPosition = sessions.maxOfOrNull { it.endPosition } ?: 0
        // Simplified - in production, compare with actual chapter length
        return maxPosition > 1000 // Arbitrary threshold
    }
}

/**
 * Reading insights data class
 */
data class ReadingInsights(
    val averageSessionDuration: Long,
    val readingConsistency: Float, // 0.0 to 1.0
    val peakReadingTime: Int, // Hour of day (0-23)
    val readingSpeedTrend: Float, // Positive = improving
    val achievements: List<Achievement>,
    val recommendations: List<String>
)

/**
 * Reading goal with progress information
 */
data class ReadingGoalWithProgress(
    val goal: ReadingGoal,
    val progressPercentage: Float,
    val daysRemaining: Int,
    val isOnTrack: Boolean
)

/**
 * Available achievements
 */
enum class Achievement {
    FIRST_SESSION,
    WEEK_STREAK,
    MONTH_STREAK,
    QUARTER_STREAK,
    YEAR_STREAK,
    CHAPTER_MASTER,
    BOOK_COMPLETE,
    DEDICATED_READER,
    SPEED_READER,
    CONSISTENT_READER
}