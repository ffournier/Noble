#include <jni.h>
#include <string>
#include "NobleEngineBridge.h"

namespace {

std::string jstring_to_std(JNIEnv* env, jstring jstr) {
    if (!jstr) return {};
    const char* chars = env->GetStringUTFChars(jstr, nullptr);
    if (!chars) return {};
    std::string out(chars);
    env->ReleaseStringUTFChars(jstr, chars);
    return out;
}

} // namespace

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_noble_browser_engine_NobleNativeBridge_nativeIsLadybirdLinked(JNIEnv*, jobject) {
    return noble::NobleEngineBridge::instance().info().ladybird_linked ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jstring JNICALL
Java_com_noble_browser_engine_NobleNativeBridge_nativeGetEngineName(JNIEnv* env, jobject) {
    auto info = noble::NobleEngineBridge::instance().info();
    return env->NewStringUTF(info.engine_name.c_str());
}

JNIEXPORT jstring JNICALL
Java_com_noble_browser_engine_NobleNativeBridge_nativeGetEngineVersion(JNIEnv* env, jobject) {
    auto info = noble::NobleEngineBridge::instance().info();
    return env->NewStringUTF(info.engine_version.c_str());
}

JNIEXPORT jlong JNICALL
Java_com_noble_browser_engine_NobleNativeBridge_nativeCreateTab(JNIEnv*, jobject, jlong tabId) {
    return static_cast<jlong>(noble::NobleEngineBridge::instance().create_tab(static_cast<int64_t>(tabId)));
}

JNIEXPORT void JNICALL
Java_com_noble_browser_engine_NobleNativeBridge_nativeDestroyTab(JNIEnv*, jobject, jlong tabId) {
    noble::NobleEngineBridge::instance().destroy_tab(static_cast<int64_t>(tabId));
}

JNIEXPORT void JNICALL
Java_com_noble_browser_engine_NobleNativeBridge_nativeSetShields(
    JNIEnv*,
    jobject,
    jlong tabId,
    jboolean enabled,
    jboolean blockTrackers,
    jboolean upgradeHttps,
    jboolean blockScripts,
    jboolean blockFingerprinting
) {
    noble::NobleEngineBridge::instance().set_shields(
        static_cast<int64_t>(tabId),
        enabled == JNI_TRUE,
        blockTrackers == JNI_TRUE,
        upgradeHttps == JNI_TRUE,
        blockScripts == JNI_TRUE,
        blockFingerprinting == JNI_TRUE
    );
}

JNIEXPORT jboolean JNICALL
Java_com_noble_browser_engine_NobleNativeBridge_nativeShouldBlockRequest(
    JNIEnv* env,
    jobject,
    jlong tabId,
    jstring requestUrl,
    jstring pageHost
) {
    bool blocked = noble::NobleEngineBridge::instance().should_block_request(
        static_cast<int64_t>(tabId),
        jstring_to_std(env, requestUrl),
        jstring_to_std(env, pageHost)
    );
    return blocked ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jstring JNICALL
Java_com_noble_browser_engine_NobleNativeBridge_nativeMaybeUpgradeHttps(
    JNIEnv* env,
    jobject,
    jlong tabId,
    jstring url
) {
    std::string upgraded = noble::NobleEngineBridge::instance().maybe_upgrade_https(
        static_cast<int64_t>(tabId),
        jstring_to_std(env, url)
    );
    return env->NewStringUTF(upgraded.c_str());
}

JNIEXPORT jlong JNICALL
Java_com_noble_browser_engine_NobleNativeBridge_nativeGetTabBlockedCount(JNIEnv*, jobject, jlong tabId) {
    return static_cast<jlong>(noble::NobleEngineBridge::instance().tab_blocked_count(static_cast<int64_t>(tabId)));
}

JNIEXPORT jlong JNICALL
Java_com_noble_browser_engine_NobleNativeBridge_nativeGetTotalBlockedCount(JNIEnv*, jobject) {
    return static_cast<jlong>(noble::NobleEngineBridge::instance().total_blocked_count());
}

JNIEXPORT void JNICALL
Java_com_noble_browser_engine_NobleNativeBridge_nativeResetTabBlockedCount(JNIEnv*, jobject, jlong tabId) {
    noble::NobleEngineBridge::instance().reset_tab_blocked_count(static_cast<int64_t>(tabId));
}

JNIEXPORT void JNICALL
Java_com_noble_browser_engine_NobleNativeBridge_nativeOnNavigationCommitted(
    JNIEnv* env,
    jobject,
    jlong tabId,
    jstring url,
    jstring title
) {
    noble::NobleEngineBridge::instance().on_navigation_committed(
        static_cast<int64_t>(tabId),
        jstring_to_std(env, url),
        jstring_to_std(env, title)
    );
}

} // extern "C"
