package com.example.zoroastervers.search

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import com.example.zoroastervers.search.SearchState
import com.example.zoroastervers.search.SearchFilters
import com.example.zoroastervers.search.SearchResult
import com.example.zoroastervers.search.SearchSuggestion
import com.example.zoroastervers.search.SearchHistoryItem
import com.example.zoroastervers.search.SavedSearch
import com.example.zoroastervers.search.SearchMode
import com.example.zoroastervers.search.SearchContext
import com.example.zoroastervers.search.SearchAnalytics
import com.example.zoroastervers.search.UserSearchProfile
import com.example.zoroastervers.search.ReadingLevel

/**
 * Advanced Search Engine with multiple search modes:
 * - Full-text search across all content
 * - Semantic search using AI embeddings
 * - Filtered search by book, chapter, theme
 * - Smart suggestions and autocomplete
 * - Search history and saved searches
 */
@Singleton
class AdvancedSearchEngine @Inject constructor(
    private val searchRepository: SearchRepository,
    private val aiSearchService: AISearchService,
    private val searchHistoryDao: SearchHistoryDao
) {
    private val _searchState = MutableStateFlow(SearchState())
    val searchState: StateFlow<SearchState> = _searchState.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    private val _searchFilters = MutableStateFlow(SearchFilters())
    val searchFilters: StateFlow<SearchFilters> = _searchFilters.asStateFlow()
    
    private val _searchHistory = MutableStateFlow<List<SearchHistoryItem>>(emptyList())
    val searchHistory: StateFlow<List<SearchHistoryItem>> = _searchHistory.asStateFlow()
    
    private val _suggestions = MutableStateFlow<List<SearchSuggestion>>(emptyList())
    val suggestions: StateFlow<List<SearchSuggestion>> = _suggestions.asStateFlow()
    
    /**
     * Main search function with debouncing and intelligent routing
     */
    suspend fun search(query: String, filters: SearchFilters = SearchFilters()): List<SearchResult> {
        _searchQuery.value = query
        _searchFilters.value = filters
        
        if (query.isBlank()) {
            _searchState.value = SearchState()
            return emptyList()
        }
        
        _searchState.value = _searchState.value.copy(isLoading = true, error = null)
        
        // Route to appropriate search method based on query characteristics
        return when {
            query.length < 3 -> performQuickSearch(query, filters)
            isSemanticQuery(query) -> performSemanticSearch(query, filters)
            else -> performFullTextSearch(query, filters)
        }
    }
    
    /**
     * Quick search for short queries - focuses on exact matches
     */
    private suspend fun performQuickSearch(query: String, filters: SearchFilters): List<SearchResult> {
        val results = searchRepository.quickSearch(query, filters)
        updateSearchResults(results, SearchMode.QUICK)
        saveSearchHistory(query, SearchMode.QUICK)
        return results
    }
    
    /**
     * Full-text search using traditional indexing
     */
    private suspend fun performFullTextSearch(query: String, filters: SearchFilters): List<SearchResult> {
        val results = searchRepository.fullTextSearch(query, filters)
        updateSearchResults(results, SearchMode.FULL_TEXT)
        saveSearchHistory(query, SearchMode.FULL_TEXT)
        return results
    }
    
    /**
     * AI-powered semantic search for conceptual queries
     */
    private suspend fun performSemanticSearch(query: String, filters: SearchFilters): List<SearchResult> {
        return try {
            val semanticResults = aiSearchService.semanticSearch(query, filters)
            val combinedResults = combineWithTraditionalSearch(query, semanticResults, filters)
            updateSearchResults(combinedResults, SearchMode.SEMANTIC)
            saveSearchHistory(query, SearchMode.SEMANTIC)
            combinedResults
        } catch (e: Exception) {
            // Fallback to traditional search if AI service fails
            performFullTextSearch(query, filters)
        }
    }
    
    /**
     * Advanced search with multiple parameters
     */
    suspend fun advancedSearch(
        textQuery: String = "",
        themes: List<String> = emptyList(),
        books: List<String> = emptyList(),
        dateRange: Pair<Long, Long>? = null,
        hasBookmarks: Boolean = false,
        hasHighlights: Boolean = false,
        readingLevel: ReadingLevel? = null
    ): List<SearchResult> {
        val filters = SearchFilters(
            themes = themes,
            books = books,
            dateRange = dateRange,
            hasBookmarks = hasBookmarks,
            hasHighlights = hasHighlights,
            readingLevel = readingLevel
        )
        
        return searchRepository.advancedSearch(textQuery, filters)
    }
    
    /**
     * Generate search suggestions based on partial input
     */
    suspend fun generateSuggestions(partialQuery: String) {
        if (partialQuery.length < 2) {
            _suggestions.value = emptyList()
            return
        }
        
        val suggestions = mutableListOf<SearchSuggestion>()
        
        // Add historical suggestions
        val historySuggestions = searchHistoryDao.getSuggestions(partialQuery)
            .map { SearchSuggestion.History(it.query, it.resultCount) }
        suggestions.addAll(historySuggestions)
        
        // Add content-based suggestions
        val contentSuggestions = searchRepository.getContentSuggestions(partialQuery)
            .map { SearchSuggestion.Content(it.title, it.type) }
        suggestions.addAll(contentSuggestions)
        
        // Add semantic suggestions if query is conceptual
        if (isSemanticQuery(partialQuery)) {
            val semanticSuggestions = aiSearchService.getSemanticSuggestions(partialQuery)
                .map { SearchSuggestion.Semantic(it.concept, it.confidence) }
            suggestions.addAll(semanticSuggestions)
        }
        
        _suggestions.value = suggestions
            .sortedByDescending { suggestion ->
                when (suggestion) {
                    is SearchSuggestion.History -> suggestion.relevance
                    is SearchSuggestion.Content -> suggestion.relevance
                    is SearchSuggestion.Semantic -> suggestion.relevance
                }
            }
            .take(10)
    }
    
    /**
     * Search within specific context (e.g., current chapter)
     */
    suspend fun contextualSearch(
        query: String,
        context: SearchContext
    ): List<SearchResult> {
        val filters = when (context) {
            is SearchContext.Chapter -> SearchFilters(chapterIds = listOf(context.chapterId))
            is SearchContext.Book -> SearchFilters(books = listOf(context.bookId))
            is SearchContext.UserContent -> SearchFilters(
                hasBookmarks = context.includeBookmarks,
                hasHighlights = context.includeHighlights
            )
            else -> SearchFilters() // Default case for any unhandled SearchContext types
        }
        
        return searchRepository.contextualSearch(query, filters)
    }
    
    /**
     * Smart search that adapts to user behavior
     */
    suspend fun smartSearch(query: String): List<SearchResult> {
        val userProfile = getUserSearchProfile()
        val adaptedFilters = adaptFiltersToUser(userProfile)
        
        // Use user's reading history to boost relevant results
        val results = search(query, adaptedFilters)
        return boostResultsBasedOnUserPreferences(results, userProfile)
    }
    
    /**
     * Save a search for later reference
     */
    suspend fun saveSearch(
        name: String,
        query: String,
        filters: SearchFilters
    ): SavedSearch {
        val savedSearch = SavedSearch(
            name = name,
            query = query,
            filters = filters,
            createdAt = System.currentTimeMillis()
        )
        
        searchHistoryDao.insertSavedSearch(savedSearch)
        return savedSearch
    }
    
    /**
     * Get saved searches
     */
    fun getSavedSearches(): Flow<List<SavedSearch>> {
        return searchHistoryDao.getSavedSearches()
    }
    
    /**
     * Execute a saved search
     */
    suspend fun executeSavedSearch(savedSearch: SavedSearch): List<SearchResult> {
        return searchRepository.fullTextSearch(savedSearch.query, savedSearch.filters)
    }
    
    /**
     * Clear search state
     */
    fun clearSearch() {
        _searchQuery.value = ""
        _searchState.value = SearchState()
        _suggestions.value = emptyList()
    }
    
    /**
     * Get search analytics
     */
    suspend fun getSearchAnalytics(): SearchAnalytics {
        return SearchAnalytics(
            totalSearches = searchHistoryDao.getTotalSearchCount(),
            topQueries = searchHistoryDao.getTopQueries(10),
            searchSuccessRate = calculateSearchSuccessRate(),
            averageResultsPerSearch = searchHistoryDao.getAverageResultCount(),
            semanticSearchUsage = searchHistoryDao.getSemanticSearchPercentage()
        )
    }
    
    // Private helper methods
    
    private fun isSemanticQuery(query: String): Boolean {
        val semanticIndicators = listOf(
            "meaning of", "what is", "explain", "significance",
            "philosophy", "teaching", "wisdom", "concept",
            "similar to", "related to", "compare"
        )
        
        return semanticIndicators.any { indicator ->
            query.lowercase().contains(indicator)
        } || query.split(" ").size > 5 // Long queries are often conceptual
    }
    
    private suspend fun combineWithTraditionalSearch(
        query: String,
        semanticResults: List<SearchResult>,
        filters: SearchFilters
    ): List<SearchResult> {
        val traditionalResults = searchRepository.fullTextSearch(query, filters)
        
        // Merge and rank results
        val combinedResults = mutableMapOf<String, SearchResult>()
        
        // Add semantic results with boosted relevance
        semanticResults.forEach { result ->
            combinedResults[result.id] = result.copy(
                relevanceScore = result.relevanceScore * 1.2f,
                searchMode = SearchMode.SEMANTIC
            )
        }
        
        // Add traditional results
        traditionalResults.forEach { result ->
            val existing = combinedResults[result.id]
            if (existing != null) {
                // Combine scores if result appears in both
                combinedResults[result.id] = existing.copy(
                    relevanceScore = (existing.relevanceScore + result.relevanceScore) / 2,
                    searchMode = SearchMode.HYBRID
                )
            } else {
                combinedResults[result.id] = result
            }
        }
        
        return combinedResults.values
            .sortedByDescending { it.relevanceScore }
            .take(50) // Limit results for performance
    }
    
    private suspend fun updateSearchResults(results: List<SearchResult>, mode: SearchMode) {
        _searchState.value = _searchState.value.copy(
            results = results,
            isLoading = false,
            searchMode = mode,
            resultCount = results.size,
            searchTime = System.currentTimeMillis()
        )
    }
    
    private suspend fun saveSearchHistory(query: String, mode: SearchMode) {
        val historyItem = SearchHistoryItem(
            query = query,
            searchMode = mode,
            resultCount = _searchState.value.resultCount,
            timestamp = System.currentTimeMillis()
        )
        
        searchHistoryDao.insertSearchHistory(historyItem)
        
        // Update local history state
        val currentHistory = _searchHistory.value.toMutableList()
        currentHistory.add(0, historyItem)
        _searchHistory.value = currentHistory.take(50) // Keep last 50 searches
    }
    
    private suspend fun getUserSearchProfile(): UserSearchProfile {
        val recentSearches = searchHistoryDao.getRecentSearches(100)
        val topThemes = searchHistoryDao.getTopSearchThemes()
        val preferredBooks = searchHistoryDao.getPreferredBooks()
        
        return UserSearchProfile(
            frequentQueries = recentSearches.map { it.query },
            preferredThemes = topThemes,
            preferredBooks = preferredBooks,
            semanticSearchPreference = calculateSemanticPreference(recentSearches)
        )
    }
    
    private fun adaptFiltersToUser(profile: UserSearchProfile): SearchFilters {
        return SearchFilters(
            themes = profile.preferredThemes.take(3),
            books = profile.preferredBooks.take(5)
        )
    }
    
    private fun boostResultsBasedOnUserPreferences(
        results: List<SearchResult>,
        profile: UserSearchProfile
    ): List<SearchResult> {
        return results.map { result ->
            var boostFactor = 1.0f
            
            // Boost results from preferred books
            if (profile.preferredBooks.contains(result.bookId)) {
                boostFactor += 0.2f
            }
            
            // Boost results with preferred themes
            result.themes.forEach { theme ->
                if (profile.preferredThemes.contains(theme)) {
                    boostFactor += 0.1f
                }
            }
            
            result.copy(relevanceScore = result.relevanceScore * boostFactor)
        }.sortedByDescending { it.relevanceScore }
    }
    
    private suspend fun calculateSearchSuccessRate(): Float {
        val totalSearches = searchHistoryDao.getTotalSearchCount()
        val successfulSearches = searchHistoryDao.getSuccessfulSearchCount() // Results > 0
        
        return if (totalSearches > 0) {
            successfulSearches.toFloat() / totalSearches.toFloat()
        } else 0f
    }
    
    private fun calculateSemanticPreference(
        recentSearches: List<SearchHistoryItem>
    ): Float {
        val semanticSearches = recentSearches.count { it.searchMode == SearchMode.SEMANTIC }
        return if (recentSearches.isNotEmpty()) {
            semanticSearches.toFloat() / recentSearches.size.toFloat()
        } else 0f
    }
}

// Data classes for search functionality

enum class MatchType {
    EXACT, PARTIAL, FUZZY, SEMANTIC
}

enum class ReadingLevel {
    BEGINNER, INTERMEDIATE, ADVANCED, SCHOLARLY
}