package com.noble.browser.engine

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.noble.browser.model.BrowserTab
import java.io.ByteArrayInputStream

class NobleWebViewPool(private val context: Context) {
    private val views = mutableMapOf<Long, WebView>()

    interface Callbacks {
        fun onPageStarted(tabId: Long, url: String)
        fun onPageFinished(tabId: Long, url: String, title: String, canGoBack: Boolean, canGoForward: Boolean)
        fun onProgressChanged(tabId: Long, progress: Int)
        fun onTitleChanged(tabId: Long, title: String)
        fun onRequestBlocked(tabId: Long, blockedDomain: String)
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun getOrCreate(
        tab: BrowserTab,
        desktopMode: Boolean,
        callbacks: Callbacks,
    ): WebView {
        views[tab.id]?.let { existing ->
            applyTabSettings(existing, tab, desktopMode)
            return existing
        }

        val webView = WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )

            if (tab.isPrivate) {
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    callbacks.onProgressChanged(tab.id, newProgress)
                }

                override fun onReceivedTitle(view: WebView?, title: String?) {
                    if (!title.isNullOrBlank()) {
                        callbacks.onTitleChanged(tab.id, title)
                    }
                }
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                ): Boolean {
                    val reqUrl = request?.url?.toString() ?: return false
                    if (reqUrl.startsWith("http://") && NobleNativeBridge.isLibraryLoaded) {
                        val upgraded = NobleNativeBridge.nativeMaybeUpgradeHttps(tab.id, reqUrl)
                        if (upgraded != reqUrl) {
                            view?.loadUrl(upgraded)
                            return true
                        }
                    }
                    return false
                }

                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?,
                ): WebResourceResponse? {
                    val reqUrl = request?.url?.toString() ?: return null
                    if (NobleNativeBridge.isLibraryLoaded) {
                        val pageHost = runCatching { Uri.parse(tab.url).host.orEmpty() }.getOrDefault("")
                        if (NobleNativeBridge.nativeShouldBlockRequest(tab.id, reqUrl, pageHost)) {
                            val blockedHost = runCatching { Uri.parse(reqUrl).host.orEmpty() }.getOrDefault(reqUrl)
                            callbacks.onRequestBlocked(tab.id, blockedHost)
                            return WebResourceResponse(
                                "text/plain",
                                "utf-8",
                                ByteArrayInputStream(ByteArray(0)),
                            )
                        }
                    }
                    return super.shouldInterceptRequest(view, request)
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    if (!url.isNullOrBlank()) {
                        callbacks.onPageStarted(tab.id, url)
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    val resolvedUrl = url.orEmpty()
                    val resolvedTitle = view?.title?.takeIf { it.isNotBlank() } ?: resolvedUrl
                    if (NobleNativeBridge.isLibraryLoaded) {
                        NobleNativeBridge.nativeOnNavigationCommitted(tab.id, resolvedUrl, resolvedTitle)
                    }
                    callbacks.onPageFinished(
                        tabId = tab.id,
                        url = resolvedUrl,
                        title = resolvedTitle,
                        canGoBack = view?.canGoBack() == true,
                        canGoForward = view?.canGoForward() == true,
                    )
                }
            }
        }

        applyTabSettings(webView, tab, desktopMode)
        views[tab.id] = webView
        return webView
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun applyTabSettings(webView: WebView, tab: BrowserTab, desktopMode: Boolean) {
        webView.settings.apply {
            javaScriptEnabled = !(tab.shields.enabled && tab.shields.blockScripts)
            domStorageEnabled = !tab.isPrivate
            databaseEnabled = !tab.isPrivate
            builtInZoomControls = true
            displayZoomControls = false
            useWideViewPort = true
            loadWithOverviewMode = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            cacheMode = if (tab.isPrivate) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
            userAgentString = if (desktopMode) {
                "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Noble/1.0 Safari/537.36"
            } else {
                WebSettings.getDefaultUserAgent(context) + " Noble/1.0"
            }
        }
    }

    fun loadUrl(tabId: Long, url: String) {
        val target = if (NobleNativeBridge.isLibraryLoaded) {
            NobleNativeBridge.nativeMaybeUpgradeHttps(tabId, url)
        } else {
            url
        }
        views[tabId]?.loadUrl(target)
    }

    fun goBack(tabId: Long) {
        views[tabId]?.takeIf { it.canGoBack() }?.goBack()
    }

    fun goForward(tabId: Long) {
        views[tabId]?.takeIf { it.canGoForward() }?.goForward()
    }

    fun reload(tabId: Long) {
        views[tabId]?.reload()
    }

    fun stopLoading(tabId: Long) {
        views[tabId]?.stopLoading()
    }

    fun findAllAsync(tabId: Long, query: String) {
        views[tabId]?.findAllAsync(query)
    }

    fun findNext(tabId: Long, forward: Boolean) {
        views[tabId]?.findNext(forward)
    }

    fun clearMatches(tabId: Long) {
        views[tabId]?.clearMatches()
    }

    fun destroyTab(tabId: Long) {
        views.remove(tabId)?.apply {
            stopLoading()
            clearHistory()
            destroy()
        }
    }

    fun destroyAll() {
        views.keys.toList().forEach { destroyTab(it) }
    }
}

@Composable
fun NobleWebViewSurface(
    tab: BrowserTab,
    pool: NobleWebViewPool,
    desktopMode: Boolean,
    callbacks: NobleWebViewPool.Callbacks,
    modifier: Modifier = Modifier,
) {
    val webView = remember(tab.id) {
        pool.getOrCreate(tab, desktopMode, callbacks)
    }

    AndroidView(
        factory = {
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView
        },
        update = { view ->
            pool.getOrCreate(tab, desktopMode, callbacks)
            if (tab.url.isNotBlank() && view.url.isNullOrBlank()) {
                pool.loadUrl(tab.id, tab.url)
            }
        },
        modifier = modifier,
    )
}
