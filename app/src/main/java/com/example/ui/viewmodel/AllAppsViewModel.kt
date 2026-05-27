package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.gemini.GeminiClient
import com.example.ui.models.AppService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

// --- Tab Instance Model ---
data class TabInstance(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "AllApps Hub",
    val url: String = "https://www.google.com",
    val isDesktop: Boolean = false,
    val isIncognito: Boolean = false,
    val progress: Int = 0,
    val isLoading: Boolean = false,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false
)

// --- AI Chat Message ---
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String, // "user" or "ai"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

// --- ViewModel ---
class AllAppsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = AllAppsRepository(database.dao())

    // --- State Navigation ---
    // Flow: splash -> intro -> setup -> main
    private val _currentAppFlowState = MutableStateFlow("splash")
    val currentAppFlowState: StateFlow<String> = _currentAppFlowState.asStateFlow()

    // Active bottom tab: "dashboard", "apps", "ai_assistant", "notes", "settings"
    private val _activeBottomTab = MutableStateFlow("dashboard")
    val activeBottomTab: StateFlow<String> = _activeBottomTab.asStateFlow()

    // --- Tab System States ---
    private val _tabs = MutableStateFlow<List<TabInstance>>(listOf(TabInstance(name = "Google Search", url = "https://www.google.com")))
    val tabs: StateFlow<List<TabInstance>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow<String?>(null)
    val activeTabId: StateFlow<String?> = _activeTabId.asStateFlow()

    init {
        // Automatically make the first tab active
        _activeTabId.value = _tabs.value.first().id
    }

    // --- Universal Search ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // --- Room Database Collected Streams ---
    val bookmarks: StateFlow<List<Bookmark>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<HistoryItem>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<QuickNote>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- AI Assistant Chats ---
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage(sender = "ai", text = "Welcome to AllApps Hub AI Assistant! 🌌 I can help you search the web, manage bookmarks, take notes, or learn how to access your Google account securely here. How can I assist you today?")
    ))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // --- Theme & Custom Wallpapers ---
    // 0: Nebula Purple, 1: Cyberpunk Matrix, 2: Holographic Blue, 3: OLED Deep Space, 4: Solar Flare
    private val _selectedWallpaperIndex = MutableStateFlow(2)
    val selectedWallpaperIndex: StateFlow<Int> = _selectedWallpaperIndex.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Recent used apps
    private val _recentApps = MutableStateFlow<List<AppService>>(emptyList())
    val recentApps: StateFlow<List<AppService>> = _recentApps.asStateFlow()

    // App drawer custom service categories
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // --- Setters / Actions ---

    fun setAppFlowState(state: String) {
        _currentAppFlowState.value = state
    }

    fun setActiveBottomTab(tab: String) {
        _activeBottomTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setWallpaper(index: Int) {
        _selectedWallpaperIndex.value = index
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    // --- Tab System Operations ---

    fun openServiceInTab(service: AppService, isIncognito: Boolean = false) {
        val newTab = TabInstance(
            name = service.name,
            url = service.url,
            isIncognito = isIncognito
        )
        val list = _tabs.value.toMutableList()
        list.add(newTab)
        _tabs.value = list
        _activeTabId.value = newTab.id

        // Record in recent apps list
        addToRecentApps(service)

        // Force transition to browser view
        _activeBottomTab.value = "browser"
    }

    fun openUrlInTab(url: String, name: String = "Web Browse", isIncognito: Boolean = false) {
        val processedUrl = if (url.startsWith("http://") || url.startsWith("https://")) {
            url
        } else {
            "https://www.google.com/search?q=$url"
        }
        val newTab = TabInstance(
            name = name,
            url = processedUrl,
            isIncognito = isIncognito
        )
        val list = _tabs.value.toMutableList()
        list.add(newTab)
        _tabs.value = list
        _activeTabId.value = newTab.id
        _activeBottomTab.value = "browser"
    }

    fun closeTab(tabId: String) {
        val list = _tabs.value.toMutableList()
        if (list.size <= 1) {
            // Keep at least one hub or Google page
            val defaultTab = TabInstance(name = "Google Search", url = "https://www.google.com")
            _tabs.value = listOf(defaultTab)
            _activeTabId.value = defaultTab.id
            return
        }

        val indexToClose = list.indexOfFirst { it.id == tabId }
        list.removeAt(indexToClose)
        _tabs.value = list

        if (_activeTabId.value == tabId) {
            // Switch active tab to a neighbor if possible
            val nextActiveIndex = if (indexToClose < list.size) indexToClose else list.size - 1
            _activeTabId.value = list[nextActiveIndex].id
        }
    }

    fun selectTab(tabId: String) {
        _activeTabId.value = tabId
        _activeBottomTab.value = "browser"
    }

    fun updateTabState(tabId: String, update: (TabInstance) -> TabInstance) {
        _tabs.value = _tabs.value.map { tab ->
            if (tab.id == tabId) {
                update(tab)
            } else {
                tab
            }
        }
    }

    private fun addToRecentApps(service: AppService) {
        val list = _recentApps.value.toMutableList()
        list.removeAll { it.id == service.id }
        list.add(0, service)
        if (list.size > 5) {
            list.removeAt(list.size - 1)
        }
        _recentApps.value = list
    }

    // --- Bookmarks, History & Notes Logic ---

    fun toggleBookmark(title: String, url: String) {
        viewModelScope.launch {
            if (repository.isBookmarked(url)) {
                repository.deleteBookmarkByUrl(url)
            } else {
                repository.insertBookmark(Bookmark(title = title, url = url))
            }
        }
    }

    fun addHistory(title: String, url: String) {
        if (url.contains("about:blank") || url.isEmpty()) return
        viewModelScope.launch {
            repository.insertHistory(HistoryItem(title = title, url = url))
        }
    }

    fun deleteHistoryId(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryById(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun saveNote(id: Long = 0, title: String, content: String) {
        viewModelScope.launch {
            repository.insertNote(QuickNote(id = id, title = title, content = content))
        }
    }

    fun deleteNote(note: QuickNote) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    // --- AI Assistant Logic ---

    fun sendAiPrompt(prompt: String) {
        if (prompt.isBlank()) return

        val userMsg = ChatMessage(sender = "user", text = prompt)
        _chatMessages.value = _chatMessages.value + userMsg
        _isAiLoading.value = true

        viewModelScope.launch {
            val systemInstruction = """
                You are AllApps Hub AI Assistant contextually integrated into an ultra-modern space workspace.
                The app provides access to Google Search, YouTube, Gmail, Maps, Drive, Docs, Sheets, Slides, Photos, Calendar, Translate, Keep, Meet, Classroom and more in a futuristic glassmorphic single app container.
                Answer helper questions concisely, explain how users can access services securely, provide helpful summaries, or perform quick utility requests.
                Advise user to click in browser settings or other custom modules that are easy to access.
                Always be highly helpful, cybertronic and futuristic. Keep explanations conversational.
            """.trimIndent()

            val response = GeminiClient.generateAIResponse(prompt, systemInstruction)
            val aiMsg = ChatMessage(sender = "ai", text = response)
            _chatMessages.value = _chatMessages.value + aiMsg
            _isAiLoading.value = false
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage(sender = "ai", text = "Dialogue cache wiped clean. I am ready for new cybernetic prompts! 🌌")
        )
    }
}
