package com.example.zoroastervers.data

import android.util.Log
import com.example.zoroastervers.data.model.AppUpdate
import com.example.zoroastervers.network.ContentApiService
import com.example.zoroastervers.network.model.*
import com.example.zoroastervers.ui.common.SampleTexts
import com.example.zoroastervers.ui.model.LibraryItem
import com.example.zoroastervers.ui.model.CharacterDisplayItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for content data from Webcite backend
 * Handles caching, error handling, and data transformation
 */
@Singleton
class ContentRepository @Inject constructor(
    private val contentApiService: ContentApiService
) {
    private val TAG = "ContentRepository"
    
    // Cache for books
    private val _books = MutableStateFlow<List<LibraryItem>>(emptyList())
    val books: StateFlow<List<LibraryItem>> = _books.asStateFlow()
    
    // Cache for characters
    private val _characters = MutableStateFlow<List<CharacterDisplayItem>>(emptyList())
    val characters: StateFlow<List<CharacterDisplayItem>> = _characters.asStateFlow()

    // Cache for updates
    private val _updates = MutableStateFlow<List<AppUpdate>>(emptyList())
    val updates: StateFlow<List<AppUpdate>> = _updates.asStateFlow()
    
    // Loading states
    private val _isLoadingBooks = MutableStateFlow(false)
    val isLoadingBooks: StateFlow<Boolean> = _isLoadingBooks.asStateFlow()
    
    private val _isLoadingCharacters = MutableStateFlow(false)
    val isLoadingCharacters: StateFlow<Boolean> = _isLoadingCharacters.asStateFlow()

    private val _isLoadingUpdates = MutableStateFlow(false)
    val isLoadingUpdates: StateFlow<Boolean> = _isLoadingUpdates.asStateFlow()
    
    // Error states
    private val _booksError = MutableStateFlow<String?>(null)
    val booksError: StateFlow<String?> = _booksError.asStateFlow()
    
    private val _charactersError = MutableStateFlow<String?>(null)
    val charactersError: StateFlow<String?> = _charactersError.asStateFlow()

    private val _updatesError = MutableStateFlow<String?>(null)
    val updatesError: StateFlow<String?> = _updatesError.asStateFlow()
    
    /**
     * Load all books from the backend
     */
    suspend fun loadBooks(authToken: String? = null, forceRefresh: Boolean = false) {
        if (_isLoadingBooks.value) return
        if (!forceRefresh && _books.value.isNotEmpty()) return
        
        _isLoadingBooks.value = true
        _booksError.value = null
        
        try {
            // For now, use mock data. Replace with actual API call later
            _books.value = createMockLibraryItems()
            Log.d(TAG, "Loaded ${_books.value.size} books (mock data)")
        } catch (e: Exception) {
            _booksError.value = "Failed to load books: ${e.message}"
            Log.e(TAG, "Error loading books", e)
        } finally {
            _isLoadingBooks.value = false
        }
    }
    
    /**
     * Load all characters from the backend
     */
    suspend fun loadCharacters(forceRefresh: Boolean = false) {
        if (_isLoadingCharacters.value) return
        if (!forceRefresh && _characters.value.isNotEmpty()) return
        
        _isLoadingCharacters.value = true
        _charactersError.value = null
        
        try {
            // For now, use mock data. Replace with actual API call later
            _characters.value = createMockCharacters()
            Log.d(TAG, "Loaded ${_characters.value.size} characters (mock data)")
        } catch (e: Exception) {
            _charactersError.value = "Failed to load characters: ${e.message}"
            Log.e(TAG, "Error loading characters", e)
        } finally {
            _isLoadingCharacters.value = false
        }
    }

    /**
     * Load all updates from the backend
     */
    suspend fun loadUpdates(forceRefresh: Boolean = false) {
        if (_isLoadingUpdates.value) return
        if (!forceRefresh && _updates.value.isNotEmpty()) return
        
        _isLoadingUpdates.value = true
        _updatesError.value = null
        
        try {
            // For now, use mock data. Replace with actual API call later
            _updates.value = createMockUpdates()
            Log.d(TAG, "Loaded ${_updates.value.size} updates (mock data)")
        } catch (e: Exception) {
            _updatesError.value = "Failed to load updates: ${e.message}"
            Log.e(TAG, "Error loading updates", e)
        } finally {
            _isLoadingUpdates.value = false
        }
    }
    
    /**
     * Add a book to the library
     */
    fun addBookToLibrary(book: LibraryItem) {
        val currentBooks = _books.value.toMutableList()
        currentBooks.add(book)
        _books.value = currentBooks
    }
    
    // ===== MOCK DATA =====
    
    private fun createMockLibraryItems(): List<LibraryItem> {
        return listOf(
            LibraryItem(
                id = "avesta-yasna",
                title = "Yasna - Sacred Liturgy",
                author = "Zoroaster",
                coverImageUrl = null,
                progress = 15,
                totalChapters = 72,
                readChapters = 11,
                isFree = true,
                lastReadAt = (System.currentTimeMillis() - 172800000).toString(), // 2 days ago
                estimatedReadTime = 225, // 3h 45m
                hasAccess = true,
                subscriptionRequired = null,
                content = null
            ),
            LibraryItem(
                id = "avesta-gathas",
                title = "The Gathas - Divine Songs",
                author = "Zoroaster",
                coverImageUrl = null,
                progress = 45,
                totalChapters = 17,
                readChapters = 8,
                isFree = true,
                lastReadAt = (System.currentTimeMillis() - 86400000).toString(), // 1 day ago
                estimatedReadTime = 135, // 2h 15m
                hasAccess = true,
                subscriptionRequired = null,
                content = null
            ),
            LibraryItem(
                id = "avesta-vendidad",
                title = "Vendidad - Law Against Demons",
                author = "Zoroastrian Tradition",
                coverImageUrl = null,
                progress = 0,
                totalChapters = 22,
                readChapters = 0,
                isFree = false,
                lastReadAt = null,
                estimatedReadTime = 270, // 4h 30m
                hasAccess = false,
                subscriptionRequired = "premium",
                content = null
            ),
            LibraryItem(
                id = "avesta-yashts",
                title = "Yashts - Hymns to Divine Beings",
                author = "Zoroastrian Tradition",
                coverImageUrl = null,
                progress = 78,
                totalChapters = 21,
                readChapters = 16,
                isFree = false,
                lastReadAt = (System.currentTimeMillis() - 43200000).toString(), // 12 hours ago
                estimatedReadTime = 320, // 5h 20m
                hasAccess = true,
                subscriptionRequired = "premium",
                content = null
            ),
            LibraryItem(
                id = "zoroaster-biography",
                title = "Life of Zarathustra",
                author = "Historical Chronicles",
                coverImageUrl = null,
                progress = 100,
                totalChapters = 12,
                readChapters = 12,
                isFree = true,
                lastReadAt = (System.currentTimeMillis() - 604800000).toString(), // 1 week ago
                estimatedReadTime = 105, // 1h 45m
                hasAccess = true,
                subscriptionRequired = null,
                content = null
            ),
            LibraryItem(
                id = "sample-text-book",
                title = "Sample Text Book",
                author = "Zoroaster",
                coverImageUrl = null,
                progress = 0,
                totalChapters = 1,
                readChapters = 0,
                isFree = true,
                lastReadAt = null,
                estimatedReadTime = 10,
                hasAccess = true,
                subscriptionRequired = null,
                content = SampleTexts.getSampleChapterContent()
            )
        )
    }
    
    private fun createMockCharacters(): List<CharacterDisplayItem> {
        return listOf(
            CharacterDisplayItem(
                id = "ahura-mazda",
                name = "Ahura Mazda",
                slug = "ahura-mazda",
                description = "The supreme deity in Zoroastrianism, whose name means 'Wise Lord'. Creator of the universe and source of all goodness.",
                characterType = "Supreme Deity",
                portraitUrl = null,
                colorTheme = "#FFFFFF",
                significance = "The creator god, lord of wisdom and light",
                relatedBooksCount = 2
            ),
            CharacterDisplayItem(
                id = "zoroaster",
                name = "Zoroaster (Zarathustra)",
                slug = "zoroaster",
                description = "The prophet and founder of Zoroastrianism. He received divine revelation from Ahura Mazda and composed the Gathas.",
                characterType = "Prophet",
                portraitUrl = null,
                colorTheme = "#FFFFFF",
                significance = "Founder of Zoroastrianism, composer of the Gathas",
                relatedBooksCount = 2
            ),
            CharacterDisplayItem(
                id = "angra-mainyu",
                name = "Angra Mainyu (Ahriman)",
                slug = "angra-mainyu",
                description = "The destructive spirit in Zoroastrianism, opposite force to Ahura Mazda. Represents darkness and evil.",
                characterType = "Destructive Spirit",
                portraitUrl = null,
                colorTheme = "#FFFFFF",
                significance = "The source of evil and darkness",
                relatedBooksCount = 1
            ),
            CharacterDisplayItem(
                id = "mithra",
                name = "Mithra",
                slug = "mithra",
                description = "The yazata of covenant, light, and oath. One of the most important divine beings in Zoroastrianism.",
                characterType = "Yazata",
                portraitUrl = null,
                colorTheme = "#FFFFFF",
                significance = "Divine being of contracts and the sun",
                relatedBooksCount = 1
            ),
            CharacterDisplayItem(
                id = "amesha-spenta",
                name = "Amesha Spentas",
                slug = "amesha-spentas",
                description = "The six divine emanations of Ahura Mazda, each representing a divine concept like Good Thought and Truth.",
                characterType = "Divine Emanations",
                portraitUrl = null,
                colorTheme = "#FFFFFF",
                significance = "The six holy immortals, aspects of Ahura Mazda",
                relatedBooksCount = 2
            ),
            CharacterDisplayItem(
                id = "fravashis",
                name = "Fravashis",
                slug = "fravashis",
                description = "The guardian spirits in Zoroastrianism. Every living being has a fravashi that protects and guides them.",
                characterType = "Guardian Spirits",
                portraitUrl = null,
                colorTheme = "#FFFFFF",
                significance = "Protective spirits of all creation",
                relatedBooksCount = 1
            )
        )
    }

    private fun createMockUpdates(): List<AppUpdate> {
        return listOf(
            AppUpdate(
                id = "1",
                title = "New Feature: Dark Mode",
                message = "You can now enable dark mode in the settings.",
                published_at = (System.currentTimeMillis() - 86400000).toString(),
                author_id = "1"
            ),
            AppUpdate(
                id = "2",
                title = "New Content: The Gathas",
                message = "The Gathas, the most sacred texts of Zoroastrianism, are now available in the library.",
                published_at = (System.currentTimeMillis() - 172800000).toString(),
                author_id = "1"
            )
        )
    }
}