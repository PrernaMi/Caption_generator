# Architecture & Technical Documentation: Offline AI Caption Generator

## 1. Architectural Overview

The application is engineered using **Clean Architecture** combined with the unidirectional data flow (UDF) of **Jetpack Compose** and Kotlin Coroutines/StateFlow.

```
┌────────────────────────────────────────────────────────┐
│                   UI / Features Layer                  │
│  (Co mpose, Screens, ViewModels, StateFlow, Navigation)│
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
1. **`app/`**: Application entry point ([OfflineCaptionApp](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/app/OfflineCaptionApp.kt)) and container bootstrapping.
2. **`core/`**:
   - `common/`: Dependency container ([AppContainer](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/core/common/AppContainer.kt)).
   - `database/`: Room database setup ([AppDatabase](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/core/database/AppDatabase.kt)).
   - `files/`: On-device storage and cache manager ([StorageManager](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/core/files/StorageManager.kt)).
   - `navigation/`: Type-safe navigation routes and host ([AppNavHost](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/core/navigation/AppNavHost.kt)).
   - `theme/`: Visual Novel cyber-dark theme ([Color](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/core/theme/Color.kt), [Type](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/core/theme/Type.kt), [Theme](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/core/theme/Theme.kt)).
3. **`domain/`**:
   - `models/`: Immutable domain models: `VideoProject`, `VideoMetadata`, `LanguageOption`, `SpeechModelMetadata`, `ModelInstallation`, `ModelDownloadProgress`, `RecognizedWord`, `CaptionSegment`, `CaptionStyle`, `CaptionAnimation`, `ExportConfiguration`, `ExportJob`, `PurchaseEntitlement`.
   - `repositories/`: Clean abstraction interfaces (`ProjectRepository`, `ModelRepository`, `LanguageRepository`, `SettingsRepository`, `ExportRepository`, `BillingRepository`).
4. **`data/`**:
   - `local/`: Room entities and DAOs (`ProjectDao`, `ModelInstallationDao`, `ProjectMapper`).
   - `repositories/`: Repository implementations (`LocalProjectRepository`, `OfflineModelRepository`, `StaticLanguageRepository`, `DataStoreSettingsRepository`, `LocalExportRepository`, `PlayBillingRepository`).
5. **Complete 14 Screens UI (`features/`)**:
   - `1. Home` ([HomeScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/home/HomeScreen.kt)): App header, prominent New Video action, recent projects, quick action tiles (Auto Captions, Languages, Styles, History), model status badge, and Pro entry.
   - `2. Video Picker/Import` ([VideoPickerScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/importvideo/VideoPickerScreen.kt)): Photo Picker gallery launcher, format specifications, and sample reels.
   - `3. Video Preview` ([VideoPreviewScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/importvideo/VideoPreviewScreen.kt)): Media canvas, play/scrub controls, format breakdown (duration, resolution, audio format), and continue action.
   - `4. Language Selection` ([LanguageSelectionScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/languages/LanguageSelectionScreen.kt)): Searchable list of 10+ languages with offline support badges and confirmation action.
   - `5. Model Download Manager` ([ModelManagerScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/modelmanager/ModelManagerScreen.kt)): Speech model catalog, memory footprint, disk sizes, download progress, and model deletion.
   - `6. Caption Generation Progress` ([GenerationProgressScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/recognition/GenerationProgressScreen.kt)): 4-stage pipeline visualization (Audio Extraction, Model Load, Neural Inference, Segment Construction).
   - `7. Caption Editor` ([EditorScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/editor/EditorScreen.kt)): Video playback canvas with scrub bar, live subtitle overlay preview, editable segments with timestamp adjustments, and action toolbar.
   - `8. Font & Color Selector` ([FontColorSelectorScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/captions/FontColorSelectorScreen.kt)): Font families, font size slider, primary text colors, karaoke highlight colors, background opacity, and live preview.
   - `9. Animation Selector` ([AnimationSelectorScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/animations/AnimationSelectorScreen.kt)): Presets (Karaoke Glow, Pop-in, Fade, Typewriter, Bounce, None), speed, active scale multiplier, and live animated preview.
   - `10. Export Configuration` ([ExportConfigScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/export/ExportScreens.kt)): Resolution choices (720p, 1080p, 4K Pro), subtitle burn-in toggle, SRT/VTT file export, 60fps toggle, and export trigger.
   - `11. Export Progress & Result` ([ExportProgressScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/export/ExportScreens.kt)): Status card, progress bar, output summary, and completion actions.
   - `12. Projects & History` ([HistoryScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/history/HistoryScreen.kt)): Searchable project list, subtitle counts, timestamps, and delete actions.
   - `13. Settings & Storage Management` ([SettingsStorageScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/settings/SettingsStorageScreen.kt)): On-device storage breakdown (models, cache, exports), one-tap cache clear, high contrast, and karaoke preferences.
   - `14. Premium Paywall` ([PremiumPaywallScreen.kt](file:///d:/temp/cg/app/src/main/java/com/prernamittal/captiongenerator/features/premium/PremiumPaywallScreen.kt)): Pro perk showcase, pricing tier cards (Monthly / Lifetime), restore purchases, and deferred Play Billing status.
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
adb shell am start -n com.prernamittal.captiongenerator/.MainActivity
```
