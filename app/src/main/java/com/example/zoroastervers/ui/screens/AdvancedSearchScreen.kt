package com.example.zoroastervers.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.zoroastervers.search.DomainSearchState
import com.example.zoroastervers.search.SearchResult
import com.example.zoroastervers.search.SearchMode
import com.example.zoroastervers.ui.components.*
import com.example.zoroastervers.ui.viewmodels.SearchViewModel

import kotlinx.coroutines.launch

/**
 * Advanced Search Screen with multiple search modes and intelligent features:
 * - Real-time search suggestions
 * - AI-powered semantic search
 * - Advanced filtering options
 * - Search history and saved searches
 * - Visual search analytics
 */
@Composable
fun AdvancedSearchScreen(
    onNavigateToResult: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val savedSearches by viewModel.savedSearches.collectAsStateWithLifecycle()

    var showAdvancedFilters by remember { mutableStateOf(false) }
    var showSearchHistory by remember { mutableStateOf(false) }
    var showSavedSearches by remember { mutableStateOf(false) }
    var activeSearchMode by remember { mutableStateOf(SearchMode.FULL_TEXT) }

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SearchHeader(
            query = searchQuery,
            onQueryChange = { viewModel.updateQuery(it) },
            onSearch = {
                viewModel.performSearch(activeSearchMode)
                keyboardController?.hide()
            },
            onBack = onNavigateBack,
            searchMode = activeSearchMode,
            onSearchModeChange = { activeSearchMode = it },
            focusRequester = focusRequester,
            modifier = Modifier.fillMaxWidth()
        )

        SearchModeSelector(
            selectedMode = activeSearchMode,
            onModeSelected = { mode ->
                activeSearchMode = mode
                if (searchQuery.isNotBlank()) {
                    viewModel.performSearch(activeSearchMode)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        QuickActionsRow(
            onShowFilters = { showAdvancedFilters = !showAdvancedFilters },
            onShowHistory = { showSearchHistory = !showSearchHistory },
            onShowSaved = { showSavedSearches = !showSavedSearches },
            hasActiveFilters = viewModel.hasActiveFilters(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        Box(modifier = Modifier.weight(1f)) {
            when {
                searchQuery.isNotBlank() && suggestions.isNotEmpty() && searchState.results.isEmpty() -> {
                    SearchSuggestionsView(
                        suggestions = suggestions,
                        onSuggestionClick = { suggestion ->
                            val textToUpdate = when (suggestion) {
                                is com.example.zoroastervers.search.SearchSuggestion.History -> suggestion.query
                                is com.example.zoroastervers.search.SearchSuggestion.Content -> suggestion.title
                                is com.example.zoroastervers.search.SearchSuggestion.Semantic -> suggestion.concept
                            }
                            viewModel.updateQuery(textToUpdate)
                            viewModel.performSearch(activeSearchMode)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                searchState.results.isNotEmpty() -> {
                    SearchResultsView(
                        searchState = searchState,
                        onResultClick = { id: String -> onNavigateToResult(id) },
                        onBookmarkResult = { result: SearchResult -> viewModel.bookmarkResult(result) },
                        onShareResult = { result: SearchResult -> viewModel.shareResult(result) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                searchQuery.isBlank() && searchHistory.isNotEmpty() -> {
                    SearchHistoryView(
                        history = searchHistory,
                        onHistoryItemClick = { item ->
                            viewModel.updateQuery(item.query)
                            viewModel.performSearch(activeSearchMode)
                        },
                        onDeleteHistoryItem = { item -> viewModel.deleteHistoryItem(item) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    SearchEmptyState(
                        onQuickSearchClick = { query ->
                            viewModel.updateQuery(query)
                            viewModel.performSearch(activeSearchMode)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            if (searchState.loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        AnimatedVisibility(
            visible = showAdvancedFilters,
            enter = slideInVertically { it },
            exit = slideOutVertically { it }
        ) {
            AdvancedFiltersPanel(
                currentFilters = viewModel.getCurrentFilters(),
                onFiltersApplied = { filters ->
                    viewModel.applyFilters(filters)
                    showAdvancedFilters = false
                },
                onClose = { showAdvancedFilters = false },
                modifier = Modifier.fillMaxWidth()
            )
        }

        AnimatedVisibility(
            visible = showSavedSearches,
            enter = slideInVertically { it },
            exit = slideOutVertically { it }
        ) {
            SavedSearchesPanel(
                savedSearches = savedSearches,
                onExecuteSearch = { search ->
                    viewModel.executeSavedSearch(search)
                    showSavedSearches = false
                },
                onDeleteSearch = { search -> viewModel.deleteSavedSearch(search) },
                onClose = { showSavedSearches = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    var showSaveSearchDialog by remember { mutableStateOf(false) }
    if (showSaveSearchDialog) {
        SaveSearchDialog(
            currentQuery = searchQuery,
            currentFilters = viewModel.getCurrentFilters(),
            onSave = { name ->
                viewModel.saveCurrentSearch(name)
                showSaveSearchDialog = false
            },
            onDismiss = { showSaveSearchDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onBack: () -> Unit,
    searchMode: SearchMode,
    onSearchModeChange: (SearchMode) -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        when (searchMode) {
                            SearchMode.SEMANTIC -> "Ask about concepts, meanings..."
                            SearchMode.FULL_TEXT -> "Search verses, chapters..."
                            SearchMode.QUICK -> "Quick search..."
                            SearchMode.HYBRID -> "Smart search..."
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, "Search") },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Clear, "Clear")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "Back")
            }
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchModeSelector(
    selectedMode: SearchMode,
    onModeSelected: (SearchMode) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(SearchMode.values()) { mode ->
            FilterChip(
                selected = selectedMode == mode,
                onClick = { onModeSelected(mode) },
                label = {
                    Text(
                        when (mode) {
                            SearchMode.QUICK -> "Quick"
                            SearchMode.FULL_TEXT -> "Precise"
                            SearchMode.SEMANTIC -> "AI Search"
                            SearchMode.HYBRID -> "Smart"
                        }
                    )
                },
                leadingIcon = {
                    if (selectedMode == mode) {
                        Icon(
                            imageVector = Icons.Filled.Done,
                            contentDescription = "Selected"
                        )
                    }
                }
            )
        }
    }
}