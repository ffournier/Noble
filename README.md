<div align="center">
  <img src="docs/assets/noble-emblem.png" alt="Noble Browser Emblem" width="112" />
  <h1>Noble Browser</h1>
  <p><strong>A fresh engine for a quieter web.</strong></p>
  <p>
    A <strong>DeGoogled</strong> Android browser built with Kotlin + Jetpack Compose on top of a strict C++20 JNI boundary targeting the independent <strong>Ladybird</strong> engine (<code>LibWeb</code> / <code>LibWebView</code>) — free from Chromium's monolith, Google Play Services, and ad-tech telemetry.
  </p>

  <p>
    <a href="https://github.com/harvatechs/Noble/releases/download/v1.0.0-alpha/Noble-Browser-v1.0.0-alpha.apk">
      <img src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" alt="Get it on GitHub" height="54" />
    </a>
    <a href="https://apps.obtainium.im/redirect.html?r=obtainium%3A%2F%2Fapp%2F%257B%2522id%2522%253A%2522com.noble.browser%2522%252C%2522url%2522%253A%2522https%253A%252F%252Fgithub.com%252Fharvatechs%252FNoble%2522%252C%2522author%2522%253A%2522harvatechs%2522%252C%2522name%2522%253A%2522Noble%2520Browser%2522%252C%2522preferredApkIndex%2522%253A0%252C%2522additionalSettings%2522%253A%2522%257B%255C%2522includePrereleases%255C%2522%253Atrue%252C%255C%2522fallbackToOlderReleases%255C%2522%253Atrue%252C%255C%2522filterReleaseNotesByRegEx%255C%2522%253A%255C%2522%255C%2522%252C%255C%2522verifyLatestTag%255C%2522%253Afalse%252C%255C%2522dontSortReleasesList%255C%2522%253Afalse%252C%255C%2522useLatestAssetDateAsReleaseDate%255C%2522%253Afalse%252C%255C%2522trackOnly%255C%2522%253Afalse%252C%255C%2522versionExtractionRegEx%255C%2522%253A%255C%2522%255C%2522%252C%255C%2522matchGroupToUse%255C%2522%253A%255C%2522%255C%2522%252C%255C%2522versionDetection%255C%2522%253Atrue%252C%255C%2522releaseDateAsVersion%255C%2522%253Afalse%252C%255C%2522useVersionCodeAsOSVersion%255C%2522%253Afalse%252C%255C%2522apkFilterRegEx%255C%2522%253A%255C%2522Noble-Browser-.%252A%255C%255C%255C%255C.apk%255C%2522%252C%255C%2522invertAPKFilter%255C%2522%253Afalse%252C%255C%2522autoApkFilterByArch%255C%2522%253Atrue%252C%255C%2522appName%255C%2522%253A%255C%2522%255C%2522%252C%255C%2522shizukuPretendToBeGooglePlay%255C%2522%253Afalse%252C%255C%2522allowInsecure%255C%2522%253Afalse%252C%255C%2522exemptFromBackgroundUpdates%255C%2522%253Afalse%252C%255C%2522skipUpdateNotifications%255C%2522%253Afalse%252C%255C%2522about%255C%2522%253A%255C%2522A%2520fresh%2520engine%2520for%2520a%2520quieter%2520web.%2520DeGoogled%2520Android%2520browser%2520with%2520Ladybird%2520JNI.%255C%2522%257D%2522%257D">
      <img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="54" />
    </a>
  </p>

  <p>
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-MPL_2.0-1252B1.svg?style=flat-square" alt="License: MPL 2.0" /></a>
    <img src="https://img.shields.io/badge/Platform-Android_9%2B_(API_28%2B)-1E69D9.svg?style=flat-square" alt="Platform: Android 9+" />
    <img src="https://img.shields.io/badge/Engine-Ladybird_(Alpha)-5C9DFF.svg?style=flat-square" alt="Engine: Ladybird Alpha" />
    <a href="https://github.com/harvatechs/Noble/discussions"><img src="https://img.shields.io/badge/Discussions-Open-0D0E11.svg?style=flat-square" alt="GitHub Discussions" /></a>
  </p>
</div>

---

## At a Glance

| Home & Command Dock | Arc Spaces & Pinned Tabs | Noble Privacy Shields |
| :---: | :---: | :---: |
| <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="220" alt="Home & Command Dock" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="220" alt="Arc Spaces & Tabs" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="220" alt="Noble Privacy Shields" /> |

### Why Ladybird on Android Matters
Nearly every Android browser today wraps Chromium or Android's system WebView, tying mobile web diversity to a single engine. Noble isolates the entire UI in Kotlin + Jetpack Compose behind a strict **C++20 JNI boundary (`libnoble_engine.so`)** so **Ladybird (`LibWeb` / `LibWebView`)** can power a calm, DeGoogled mobile browser without rewriting the app shell.

---

## Architecture

```mermaid
flowchart TB
    UI["Kotlin + Jetpack Compose UI\n(Spaces, Gesture Dock, Shields, Settings)"]
    VM["NobleBrowserViewModel (StateFlow)"]
    JNI["NobleNativeBridge (Strict JNI Boundary)"]
    CPP["libnoble_engine.so (C++20 Native Core)\nShields Filter Engine · HTTPS Upgrade · Tab Registry"]
    LB["Ladybird Native Mode (NOBLE_USE_LADYBIRD=ON)\nLibWeb / LibWebView / RequestServer"]
    BR["Bridge Mode (NOBLE_USE_LADYBIRD=OFF, Default)\nAndroid Surface + Native C++20 Shields"]

    UI --> VM --> JNI --> CPP
    CPP --> LB
    CPP --> BR
```

---

## Alpha Status: Bridge Mode vs. Ladybird Native Mode

> [!NOTE]
> **Honest Engineering Note:** Ladybird is currently in **alpha**, and cross-compiling its full desktop C++23 + Rust + `vcpkg` dependency tree (`Skia`, `ICU`, `OpenSSL`, `curl`) for Android requires a dedicated toolchain setup. Because of this, Noble ships with two explicit build modes:

| Capability | Bridge Mode (`NOBLE_USE_LADYBIRD=OFF`, Default) | Ladybird Native Mode (`NOBLE_USE_LADYBIRD=ON`) |
| :--- | :---: | :---: |
| **Builds in Android Studio in < 5 min** | :white_check_mark: Yes | :wrench: Requires cross-compiled Ladybird libs |
| **Kotlin + Compose Spatial UI & Gestures** | :white_check_mark: Full | :white_check_mark: Full |
| **C++20 Native Shields & HTTPS Upgrade** | :white_check_mark: Active in `libnoble_engine.so` | :white_check_mark: Active in `libnoble_engine.so` |
| **Page Rendering Core** | Android System Surface | Ladybird `LibWeb` / `LibWebView` |

We welcome **bug reports, feature suggestions, UI PRs, and C++/NDK engine contributions** — check our [`good first issue`](https://github.com/harvatechs/Noble/labels/good%20first%20issue) queue or join [GitHub Discussions](https://github.com/harvatechs/Noble/discussions)!

---

## Touch Gestures & Features

| Gesture | Action |
| :--- | :--- |
| **Swipe up on Command Dock** | Open **Arc Spaces & Tabs Drawer** (*Personal*, *Work*, *Focus*) |
| **Swipe left / right on Omnibox** | Glide seamlessly to the previous / next tab in the active Space |
| **Swipe from left / right screen edge** | Navigate **Back** / **Forward** with floating directional indicator |
| **Long-press Shields pill** | Quick-toggle **Noble Shields** UP / DOWN for the current tab |
| **Long-press `+` button** | Open a **Private Space** tab immediately |

- **Royal Cobalt & Obsidian Palette:** **Obsidian Dark** (`#0D0E11`) and high-contrast **Zen Light** (`#F4F7FC`) themes with adaptive system bars and Lucide 2dp-stroke icons.
- **Asymmetric Privacy Ring:** Live circular telemetry ring tracking blocked requests, estimated data saved, and time saved.

---

## Quick Start (Build in Under 5 Minutes)

```bash
git clone https://github.com/harvatechs/Noble.git
cd Noble
gradle assembleDebug
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`

For **Ladybird Native Mode (`NOBLE_USE_LADYBIRD=ON`)**, see [docs/BUILDING_LADYBIRD.md](docs/BUILDING_LADYBIRD.md).

---

## Store Distribution

- **GitHub Releases:** [Noble-Browser-v1.0.0-alpha.apk](https://github.com/harvatechs/Noble/releases/download/v1.0.0-alpha/Noble-Browser-v1.0.0-alpha.apk)
- **Obtainium:** One-tap import via the badge above or [docs/obtainium/noble-browser.json](docs/obtainium/noble-browser.json)
- **F-Droid & Neo Store:** Submitted via [`fdroid/fdroiddata!60918`](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/60918)

---

## Contributing & License

- **UI Contributors (Kotlin / Compose)** & **Engine Contributors (C++20 / JNI / NDK)**: See [CONTRIBUTING.md](CONTRIBUTING.md) for stack-specific setup.
- **Discussions:** Join **RFC / Architecture** or **Show and Tell** in [GitHub Discussions](https://github.com/harvatechs/Noble/discussions).
- **License:** **Mozilla Public License Version 2.0 (MPL-2.0)** — see [LICENSE](LICENSE).
