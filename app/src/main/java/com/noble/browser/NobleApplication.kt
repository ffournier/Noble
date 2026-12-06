package com.noble.browser

import android.app.Application
import com.noble.browser.engine.NobleNativeBridge

class NobleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize native JNI library early so engine metadata is ready
        NobleNativeBridge.isLibraryLoaded
    }
}
