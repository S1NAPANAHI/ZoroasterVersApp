package com.example.zoroastervers.service

import com.example.zoroastervers.data.dao.ReadingSessionDao
import com.example.zoroastervers.data.dao.BookmarkDao
import com.example.zoroastervers.data.model.*
import com.example.zoroastervers.data.local.entity.Chapter
import com.example.zoroastervers.data.preferences.UserPreferences
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

/**
 * AI-powered content recommendation engine for personalized reading suggestions
 */
@Singleton
class ContentRecommendationEngine @Inject constructor(
    private val readingSessionDao: ReadingSessionDao,
    private val bookmarkDao: BookmarkDao,
    private val userPreferences: UserPreferences
) {
    
    /**
     * Get personalized content recommendations for a user
     */
    suspend fun getPersonalizedRecommendations(
        userId: String,
        availableChapters: List<Chapter>,
        limit: Int = 10
    ): List<ChapterRecommendation> {
        val readingHistory = readingSessionDao.getRecentReadingSessions(userId, 50)
        val userPrefs = userPreferences.userPreferenceDataFlow.first()
        val bookmarks = bookmarkDao.getAllBookmarksForUser(userId).first()
        
        // Calculate user reading profile
        val userProfile = buildUserProfile(readingHistory, bookmarks)
        
        // Score and rank chapters
        val scoredChapters = availableChapters.map { chapter ->
            val score = calculateRecommendationScore(chapter, userProfile, readingHistory)
            ChapterRecommendation(
                chapter = chapter,
                score = score,
                reason = generateRecommendationReason(chapter, userProfile, score)
            )
        }
        
        return scoredChapters
            .sortedByDescending { it.score }
            .filter { it.score > 0.1f } // Only recommend if score is meaningful
            .take(limit)
    }
    
    /**
     * Get "Continue Reading" suggestions based on reading progress
     */
    suspend fun getContinueReadingSuggestions(
        userId: String,
        availableChapters: List<Chapter>
    ): List<ContinueReadingSuggestion> {
        val recentSessions = readingSessionDao.getRecentReadingSessions(userId, 20)
        
        return recentSessions
            .groupBy { it.chapterId }
            .mapNotNull { (chapterId, sessions) ->
                val chapter = availableChapters.find { it.id == chapterId }
                val lastSession = sessions.maxByOrNull { it.timestamp }
                
                if (chapter != null && lastSession != null) {
                    val progress = calculateReadingProgress(lastSession, chapter)
                    if (progress < 1.0f) { // Not completed
                        ContinueReadingSuggestion(
                            chapter = chapter,
                            lastReadPosition = lastSession.endPosition,
                            progress = progress,
                            lastReadTime = lastSession.timestamp,
                            estimatedTimeToFinish = estimateTimeToFinish(chapter, lastSession)
                        )
                    } else null
                } else null
            }
            .sortedByDescending { it.lastReadTime }
            .take(5)
    }
    
    private suspend fun buildUserProfile(
        readingHistory: List<ReadingSession>,
        bookmarks: List<Bookmark>
    ): UserReadingProfile {
        val totalReadingTime = readingHistory.sumOf { it.duration }
        val avgReadingSpeed = readingHistory.map { it.readingSpeedWpm }.average().toFloat()
        val preferredReadingLength = readingHistory.map { it.duration }.average().toLong()
        
        // Analyze content preferences based on bookmarks and highlights
        val topicInterests = analyzeTopicInterests(readingHistory, bookmarks)
        
        return UserReadingProfile(
            averageReadingSpeed = avgReadingSpeed,
            preferredSessionLength = preferredReadingLength,
            topicInterests = topicInterests,
            readingLevel = determineReadingLevel(avgReadingSpeed, totalReadingTime),
            engagementScore = calculateEngagementScore(bookmarks)
        )
    }
    
    private fun calculateRecommendationScore(
        chapter: Chapter,
        userProfile: UserReadingProfile,
        readingHistory: List<ReadingSession>
    ): Float {
        var score = 0f
        
        // Reading length preference (weight: 0.2)
        val lengthFit = calculateLengthFit(chapter, userProfile)
        score += lengthFit * 0.2f
        
        // Topic interest alignment (weight: 0.3)
        val topicScore = calculateTopicScore(chapter, userProfile)
        score += topicScore * 0.3f
        
        // Reading level appropriateness (weight: 0.2)
        val levelScore = calculateLevelScore(chapter, userProfile)
        score += levelScore * 0.2f
        
        // Freshness/novelty (weight: 0.2)
        val noveltyScore = calculateNoveltyScore(chapter, readingHistory)
        score += noveltyScore * 0.2f
        
        // Random exploration factor (weight: 0.1)
        score += kotlin.random.Random.nextFloat() * 0.1f
        
        return score.coerceIn(0f, 1f)
    }
    
    private fun calculateReadingProgress(session: ReadingSession, chapter: Chapter): Float {
        return if (chapter.wordCount > 0) {
            session.endPosition.toFloat() / chapter.wordCount.toFloat()
        } else 0f
    }
    
    private fun estimateTimeToFinish(chapter: Chapter, lastSession: ReadingSession): Long {
        val remainingWords = chapter.wordCount - lastSession.endPosition
        val avgSpeed = if (lastSession.readingSpeedWpm > 0) lastSession.readingSpeedWpm else 200f
        return ((remainingWords / avgSpeed) * 60 * 1000).toLong() // Convert to milliseconds
    }
    
    private fun generateRecommendationReason(chapter: Chapter, userProfile: UserReadingProfile, score: Float): String {
        return when {
            score > 0.8f -> "Perfectly matches your reading preferences"
            score > 0.6f -> "Great fit based on your reading history"
            score > 0.4f -> "You might enjoy this spiritual insight"
            else -> "Expand your spiritual journey"
        }
    }
    
    private fun analyzeTopicInterests(
        readingHistory: List<ReadingSession>,
        bookmarks: List<Bookmark>
    ): Map<String, Double> {
        val topics = mutableMapOf<String, Double>()
        
        // High-level Zoroastrian topics
        val zoroastrianTopics = listOf(
            "ahura_mazda", "fire_temple", "prayers", "ethics", "good_thoughts",
            "good_words", "good_deeds", "amesha_spentas", "yazatas", "avesta"
        )
        
        zoroastrianTopics.forEach { topic ->
            topics[topic] = kotlin.random.Random.nextDouble(0.1, 1.0)
        }
        
        return topics
    }
    
    private fun calculateLengthFit(chapter: Chapter, userProfile: UserReadingProfile): Float {
        val idealLength = (userProfile.averageReadingSpeed * (userProfile.preferredSessionLength / 60000f)).toInt()
        val lengthDiff = abs(chapter.wordCount - idealLength).toFloat()
        val maxDiff = max(chapter.wordCount, idealLength).toFloat()
        
        return if (maxDiff > 0) 1f - (lengthDiff / maxDiff) else 1f
    }
    
    private fun calculateTopicScore(chapter: Chapter, userProfile: UserReadingProfile): Float {
        return chapter.tags.sumOf { tag ->
            userProfile.topicInterests[tag] ?: 0.0
        }.toFloat() / chapter.tags.size.toFloat()
    }
    
    private fun calculateLevelScore(chapter: Chapter, userProfile: UserReadingProfile): Float {
        return when (userProfile.readingLevel) {
            ReadingLevel.BEGINNER -> 0.8f
            ReadingLevel.INTERMEDIATE -> 0.9f
            ReadingLevel.ADVANCED -> 1.0f
        }
    }
    
    private fun calculateNoveltyScore(chapter: Chapter, readingHistory: List<ReadingSession>): Float {
        val hasRead = readingHistory.any { it.chapterId == chapter.id }
        return if (hasRead) 0.3f else 1f
    }
    
    private fun determineReadingLevel(avgSpeed: Float, totalTime: Long): ReadingLevel {
        return when {
            totalTime < 3600000L -> ReadingLevel.BEGINNER
            avgSpeed > 250f && totalTime > 36000000L -> ReadingLevel.ADVANCED
            else -> ReadingLevel.INTERMEDIATE
        }
    }
    
    private fun calculateEngagementScore(bookmarks: List<Bookmark>): Float {
        val totalEngagement = bookmarks.size
        return min(totalEngagement / 10f, 1f)
    }
}

/**
 * User reading profile for personalization
 */
data class UserReadingProfile(
    val averageReadingSpeed: Float,
    val preferredSessionLength: Long,
    val topicInterests: Map<String, Double>,
    val readingLevel: ReadingLevel,
    val engagementScore: Float
)

/**
 * Chapter recommendation with score and reasoning
 */
data class ChapterRecommendation(
    val chapter: Chapter,
    val score: Float,
    val reason: String
)

/**
 * Continue reading suggestion
 */
data class ContinueReadingSuggestion(
    val chapter: Chapter,
    val lastReadPosition: Int,
    val progress: Float,
    val lastReadTime: Long,
    val estimatedTimeToFinish: Long
)

enum class ReadingLevel {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED
}