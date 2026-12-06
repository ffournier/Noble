package com.noble.browser.data

import android.content.Context
import com.noble.browser.model.BookmarkItem
import com.noble.browser.model.BrowserSettings
import com.noble.browser.model.HistoryItem
import com.noble.browser.model.SearchEngine
import com.noble.browser.model.ThemeMode
import org.json.JSONArray
import org.json.JSONObject

class NobleRepository(context: Context) {
    private val prefs = context.getSharedPreferences("noble_browser_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): BrowserSettings {
        val searchName = prefs.getString("search_engine", SearchEngine.BRAVE.name) ?: SearchEngine.BRAVE.name
        val themeName = prefs.getString("theme_mode", ThemeMode.DARK.name) ?: ThemeMode.DARK.name
        return BrowserSettings(
            searchEngine = runCatching { SearchEngine.valueOf(searchName) }.getOrDefault(SearchEngine.BRAVE),
            bottomToolbar = prefs.getBoolean("bottom_toolbar", true),
            themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.DARK),
            defaultShieldsEnabled = prefs.getBoolean("shields_enabled", true),
            defaultBlockTrackers = prefs.getBoolean("shields_trackers", true),
            defaultUpgradeHttps = prefs.getBoolean("shields_https", true),
            defaultBlockFingerprinting = prefs.getBoolean("shields_fp", true),
            desktopMode = prefs.getBoolean("desktop_mode", false),
        )
    }

    fun saveSettings(settings: BrowserSettings) {
        prefs.edit()
            .putString("search_engine", settings.searchEngine.name)
            .putBoolean("bottom_toolbar", settings.bottomToolbar)
            .putString("theme_mode", settings.themeMode.name)
            .putBoolean("shields_enabled", settings.defaultShieldsEnabled)
            .putBoolean("shields_trackers", settings.defaultBlockTrackers)
            .putBoolean("shields_https", settings.defaultUpgradeHttps)
            .putBoolean("shields_fp", settings.defaultBlockFingerprinting)
            .putBoolean("desktop_mode", settings.desktopMode)
            .apply()
    }

    fun loadTotalBlockedLifetime(): Long = prefs.getLong("total_blocked_lifetime", 0L)

    fun incrementTotalBlockedLifetime(delta: Long = 1L): Long {
        val updated = loadTotalBlockedLifetime() + delta
        prefs.edit().putLong("total_blocked_lifetime", updated).apply()
        return updated
    }

    fun loadBookmarks(): List<BookmarkItem> {
        val raw = prefs.getString("bookmarks_json", null)
        if (raw.isNullOrBlank()) {
            return defaultBookmarks()
        }
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        BookmarkItem(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            url = obj.getString("url"),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        ),
                    )
                }
            }
        }.getOrElse { defaultBookmarks() }
    }

    fun saveBookmarks(items: List<BookmarkItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("url", item.url)
                    put("createdAt", item.createdAt)
                },
            )
        }
        prefs.edit().putString("bookmarks_json", arr.toString()).apply()
    }

    fun loadHistory(): List<HistoryItem> {
        val raw = prefs.getString("history_json", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        HistoryItem(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            url = obj.getString("url"),
                            visitedAt = obj.optLong("visitedAt", System.currentTimeMillis()),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveHistory(items: List<HistoryItem>) {
        val arr = JSONArray()
        items.take(200).forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("url", item.url)
                    put("visitedAt", item.visitedAt)
                },
            )
        }
        prefs.edit().putString("history_json", arr.toString()).apply()
    }

    private fun defaultBookmarks(): List<BookmarkItem> = listOf(
        BookmarkItem("bm-ladybird", "Ladybird", "https://ladybird.org"),
        BookmarkItem("bm-brave-search", "Brave Search", "https://search.brave.com"),
        BookmarkItem("bm-wiki", "Wikipedia", "https://en.wikipedia.org"),
        BookmarkItem("bm-github", "GitHub", "https://github.com"),
        BookmarkItem("bm-ddg", "DuckDuckGo", "https://duckduckgo.com"),
        BookmarkItem("bm-mdn", "MDN Web Docs", "https://developer.mozilla.org"),
    )
}
