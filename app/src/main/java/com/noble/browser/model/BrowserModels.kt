package com.noble.browser.model

data class ShieldsConfig(
    val enabled: Boolean = true,
    val blockTrackersAndAds: Boolean = true,
    val upgradeToHttps: Boolean = true,
    val blockScripts: Boolean = false,
    val blockFingerprinting: Boolean = true,
)

enum class BrowserSpace(val displayName: String) {
    PERSONAL("Personal"),
    WORK("Work"),
    FOCUS("Focus"),
}

data class BrowserTab(
    val id: Long,
    val title: String = "New Tab",
    val url: String = "",
    val space: BrowserSpace = BrowserSpace.PERSONAL,
    val isPinned: Boolean = false,
    val isPrivate: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isSecure: Boolean = false,
    val blockedCount: Long = 0,
    val blockedDomains: List<String> = emptyList(),
    val shields: ShieldsConfig = ShieldsConfig(),
) {
    val isNewTab: Boolean get() = url.isBlank()
}

data class BookmarkItem(
    val id: String,
    val title: String,
    val url: String,
    val createdAt: Long = System.currentTimeMillis(),
)

data class HistoryItem(
    val id: String,
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis(),
)

enum class SearchEngine(val displayName: String, val searchUrlTemplate: String) {
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=%s"),
    BRAVE("Brave Search", "https://search.brave.com/search?q=%s"),
    STARTPAGE("Startpage", "https://www.startpage.com/sp/search?query=%s"),
    GOOGLE("Google", "https://www.google.com/search?q=%s"),
    QWANT("Qwant", "https://www.qwant.com/?q=%s"),
}

enum class ThemeMode(val displayName: String) {
    SYSTEM("System Default"),
    DARK("Dark Navy"),
    LIGHT("Light Crisp"),
}

data class BrowserSettings(
    val searchEngine: SearchEngine = SearchEngine.BRAVE,
    val bottomToolbar: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val defaultShieldsEnabled: Boolean = true,
    val defaultBlockTrackers: Boolean = true,
    val defaultUpgradeHttps: Boolean = true,
    val defaultBlockFingerprinting: Boolean = true,
    val desktopMode: Boolean = false,
)
