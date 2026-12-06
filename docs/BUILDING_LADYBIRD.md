# Building Noble Browser with Ladybird Engine

> **"A fresh engine for a quieter web."**

## Architecture

Noble Browser decouples its Kotlin + Jetpack Compose Android UI from the rendering engine via a C++ JNI contract (`app/src/main/cpp/noble_jni.cpp`, `NobleEngineBridge.h/.cpp`):

1. **Bridge Mode (Default, `NOBLE_USE_LADYBIRD=OFF`)**:
   - Compiles out-of-the-box with Android NDK (`27.0.12077973`) and CMake `3.22.1`.
   - Runs the C++20 Noble Shields content-blocking and HTTPS-upgrade engine natively in `libnoble_engine.so` while rendering pages via the Android surface.
2. **Ladybird Native Mode (`NOBLE_USE_LADYBIRD=ON`)**:
   - Links `libnoble_engine.so` directly against cross-compiled Ladybird static libraries (`AK`, `LibCore`, `LibGfx`, `LibURL`, `LibRequests`, `LibWeb`, `LibWebView`).

## Building the Debug APK (Bridge Mode)

```powershell
gradle assembleDebug
```

Output APK: `app/build/outputs/apk/debug/app-debug.apk`

## Cross-Compiling Ladybird for Android (`NOBLE_USE_LADYBIRD=ON`)

Because Ladybird uses C++23, Rust, and `vcpkg` ports (Skia, OpenSSL, ICU, curl, harfbuzz, freetype), cross-compiling Ladybird for Android requires:

- CMake 3.30+ & Ninja
- Android NDK r27+ (`ANDROID_NDK_HOME`)
- `vcpkg` with the `arm64-android` triplet
- Rust targets: `rustup target add aarch64-linux-android x86_64-linux-android`

Once Ladybird's static libraries are built into `<LADYBIRD_ANDROID_BUILD>`, pass:

```powershell
gradle assembleDebug `
  -Pnoble.useLadybird=ON `
  "-Pnoble.ladybirdBuildDir=<LADYBIRD_ANDROID_BUILD>"
```
