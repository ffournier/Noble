package com.noble.browser.engine

/**
 * JNI bridge to libnoble_engine.so (C++ native core & Ladybird LibWebView contract).
 */
object NobleNativeBridge {
    val isLibraryLoaded: Boolean

    init {
        isLibraryLoaded = try {
            System.loadLibrary("noble_engine")
            true
        } catch (_: UnsatisfiedLinkError) {
            false
        }
    }

    external fun nativeIsLadybirdLinked(): Boolean
    external fun nativeGetEngineName(): String
    external fun nativeGetEngineVersion(): String
    external fun nativeCreateTab(tabId: Long): Long
    external fun nativeDestroyTab(tabId: Long)
    external fun nativeSetShields(
        tabId: Long,
        enabled: Boolean,
        blockTrackers: Boolean,
        upgradeHttps: Boolean,
        blockScripts: Boolean,
        blockFingerprinting: Boolean,
    )

    external fun nativeShouldBlockRequest(tabId: Long, requestUrl: String, pageHost: String): Boolean
    external fun nativeMaybeUpgradeHttps(tabId: Long, url: String): String
    external fun nativeGetTabBlockedCount(tabId: Long): Long
    external fun nativeGetTotalBlockedCount(): Long
    external fun nativeResetTabBlockedCount(tabId: Long)
    external fun nativeOnNavigationCommitted(tabId: Long, url: String, title: String)
}
