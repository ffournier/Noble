package com.noble.browser.ui

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import com.noble.browser.data.NobleRepository
import com.noble.browser.engine.NobleNativeBridge
import com.noble.browser.engine.NobleWebViewPool
import com.noble.browser.model.BookmarkItem
import com.noble.browser.model.BrowserSettings
import com.noble.browser.model.BrowserSpace
import com.noble.browser.model.BrowserTab
import com.noble.browser.model.HistoryItem
import com.noble.browser.model.SearchEngine
import com.noble.browser.model.ShieldsConfig
import com.noble.browser.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.net.URLEncoder
import java.util.UUID

data class NobleUiState(
    val tabs: List<BrowserTab> = emptyList(),
    val activeTabId: Long = 1L,
    val activeSpace: BrowserSpace = BrowserSpace.PERSONAL,
    val settings: BrowserSettings = BrowserSettings(),
    val bookmarks: List<BookmarkItem> = emptyList(),
    val history: List<HistoryItem> = emptyList(),
    val totalBlockedLifetime: Long = 0L,
    val showTabSwitcher: Boolean = false,
    val showShieldsSheet: Boolean = false,
    val showMenuSheet: Boolean = false,
    val showBookmarksSheet: Boolean = false,
    val showHistorySheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showFindInPage: Boolean = false,
    val findQuery: String = "",
) {
    val activeTab: BrowserTab
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
}

class NobleBrowserViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = NobleRepository(application)
    val webViewPool = NobleWebViewPool(application)

    private var nextTabId = 2L
    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<NobleUiState> = _uiState.asStateFlow()

    val webCallbacks = object : NobleWebViewPool.Callbacks {
        override fun onPageStarted(tabId: Long, url: String) {
            updateTab(tabId) {
                it.copy(
                    url = url,
                    isLoading = true,
                    progress = 10,
                    isSecure = url.startsWith("https://"),
                    blockedDomains = emptyList(),
                )
            }
        }

        override fun onPageFinished(
            tabId: Long,
            url: String,
            title: String,
            canGoBack: Boolean,
            canGoForward: Boolean,
        ) {
            val tab = _uiState.value.tabs.firstOrNull { it.id == tabId }
            val blocked = if (NobleNativeBridge.isLibraryLoaded) {
                NobleNativeBridge.nativeGetTabBlockedCount(tabId)
            } else {
                tab?.blockedCount ?: 0L
            }
            updateTab(tabId) {
                it.copy(
                    url = url,
                    title = title,
                    isLoading = false,
                    progress = 100,
                    canGoBack = canGoBack,
                    canGoForward = canGoForward,
                    isSecure = url.startsWith("https://"),
                    blockedCount = blocked,
                )
            }
            if (tab != null && !tab.isPrivate && url.isNotBlank()) {
                recordHistory(title, url)
            }
        }

        override fun onProgressChanged(tabId: Long, progress: Int) {
            updateTab(tabId) {
                it.copy(progress = progress, isLoading = progress < 100)
            }
        }

        override fun onTitleChanged(tabId: Long, title: String) {
            updateTab(tabId) { it.copy(title = title) }
        }

        override fun onRequestBlocked(tabId: Long, blockedDomain: String) {
            val total = repository.incrementTotalBlockedLifetime(1L)
            _uiState.update { state ->
                state.copy(
                    totalBlockedLifetime = total,
                    tabs = state.tabs.map { t ->
                        if (t.id == tabId) {
                            val updatedDomains = if (blockedDomain.isNotBlank() && !t.blockedDomains.contains(blockedDomain)) {
                                (t.blockedDomains + blockedDomain).takeLast(20)
                            } else {
                                t.blockedDomains
                            }
                            t.copy(
                                blockedCount = t.blockedCount + 1L,
                                blockedDomains = updatedDomains,
                            )
                        } else {
                            t
                        }
                    },
                )
            }
        }
    }

    private fun createInitialState(): NobleUiState {
        val settings = repository.loadSettings()
        val initialTab = createTabModel(id = 1L, isPrivate = false, settings = settings)
        return NobleUiState(
            tabs = listOf(initialTab),
            activeTabId = initialTab.id,
            settings = settings,
            bookmarks = repository.loadBookmarks(),
            history = repository.loadHistory(),
            totalBlockedLifetime = repository.loadTotalBlockedLifetime(),
        )
    }

    private fun createTabModel(
        id: Long,
        isPrivate: Boolean,
        settings: BrowserSettings,
        space: BrowserSpace = BrowserSpace.PERSONAL,
    ): BrowserTab {
        if (NobleNativeBridge.isLibraryLoaded) {
            NobleNativeBridge.nativeCreateTab(id)
            NobleNativeBridge.nativeSetShields(
                tabId = id,
                enabled = settings.defaultShieldsEnabled,
                blockTrackers = settings.defaultBlockTrackers,
                upgradeHttps = settings.defaultUpgradeHttps,
                blockScripts = false,
                blockFingerprinting = settings.defaultBlockFingerprinting,
            )
        }
        return BrowserTab(
            id = id,
            title = if (isPrivate) "Private Tab" else "New Tab",
            space = space,
            isPrivate = isPrivate,
            shields = ShieldsConfig(
                enabled = settings.defaultShieldsEnabled,
                blockTrackersAndAds = settings.defaultBlockTrackers,
                upgradeToHttps = settings.defaultUpgradeHttps,
                blockScripts = false,
                blockFingerprinting = settings.defaultBlockFingerprinting,
            ),
        )
    }

    fun navigateToInput(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return
        val resolvedUrl = resolveInputToUrl(trimmed, _uiState.value.settings.searchEngine)
        val tabId = _uiState.value.activeTabId
        if (NobleNativeBridge.isLibraryLoaded) {
            NobleNativeBridge.nativeResetTabBlockedCount(tabId)
        }
        updateTab(tabId) {
            it.copy(
                url = resolvedUrl,
                title = resolvedUrl,
                isLoading = true,
                progress = 5,
                blockedCount = 0L,
                blockedDomains = emptyList(),
            )
        }
        webViewPool.loadUrl(tabId, resolvedUrl)
    }

    private fun resolveInputToUrl(input: String, engine: SearchEngine): String {
        if (input.startsWith("http://") || input.startsWith("https://")) {
            return input
        }
        val looksLikeDomain = !input.contains(" ") &&
            (Patterns.WEB_URL.matcher(input).matches() || input.contains("."))
        return if (looksLikeDomain) {
            "https://$input"
        } else {
            val encoded = URLEncoder.encode(input, "UTF-8")
            engine.searchUrlTemplate.replace("%s", encoded)
        }
    }

    fun goBack() = webViewPool.goBack(_uiState.value.activeTabId)
    fun goForward() = webViewPool.goForward(_uiState.value.activeTabId)
    fun reloadOrStop() {
        val tab = _uiState.value.activeTab
        if (tab.isLoading) {
            webViewPool.stopLoading(tab.id)
            updateTab(tab.id) { it.copy(isLoading = false) }
        } else {
            webViewPool.reload(tab.id)
        }
    }

    fun openNewTab(isPrivate: Boolean = false, initialUrl: String = "") {
        val newId = nextTabId++
        val newTab = createTabModel(newId, isPrivate, _uiState.value.settings, _uiState.value.activeSpace).let {
            if (initialUrl.isNotBlank()) it.copy(url = initialUrl, title = initialUrl) else it
        }
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs + newTab,
                activeTabId = newId,
                showTabSwitcher = false,
                showMenuSheet = false,
            )
        }
        if (initialUrl.isNotBlank()) {
            webViewPool.loadUrl(newId, initialUrl)
        }
    }

    fun selectTab(tabId: Long) {
        val target = _uiState.value.tabs.firstOrNull { it.id == tabId }
        _uiState.update {
            it.copy(
                activeTabId = tabId,
                activeSpace = target?.space ?: it.activeSpace,
                showTabSwitcher = false,
            )
        }
    }

    fun selectSpace(space: BrowserSpace) {
        _uiState.update { state ->
            val spaceTabs = state.tabs.filter { it.space == space }
            if (spaceTabs.isEmpty()) {
                val newId = nextTabId++
                val newTab = createTabModel(newId, false, state.settings, space)
                state.copy(
                    activeSpace = space,
                    tabs = state.tabs + newTab,
                    activeTabId = newId,
                )
            } else {
                val activeInSpace = spaceTabs.firstOrNull { it.id == state.activeTabId } ?: spaceTabs.first()
                state.copy(activeSpace = space, activeTabId = activeInSpace.id)
            }
        }
    }

    fun togglePinTab(tabId: Long) {
        updateTab(tabId) { it.copy(isPinned = !it.isPinned) }
    }

    fun switchAdjacentTab(delta: Int) {
        val state = _uiState.value
        val spaceTabs = state.tabs.filter { it.space == state.activeSpace }
        if (spaceTabs.size <= 1) return
        val idx = spaceTabs.indexOfFirst { it.id == state.activeTabId }
        if (idx < 0) return
        val nextIdx = (idx + delta + spaceTabs.size) % spaceTabs.size
        selectTab(spaceTabs[nextIdx].id)
    }

    fun toggleShieldsMaster() {
        updateActiveTabShields { it.copy(enabled = !it.enabled) }
    }

    fun closeTab(tabId: Long) {
        webViewPool.destroyTab(tabId)
        if (NobleNativeBridge.isLibraryLoaded) {
            NobleNativeBridge.nativeDestroyTab(tabId)
        }
        _uiState.update { state ->
            val remaining = state.tabs.filterNot { it.id == tabId }
            if (remaining.isEmpty()) {
                val freshId = nextTabId++
                val freshTab = createTabModel(freshId, false, state.settings)
                state.copy(tabs = listOf(freshTab), activeTabId = freshId)
            } else {
                val newActive = if (state.activeTabId == tabId) remaining.last().id else state.activeTabId
                state.copy(tabs = remaining, activeTabId = newActive)
            }
        }
    }

    fun closeAllTabs() {
        _uiState.value.tabs.forEach { tab ->
            webViewPool.destroyTab(tab.id)
            if (NobleNativeBridge.isLibraryLoaded) {
                NobleNativeBridge.nativeDestroyTab(tab.id)
            }
        }
        val freshId = nextTabId++
        val freshTab = createTabModel(freshId, false, _uiState.value.settings)
        _uiState.update { it.copy(tabs = listOf(freshTab), activeTabId = freshId, showTabSwitcher = false) }
    }

    fun updateActiveTabShields(transform: (ShieldsConfig) -> ShieldsConfig) {
        val tab = _uiState.value.activeTab
        val updatedShields = transform(tab.shields)
        updateTab(tab.id) { it.copy(shields = updatedShields) }
        if (NobleNativeBridge.isLibraryLoaded) {
            NobleNativeBridge.nativeSetShields(
                tabId = tab.id,
                enabled = updatedShields.enabled,
                blockTrackers = updatedShields.blockTrackersAndAds,
                upgradeHttps = updatedShields.upgradeToHttps,
                blockScripts = updatedShields.blockScripts,
                blockFingerprinting = updatedShields.blockFingerprinting,
            )
        }
        if (!tab.isNewTab) {
            webViewPool.reload(tab.id)
        }
    }

    fun toggleBookmarkForActiveTab() {
        val tab = _uiState.value.activeTab
        if (tab.isNewTab) return
        val existing = _uiState.value.bookmarks.firstOrNull { it.url == tab.url }
        val updated = if (existing != null) {
            _uiState.value.bookmarks.filterNot { it.id == existing.id }
        } else {
            listOf(
                BookmarkItem(
                    id = UUID.randomUUID().toString(),
                    title = tab.title.ifBlank { tab.url },
                    url = tab.url,
                ),
            ) + _uiState.value.bookmarks
        }
        repository.saveBookmarks(updated)
        _uiState.update { it.copy(bookmarks = updated) }
    }

    fun removeBookmark(id: String) {
        val updated = _uiState.value.bookmarks.filterNot { it.id == id }
        repository.saveBookmarks(updated)
        _uiState.update { it.copy(bookmarks = updated) }
    }

    fun isCurrentUrlBookmarked(): Boolean {
        val url = _uiState.value.activeTab.url
        return url.isNotBlank() && _uiState.value.bookmarks.any { it.url == url }
    }

    private fun recordHistory(title: String, url: String) {
        val current = _uiState.value.history
        if (current.firstOrNull()?.url == url) return
        val updated = listOf(
            HistoryItem(
                id = UUID.randomUUID().toString(),
                title = title,
                url = url,
            ),
        ) + current.take(199)
        repository.saveHistory(updated)
        _uiState.update { it.copy(history = updated) }
    }

    fun clearHistory() {
        repository.saveHistory(emptyList())
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun updateSettings(transform: (BrowserSettings) -> BrowserSettings) {
        val updated = transform(_uiState.value.settings)
        repository.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun setShowTabSwitcher(show: Boolean) = _uiState.update { it.copy(showTabSwitcher = show, showMenuSheet = false) }
    fun setShowShieldsSheet(show: Boolean) = _uiState.update { it.copy(showShieldsSheet = show, showMenuSheet = false) }
    fun setShowMenuSheet(show: Boolean) = _uiState.update { it.copy(showMenuSheet = show) }
    fun setShowBookmarksSheet(show: Boolean) = _uiState.update { it.copy(showBookmarksSheet = show, showMenuSheet = false) }
    fun setShowHistorySheet(show: Boolean) = _uiState.update { it.copy(showHistorySheet = show, showMenuSheet = false) }
    fun setShowSettingsSheet(show: Boolean) = _uiState.update { it.copy(showSettingsSheet = show, showMenuSheet = false) }

    fun setFindInPage(show: Boolean) {
        if (!show) {
            webViewPool.clearMatches(_uiState.value.activeTabId)
        }
        _uiState.update { it.copy(showFindInPage = show, findQuery = if (show) it.findQuery else "", showMenuSheet = false) }
    }

    fun updateFindQuery(query: String) {
        _uiState.update { it.copy(findQuery = query) }
        webViewPool.findAllAsync(_uiState.value.activeTabId, query)
    }

    fun findNext(forward: Boolean) {
        webViewPool.findNext(_uiState.value.activeTabId, forward)
    }

    private fun updateTab(tabId: Long, transform: (BrowserTab) -> BrowserTab) {
        _uiState.update { state ->
            state.copy(tabs = state.tabs.map { if (it.id == tabId) transform(it) else it })
        }
    }

    override fun onCleared() {
        webViewPool.destroyAll()
        super.onCleared()
    }
}
