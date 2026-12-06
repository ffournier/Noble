# Contributing to Noble Browser

Thank you for helping build **Noble Browser** — *"A fresh engine for a quieter web."*

Because the **Ladybird** rendering engine is currently in **alpha**, you may encounter occasional rendering quirks, missing web APIs, or mobile edge cases. **Bug reports, feedback, feature suggestions, and pull requests are all warmly welcomed.**

---

## Ways to Contribute

- **Report Bugs & Rendering Issues:** Open a Bug Report using our GitHub Issue Template with your Android version, device model, reproduction steps, and affected URL.
- **Suggest New Features:** Have an idea for gestures, Spaces, Shields filtering, or Ladybird integration? Open a Feature Request!
- **Improve Documentation:** Fix typos, clarify build steps, or expand architecture notes in `docs/`.
- **Submit Code:** Contribute to the Kotlin / Jetpack Compose UI, gesture physics, or the C++20 / Ladybird JNI bridge (`app/src/main/cpp/`).

---

## Development Setup

### Prerequisites
- **Android Studio** (or Android SDK Platform 35 + Build-Tools 35.0.0)
- **Android NDK** `27.0.12077973` & **CMake** `3.22.1`
- **JDK 17+**
- **Gradle 8.13**

### Building Locally
```bash
git clone https://github.com/<your-org>/noble-browser.git
cd noble-browser
gradle assembleDebug
```

For cross-compiling and linking the full **Ladybird** engine (`NOBLE_USE_LADYBIRD=ON`), see [docs/BUILDING_LADYBIRD.md](docs/BUILDING_LADYBIRD.md).

---

## Pull Request Guidelines

1. **Fork & Branch:** Create a focused branch (`feat/gesture-polish`, `fix/zen-light-contrast`, etc.).
2. **Code Style:**
   - Kotlin: Follow standard Kotlin official coding conventions and keep Compose components modular and stateless where possible.
   - C++: Follow C++20 standards in `app/src/main/cpp/`, keeping JNI boundaries clean and thread-safe.
3. **Verify Build:** Ensure `gradle assembleDebug` completes with zero errors before opening your PR.
4. **License:** All contributions are licensed under the **Mozilla Public License Version 2.0 (MPL-2.0)**.
