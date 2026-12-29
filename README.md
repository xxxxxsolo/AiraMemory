# Aira Memory

Offline-first Android personal knowledge base. Kotlin, Jetpack Compose, Room and GitHub Actions.

## Requirements
- Android Studio Ladybug or newer
- JDK 17
- Android SDK 35
- Minimum Android 7.0 / API 24

## Build locally
```bash
gradle :app:assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`

## Build with GitHub Actions
1. Create a GitHub repository named `AiraMemory`.
2. Upload/push this project to the `main` branch.
3. Open **Actions** → **Build Android APK**.
4. Wait for the workflow to finish and download `Aira-Memory-debug-apk` from Artifacts.

## Current implementation status
- Local Room database: implemented.
- Create, edit, delete and text search: implemented.
- Offline text import: implemented.
- AI integration boundary and deterministic offline fallback: included.
- Full generative local AI: not bundled yet. Add a compatible GGUF model and llama.cpp Android/JNI runtime to enable generative summaries and Q&A. Model files are intentionally excluded from APK to keep the installer manageable.
- PDF import currently opens through the generic text reader; full PDF extraction and DOCX parsing remain follow-up integration tasks.
- Debug APK is unsigned for Play Store distribution; GitHub Actions builds an installable debug artifact.


Инструкция по установке на русском: [INSTALL_RU.md](INSTALL_RU.md).
Значок приложения находится в `app/src/main/res/`.
