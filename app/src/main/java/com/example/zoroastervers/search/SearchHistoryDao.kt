package com.example.zoroastervers.search

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * DAO interface for search history operations
 */
@Dao
interface SearchHistoryDao {
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentSearches(limit: Int): List<SearchHistoryItem>
    
    @Query("SELECT * FROM search_history WHERE query LIKE '%' || :query || '%' ORDER BY timestamp DESC LIMIT 5")
    suspend fun getSuggestions(query: String): List<SearchHistoryItem>
    
    @Query("SELECT COUNT(*) FROM search_history")
    suspend fun getTotalSearchCount(): Int
    
    @Query("SELECT COUNT(*) FROM search_history WHERE resultCount > 0")
    suspend fun getSuccessfulSearchCount(): Int
    
    @Query("SELECT query FROM search_history GROUP BY query ORDER BY COUNT(*) DESC LIMIT :limit")
    suspend fun getTopQueries(limit: Int): List<Pair<String, Int>>
    
    @Query("SELECT AVG(resultCount) FROM search_history")
    suspend fun getAverageResultCount(): Float
    
    @Query("SELECT (COUNT(*) * 100.0 / (SELECT COUNT(*) FROM search_history)) FROM search_history WHERE searchMode = 'SEMANTIC'")
    suspend fun getSemanticSearchPercentage(): Float
    
    @Query("SELECT DISTINCT themes FROM search_history WHERE themes IS NOT NULL ORDER BY COUNT(*) DESC LIMIT 10")
    suspend fun getTopSearchThemes(): List<String>
    
    @Query("SELECT DISTINCT books FROM search_history WHERE books IS NOT NULL ORDER BY COUNT(*) DESC LIMIT 10")
    suspend fun getPreferredBooks(): List<String>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchHistory(item: SearchHistoryItem): Long
    
    @Query("SELECT * FROM saved_searches ORDER BY createdAt DESC")
    fun getSavedSearches(): Flow<List<SavedSearch>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedSearch(savedSearch: SavedSearch): Long
}

/**
 * Default implementation for SearchHistoryDao when Room is not available
 */
@Singleton
class SearchHistoryDaoImpl @Inject constructor() : SearchHistoryDao {
    
    // In-memory storage for now - replace with Room database later
    private val searchHistory = mutableListOf<SearchHistoryItem>()
    private val savedSearches = mutableListOf<SavedSearch>()
    
    override suspend fun getRecentSearches(limit: Int): List<SearchHistoryItem> {
        return searchHistory.sortedByDescending { it.timestamp }.take(limit)
    }
    
    override suspend fun getSuggestions(query: String): List<SearchHistoryItem> {
        return searchHistory.filter { it.query.contains(query, ignoreCase = true) }
            .sortedByDescending { it.timestamp }
            .take(5)
    }
    
    override suspend fun getTotalSearchCount(): Int {
        return searchHistory.size
    }
    
    override suspend fun getSuccessfulSearchCount(): Int {
        return searchHistory.count { it.resultCount > 0 }
    }
    
    override suspend fun getTopQueries(limit: Int): List<Pair<String, Int>> {
        return searchHistory.groupBy { it.query }
            .map { (query, items) -> query to items.size }
            .sortedByDescending { it.second }
            .take(limit)
    }
    
    override suspend fun getAverageResultCount(): Float {
        return if (searchHistory.isNotEmpty()) {
            searchHistory.map { it.resultCount }.average().toFloat()
        } else 0f
    }
    
    override suspend fun getSemanticSearchPercentage(): Float {
        val semanticCount = searchHistory.count { it.searchMode == SearchMode.SEMANTIC }
        return if (searchHistory.isNotEmpty()) {
            (semanticCount * 100.0f / searchHistory.size)
        } else 0f
    }
    
    override suspend fun getTopSearchThemes(): List<String> {
        // TODO: Implement theme extraction from search history
        return emptyList()
    }
    
    override suspend fun getPreferredBooks(): List<String> {
        // TODO: Implement book preference extraction from search history
        return emptyList()
    }
    
    override suspend fun insertSearchHistory(item: SearchHistoryItem): Long {
        searchHistory.add(item)
        // Keep only last 1000 items
        if (searchHistory.size > 1000) {
            searchHistory.removeAt(0)
        }
        return item.id.toLong()
    }
    
    override fun getSavedSearches(): Flow<List<SavedSearch>> {
        return kotlinx.coroutines.flow.flowOf(savedSearches.sortedByDescending { it.createdAt })
    }
    
    override suspend fun insertSavedSearch(savedSearch: SavedSearch): Long {
        savedSearches.add(savedSearch)
        return savedSearch.id.toLong()
    }
}