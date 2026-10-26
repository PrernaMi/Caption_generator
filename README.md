# Offline AI Caption Generator

A native Android application built with Kotlin, Jetpack Compose, Clean Architecture, and offline on-device AI speech recognition.

## Features (Phase 1 Foundation)
- **Visual Novel (VN) Cyber-Dark Theme**: Deep dark obsidian background, electric violet and neon cyan accents, translucent cards.
- **Clean Architecture**: Decoupled presentation, domain, data, and platform abstraction layers.
- **Dependency Injection**: Documented, lightweight, testable `AppContainer`.
- **Reactive StateFlow**: ViewModels publish immutable UI states driven by Room database and DataStore preferences.
- **Offline Speech Models Catalog**: Pre-configured Whisper and Vosk models with disk installation and download state tracking.
- **Unit Testing**: Full test suite covering data mapping, view models, and state flows.

## Architecture Documentation
Detailed architectural choices, dependencies, and version compatibility are documented in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Quick Build Commands
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
