<div align="center">
  <img src="docs/assets/noble-emblem.png" alt="Noble Browser Emblem" width="128" />
  <h1>Noble Browser</h1>
  <p><strong>A fresh engine for a quieter web.</strong></p>
  <p>
    <em>A DeGoogled Android web browser replacing the Chromium engine with the independent <strong>Ladybird</strong> engine.</em>
  </p>

  <p>
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-MPL_2.0-1252B1.svg?style=flat-square" alt="License: MPL 2.0" /></a>
    <img src="https://img.shields.io/badge/Platform-Android_9%2B_(API_28%2B)-1E69D9.svg?style=flat-square" alt="Platform: Android 9+" />
    <img src="https://img.shields.io/badge/Engine-Ladybird_(Alpha)-5C9DFF.svg?style=flat-square" alt="Engine: Ladybird Alpha" />
    <img src="https://img.shields.io/badge/UI-Jetpack_Compose_%2B_C%2B%2B20_JNI-0D0E11.svg?style=flat-square" alt="Kotlin + Jetpack Compose + C++20 JNI" />
  </p>
</div>

---

> [!NOTE]
> **Alpha Status & Community Feedback:** Because the **Ladybird** rendering engine is currently in **alpha**, you may encounter occasional rendering quirks or site-compatibility issues. **Your feedback, bug reports, feature suggestions, and contributions are warmly welcomed!**

---

## Why Noble Browser?

Modern mobile browsers are overwhelmingly built on Chromium's monolithic codebase and Google-tied services. **Noble Browser** takes a clean-slate approach:

- **DeGoogled by Design:** Zero Google Play Services dependencies, zero background telemetry, and zero ad-tech SDKs.
- **Replaced Chromium with Ladybird:** Engineered around a clean C++ JNI contract (`LibWeb` / `LibWebView`) instead of Chromium's `WebContents` stack.
- **Native C++20 Privacy Shields:** Built-in tracker & ad-domain blocking, automatic HTTPS connection upgrades, fingerprinting defense, and per-tab script controls.
- **Calm, Spatial UX:** Inspired by **Apple-Zen** clarity and **Arc-style Spaces**, featuring a floating Gesture Command Dock, Pinned shortcuts, Private Spaces, and high-contrast **Obsidian Dark** & **Zen Light** themes.

---

## Key Features

### Privacy & Engine
- **Native C++20 Filter Engine (`libnoble_engine.so`)**: Intercepts and strips known tracker, analytics, and ad-network requests at the native bridge layer.
- **Automatic HTTPS Upgrade**: Seamlessly upgrades insecure `http://` navigations to `https://` (excluding local network hosts).
- **Private Spaces**: Ephemeral tabs with disabled DOM/database storage, no cache, and zero history persistence.
- **Per-Tab Shields Control**: Toggle Trackers & Ads, HTTPS Upgrade, Fingerprinting Protection, and JavaScript execution per tab.

### Design & Ergonomics
- **Royal Cobalt & Obsidian Palette**: Crafted with Royal Cobalt (`#1252B1`), Signal Azure (`#1E69D9`), Light Sky (`#5C9DFF`), Ice Mist (`#9BC3FF`), Obsidian Canvas (`#0D0E11`), and Pure White (`#FFFFFF`).
- **Arc-Style Spaces & Pinned Tabs**: Separate tabs cleanly across **Personal**, **Work**, and **Focus** spaces with a horizontal Pinned strip.
- **Dual-Theme Precision**: Full **Obsidian Dark** and high-contrast **Zen Light** modes with adaptive system status and navigation bars.
- **Asymmetric Privacy Ring**: Live circular privacy telemetry ring tracking blocked requests, estimated data saved, and time saved.

---

## Intuitive Touch Gestures

| Gesture | Action |
| :--- | :--- |
| **Swipe up on Command Dock** | Open **Arc Spaces & Tabs Drawer** with spring physics |
| **Swipe left / right on Omnibox** | Glide seamlessly to the previous / next tab in the active Space |
| **Swipe from left / right screen edge** | Navigate **Back** / **Forward** with floating directional indicator |
| **Long-press Shields pill** | Quick-toggle **Noble Shields** UP / DOWN for the current tab |
| **Long-press `+` button** | Open a **Private Space** tab immediately |

---

## Architecture

Noble Browser decouples its Jetpack Compose UI from the rendering core via a clean JNI boundary (`app/src/main/cpp/`):

```mermaid
flowchart TB
    UI["Kotlin + Jetpack Compose UI\n(Spaces, Gesture Dock, Shields, Settings)"]
    VM["NobleBrowserViewModel & StateFlow"]
    JNI["NobleNativeBridge (JNI)"]
    CPP["libnoble_engine.so (C++20)"]
    LB["Ladybird Engine\n(LibWeb / LibWebView / RequestServer)\nNOBLE_USE_LADYBIRD=ON"]
    BR["Bridge Mode Surface\nNOBLE_USE_LADYBIRD=OFF"]

    UI --> VM --> JNI --> CPP
    CPP -->|Native Static Link| LB
    CPP -->|Default Fallback| BR
```

- **Bridge Mode (`NOBLE_USE_LADYBIRD=OFF`, default):** Compiles immediately with Android NDK `27.0.12077973` and CMake `3.22.1`, running the native C++20 Shields engine while rendering via the Android surface.
- **Ladybird Native Mode (`NOBLE_USE_LADYBIRD=ON`):** Links directly against cross-compiled Ladybird static libraries (`AK`, `LibCore`, `LibGfx`, `LibURL`, `LibRequests`, `LibWeb`, `LibWebView`). See [docs/BUILDING_LADYBIRD.md](docs/BUILDING_LADYBIRD.md) for cross-compilation instructions.

---

## Project Structure

```text
noble/
├── .github/
│   ├── ISSUE_TEMPLATE/
│   │   ├── bug_report.yml
│   │   └── feature_request.yml
│   └── PULL_REQUEST_TEMPLATE.md
├── docs/
│   ├── assets/
│   │   └── noble-emblem.png
│   └── BUILDING_LADYBIRD.md
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── cpp/
│       │   ├── CMakeLists.txt
│       │   ├── NobleEngineBridge.h / .cpp
│       │   └── noble_jni.cpp
│       ├── java/com/noble/browser/
│       │   ├── data/            # Local repository (bookmarks, history, settings)
│       │   ├── engine/          # JNI bridge & WebView surface host
│       │   ├── model/           # Tab, Space, Shields & Settings models
│       │   └── ui/
│       │       ├── components/  # NewTabPage, ToolbarBar, TabSwitcher, Sheets
│       │       ├── icons/       # 2dp-stroke Lucide vector icons
│       │       └── theme/       # Royal Cobalt & Obsidian color + typography system
│       └── res/                 # Branded adaptive & legacy launcher icons
├── gradle/libs.versions.toml
├── CHANGELOG.md
├── CODE_OF_CONDUCT.md
├── CONTRIBUTING.md
├── LICENSE                      # Mozilla Public License Version 2.0 (MPL-2.0)
├── README.md
└── SECURITY.md
```

---

## Download & Install

<p align="left">
  <a href="https://github.com/harvatechs/Noble/releases/download/v1.0.0-alpha/Noble-Browser-v1.0.0-alpha.apk">
    <img src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" alt="Get it on GitHub" height="60" />
  </a>
  <a href="https://apps.obtainium.im/redirect.html?r=obtainium%3A%2F%2Fapp%2F%257B%2522id%2522%253A%2522com.noble.browser%2522%252C%2522url%2522%253A%2522https%253A%252F%252Fgithub.com%252Fharvatechs%252FNoble%2522%252C%2522author%2522%253A%2522harvatechs%2522%252C%2522name%2522%253A%2522Noble%2520Browser%2522%252C%2522preferredApkIndex%2522%253A0%252C%2522additionalSettings%2522%253A%2522%257B%255C%2522includePrereleases%255C%2522%253Atrue%252C%255C%2522fallbackToOlderReleases%255C%2522%253Atrue%252C%255C%2522filterReleaseNotesByRegEx%255C%2522%253A%255C%2522%255C%2522%252C%255C%2522verifyLatestTag%255C%2522%253Afalse%252C%255C%2522dontSortReleasesList%255C%2522%253Afalse%252C%255C%2522useLatestAssetDateAsReleaseDate%255C%2522%253Afalse%252C%255C%2522trackOnly%255C%2522%253Afalse%252C%255C%2522versionExtractionRegEx%255C%2522%253A%255C%2522%255C%2522%252C%255C%2522matchGroupToUse%255C%2522%253A%255C%2522%255C%2522%252C%255C%2522versionDetection%255C%2522%253Atrue%252C%255C%2522releaseDateAsVersion%255C%2522%253Afalse%252C%255C%2522useVersionCodeAsOSVersion%255C%2522%253Afalse%252C%255C%2522apkFilterRegEx%255C%2522%253A%255C%2522Noble-Browser-.%252A%255C%255C%255C%255C.apk%255C%2522%252C%255C%2522invertAPKFilter%255C%2522%253Afalse%252C%255C%2522autoApkFilterByArch%255C%2522%253Atrue%252C%255C%2522appName%255C%2522%253A%255C%2522%255C%2522%252C%255C%2522shizukuPretendToBeGooglePlay%255C%2522%253Afalse%252C%255C%2522allowInsecure%255C%2522%253Afalse%252C%255C%2522exemptFromBackgroundUpdates%255C%2522%253Afalse%252C%255C%2522skipUpdateNotifications%255C%2522%253Afalse%252C%255C%2522about%255C%2522%253A%255C%2522A%2520fresh%2520engine%2520for%2520a%2520quieter%2520web.%2520DeGoogled%2520Android%2520browser%2520with%2520Ladybird%2520JNI.%255C%2522%257D%2522%257D">
    <img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="60" />
  </a>
</p>

- **Direct APK Download:** [Noble-Browser-v1.0.0-alpha.apk](https://github.com/harvatechs/Noble/releases/download/v1.0.0-alpha/Noble-Browser-v1.0.0-alpha.apk) (or browse [All Releases](https://github.com/harvatechs/Noble/releases)).
- **Obtainium (One-Tap Import):** Tap the **Get it on Obtainium** badge above or import [docs/obtainium/noble-browser.json](docs/obtainium/noble-browser.json) for automatic GitHub release updates.
- **F-Droid & Neo Store:** Inclusion submitted via [`fdroid/fdroiddata!60918`](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/60918). Once merged, Noble Browser will appear automatically in **F-Droid**, **Neo Store**, and **Droid-ify**.

---

## Quick Start (Build from Source)

### Prerequisites
- Android SDK **Platform 35** & Build-Tools **35.0.0**
- Android NDK **`27.0.12077973`** & CMake **`3.22.1`**
- **JDK 17+** and **Gradle 8.13**

### Build Debug APK
```bash
git clone https://github.com/harvatechs/Noble.git
cd Noble
gradle assembleDebug
```
The compiled APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

---

## Feedback, Features & Contributions

Ladybird is evolving rapidly and so is Noble Browser. We welcome:
- **Bug Reports:** Found a crash, layout issue, or broken site? [Open a Bug Report](.github/ISSUE_TEMPLATE/bug_report.yml).
- **Feature Suggestions:** Have an idea for a new gesture, privacy rule, or UI improvement? [Suggest a Feature](.github/ISSUE_TEMPLATE/feature_request.yml).
- **Pull Requests:** Read [CONTRIBUTING.md](CONTRIBUTING.md) to get started.

---

## License

Noble Browser is free and open-source software licensed under the **Mozilla Public License Version 2.0 (MPL-2.0)**. See [LICENSE](LICENSE) for details.
