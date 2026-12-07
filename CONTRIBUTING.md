# Contributing to Noble Browser

Thank you for helping build **Noble Browser** — *"A fresh engine for a quieter web."*

Noble separates its **Kotlin + Jetpack Compose UI** from its **C++20 JNI engine core (`libnoble_engine.so`)** so you can contribute to whichever stack you know best without getting blocked by the other.

> [!NOTE]
> Because **Ladybird** is currently in **alpha**, bug reports, rendering feedback, feature suggestions, and pull requests across both layers are warmly welcomed.

---

## Pick Your Stack

### Track A: UI & Product Contributors (Kotlin + Jetpack Compose)
*Ideal if you want to build and run Noble in **Android Studio in under 5 minutes** without touching Ladybird cross-compilation.*

1. **Prerequisites:**
   - Android Studio (or Android SDK Platform **35** + Build-Tools **35.0.0**)
   - Android NDK **`27.0.12077973`** & CMake **`3.22.1`** (installed automatically via Android Studio SDK Manager)
   - JDK **17+**
2. **Clone & Run (Bridge Mode — Default):**
   ```bash
   git clone https://github.com/harvatechs/Noble.git
   cd Noble
   gradle assembleDebug
   ```
   Bridge Mode (`NOBLE_USE_LADYBIRD=OFF`) compiles `libnoble_engine.so` automatically in ~20 seconds and lets you iterate on:
   - `app/src/main/java/com/noble/browser/ui/components/` (Home, Gesture Dock, Spaces & Tabs, Shields, Settings)
   - `app/src/main/java/com/noble/browser/ui/theme/` (Obsidian Dark & Zen Light tokens)
   - `app/src/main/java/com/noble/browser/ui/icons/` (2dp-stroke Lucide vector icons)
   - `app/src/main/java/com/noble/browser/data/` (Local persistence, bookmarks, history, search presets)

---

### Track B: Engine & Native Contributors (C++20, JNI, NDK, Ladybird)
*Ideal if you want to work on content blocking, JNI bindings, or `LibWeb` / `LibWebView` integration.*

1. **Native Core Files (`app/src/main/cpp/`):**
   - `CMakeLists.txt` — Configures `libnoble_engine.so` (`NOBLE_USE_LADYBIRD=OFF|ON`)
   - `NobleEngineBridge.h` / `.cpp` — Tab registry, domain/path tracker filter engine, HTTPS upgrade logic
   - `noble_jni.cpp` — Strict JNI boundary exported to `NobleNativeBridge.kt`
2. **Ladybird Native Mode (`NOBLE_USE_LADYBIRD=ON`):**
   - Requires cross-compiled Ladybird static libraries (`AK`, `LibCore`, `LibGfx`, `LibURL`, `LibRequests`, `LibWeb`, `LibWebView`).
   - See [docs/BUILDING_LADYBIRD.md](docs/BUILDING_LADYBIRD.md) for the full NDK + `vcpkg` + Rust cross-compilation workflow.

---

## Find Something to Work On

- Browse [`good first issue`](https://github.com/harvatechs/Noble/labels/good%20first%20issue) for self-contained starter tasks across Kotlin and C++.
- Join [GitHub Discussions](https://github.com/harvatechs/Noble/discussions) to propose engine RFCs or share custom Space / theme ideas.

---

## Pull Request Checklist

1. Branch from `main` using a clear prefix (`feat/`, `fix/`, `docs/`, `test/`).
2. Verify `gradle assembleDebug` builds cleanly with zero errors.
3. If modifying UI, test both **Obsidian Dark** and **Zen Light** themes.
4. All contributions are licensed under the **Mozilla Public License Version 2.0 (MPL-2.0)**.
