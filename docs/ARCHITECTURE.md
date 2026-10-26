# Architecture & Technical Documentation: Offline AI Caption Generator

## 1. Architectural Overview

The application is engineered using **Clean Architecture** combined with the unidirectional data flow (UDF) of **Jetpack Compose** and Kotlin Coroutines/StateFlow.

```
┌────────────────────────────────────────────────────────┐
│                   UI / Features Layer                  │
│  (Compose, Screens, ViewModels, StateFlow, Navigation) │
└───────────────────────────┬────────────────────────────┘
                            │
┌───────────────────────────▼────────────────────────────┐
│                      Domain Layer                      │
│      (Entities, Repository Interfaces, Abstractions)   │
└───────────────────────────┬────────────────────────────┘
                            │
┌───────────────────────────▼────────────────────────────┐
│                      Data Layer                        │
│   (Room Database, DataStore Preferences, OkHttp Client)│
└───────────────────────────┬────────────────────────────┘
                            │
┌───────────────────────────▼────────────────────────────┐
│            Media & Platform / AI Engines               │
│   (Media3 ExoPlayer, ONNX Runtime, Audio Extraction)   │
└────────────────────────────────────────────────────────┘
```

### Layer Separation
1. **`app/`**: Application entry point ([OfflineCaptionApp](file:///d:/temp/cg/app/src/main/java/com/example/offlinecaption/app/OfflineCaptionApp.kt)) and container bootstrapping.
2. **`core/`**:
   - `common/`: Dependency container ([AppContainer](file:///d:/temp/cg/app/src/main/java/com/example/offlinecaption/core/common/AppContainer.kt)).
   - `database/`: Room database setup ([AppDatabase](file:///d:/temp/cg/app/src/main/java/com/example/offlinecaption/core/database/AppDatabase.kt)).
   - `navigation/`: Type-safe navigation routes and host ([AppNavHost](file:///d:/temp/cg/app/src/main/java/com/example/offlinecaption/core/navigation/AppNavHost.kt)).
   - `theme/`: Visual Novel cyber-dark theme ([Color](file:///d:/temp/cg/app/src/main/java/com/example/offlinecaption/core/theme/Color.kt), [Type](file:///d:/temp/cg/app/src/main/java/com/example/offlinecaption/core/theme/Type.kt), [Theme](file:///d:/temp/cg/app/src/main/java/com/example/offlinecaption/core/theme/Theme.kt)).
3. **`domain/`**:
   - `models/`: Immutable domain models: `VideoProject`, `VideoMetadata`, `LanguageOption`, `SpeechModelMetadata`, `ModelInstallation`, `ModelDownloadProgress`, `RecognizedWord`, `CaptionSegment`, `CaptionStyle`, `CaptionAnimation`, `ExportConfiguration`, `ExportJob`, `PurchaseEntitlement`.
   - `repositories/`: Clean abstraction interfaces (`ProjectRepository`, `ModelRepository`, `LanguageRepository`, `SettingsRepository`, `ExportRepository`, `BillingRepository`).
4. **`data/`**:
   - `local/`: Room entities and DAOs (`ProjectDao`, `ModelInstallationDao`, `ProjectMapper`).
   - `repositories/`: Repository implementations (`LocalProjectRepository`, `OfflineModelRepository`, `StaticLanguageRepository`, `DataStoreSettingsRepository`, `LocalExportRepository`, `PlayBillingRepository`).
5. **`features/`**:
   - `home/`: Project list, quick hubs, sample project creator.
   - `importvideo/`: Video selection & project initialization.
   - `editor/`: Live subtitle overlay preview, font styling, segment timeline.
   - `modelmanager/`: Offline speech model catalog, disk storage manager, downloads.
   - `languages/`: 10+ supported offline languages.
   - `settings/`: DataStore-backed persistent user preferences.
   - `premium/`: Pro perks showcase and billing integration placeholder.
6. **`ai/` & `media/`**:
   - `ai/engine/SpeechRecognitionEngine`: Decoupled transcription abstraction.
   - `ai/nativebridge/NativeLibraryLoader`: Platform native JNI loader abstraction.
   - `media/playback/VideoPlayerManager`: ExoPlayer abstraction.
   - `media/audio/AudioExtractor`: 16kHz audio extraction abstraction.
   - `media/rendering/VideoExporter`: Subtitle burn-in rendering abstraction.

---

## 2. Dependency Choices & Rationale

| Dependency | Version | Purpose & Rationale |
|---|---|---|
| **Android Gradle Plugin** | `9.2.1` | Latest stable build toolchain supporting Kotlin 2.x and Java 17/21 bytecode. |
| **Kotlin** | `2.1.0` | Modern Kotlin compiler with integrated Compose compiler plugin (`org.jetbrains.kotlin.plugin.compose`). |
| **Jetpack Compose BOM** | `2024.12.01` | Cohesive, fully tested Compose UI + Material 3 stack with predictable binary compatibility. |
| **AndroidX Media3** | `1.5.1` | The official modern replacement for legacy ExoPlayer with unified media session & player architecture. |
| **Room Database** | `2.6.1` | Battle-tested, type-safe SQLite ORM with KSP code generation (`room.generateKotlin=true`). |
| **DataStore Preferences** | `1.1.2` | Asynchronous, non-blocking replacement for SharedPreferences. |
| **OkHttp** | `4.12.0` | Efficient HTTP client with streaming download callbacks for multi-megabyte AI model downloads. |
| **Google Play Billing** | `7.1.1` | Official Play Billing KTX library; configured now, full purchase flow deferred to Phase 13. |
| **Kotlin Coroutines** | `1.9.0` | Asynchronous background execution with `StateFlow` reactive streams. |

---

## 3. Supported Android Versions

- **`minSdk = 24` (Android 7.0 Nougat)**:
  - *Rationale*: Native AI inference engines (ONNX Runtime C++ and Vosk/Kaldi) require Android API 24+ for standard C++ library compatibility and 64-bit ABI support.
  - *Implication*: Covers >97% of worldwide active Android devices while preserving full on-device hardware acceleration without fallback compromises.
- **`targetSdk = 35` (Android 15)**:
  - Complies with current Google Play store distribution requirements and edge-to-edge window insets standards.
- **`compileSdk = 35`**:
  - Full access to modern platform APIs with robust compile-time safety.

---

## 4. How to Build & Run

### Prerequisites
- JDK 17 or JDK 21 configured.
- Android SDK with Platform 35 installed.
- Android device or emulator with API 24+ connected (`adb devices`).

### Running via Terminal
```bash
# 1. Run all unit tests
./gradlew testDebugUnitTest

# 2. Build Debug APK
./gradlew assembleDebug

# 3. Install on connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk

# 4. Launch main activity
adb shell am start -n com.example.offlinecaption/.MainActivity
```
