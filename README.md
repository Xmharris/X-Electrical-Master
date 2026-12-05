# NEC X-PLORER

**NEC X-PLORER** is a modern Android exam preparation and field reference application built for Apprentice, Journeyman, Master Electrician, and Electrical Inspector candidates studying the **National Electrical Code (2023 NEC)**.

Built with **Kotlin**, **Jetpack Compose (Material 3)**, **Cloud Firestore**, **Firebase Auth (Google Sign-In via Credential Manager)**, and **Firebase AI Logic (Gemini)**, NEC X-PLORER combines clear visual electrical theory, practical step-by-step calculations, adaptive quizzing, spaced-repetition flashcards, and cloud-synced exam readiness analytics.

---

## Key Features

### 1. Searchable 2023 NEC Code Database
- Instant full-text search by article number, keyword, or NEC category across 16 high-yield licensing standards (`110.26`, `110.14(C)`, `210.8(A)`, `210.12`, `210.52`, `210.19/20`, `220.82`, `240.4(D)/240.6(A)`, `250.24/28`, `250.52/53`, `250.66/122`, `300.5`, `310.15/Table 310.16`, `314.16`, `Ch. 9 Table 1`, and `Art. 430`).
- **Visual Breakdown & Diagrams**: Custom Jetpack Compose `Canvas` blueprint schematics illustrating working clearances, GFCI zones, service grounding vs. subpanel neutral isolation, ampacity derating, box fill, conduit fill, and motor circuit sizing.
- **Practical Field Math & Keyword Index Lookup**: Step-by-step jobsite calculations with NEC Keyword Index lookup trails, inspector traps, and quick-reference summary tables.
- **Cloud-Synced Bookmarks & Personal Field Notes**: Bookmark critical standards and attach custom AHJ or exam tab notes synced to your account.
- **On-Demand AI Article Deep Dives**: Stream fresh jobsite calculation scenarios and inspector traps for any article via Gemini.

### 2. Interactive Exam Simulator & AI Custom Drills
- **Timed 10-Question Mock Exams** and **Category-Specific Practice Drills** across every core NEC domain.
- Immediate post-answer breakdown covering both **why the code requires it** and the **exact NEC Table/Index math**.
- **AI Custom NEC Drill Generator**: Enter any specialized NEC topic (e.g., *Article 680 swimming pools*, *450.3 transformer overcurrent*, *voltage drop*) to generate a structured 5-question multiple-choice drill on demand.

### 3. Spaced-Repetition Flashcards
- Interactive flip-card deck organized by NEC domain and flagged cram sets.
- Automatic mastery progression (`NEW` → `LEARNING` → `REVIEWING` → `MASTERED` after 3 consecutive correct recalls) synced to Cloud Firestore.

### 4. Streaming AI NEC Tutor
- Multi-turn streaming tutor grounded in the student's selected NEC edition (`2020`, `2023`, or `2026`).
- Quick-start prompt chips for high-frequency licensing exam topics (neutral isolation, box fill, kitchen GFCI changes, 3-phase motor sizing, Table 310.16 vs. 110.14(C)).

### 5. Exam Readiness Progress Dashboard
- Live arc gauge comparing overall readiness against your configurable target passing score (`65%–95%`).
- Domain mastery progress bars weighted across quiz performance and flashcard retention.
- Recent quiz history log, KPI tiles (Accuracy, Cards Mastered, Saved Codes), and configurable License Track (`Apprentice`, `Journeyman`, `Master`, `Inspector`).

### 6. Dark / Light Color Scheme Toggle
- Instant 1-tap toggle between **Switchgear Dark** (`#0B1220` navy + safety amber/blueprint cyan) and **Drafting Blueprint Light** (`#F4F7FB` drafting paper) directly from both the sign-in screen and dashboard header, plus `System` / `Dark` / `Light` selection in Preferences.
- Persisted locally via `ThemePreferenceStore` with dynamic edge-to-edge status and navigation bar styling.

### 7. Built-In Beta Tester Bug & Contact Form
- Dedicated **Bug Report / Suggestion / NEC Correction / Contact Dev** form accessible from the Dashboard header and Beta Tester card.
- Automatically attaches app version and Android device/SDK diagnostics, persists submissions to Cloud Firestore (`/feedbackReports`), and lets testers view their submitted report history.

---

## Tech Stack & Architecture

- **Language & UI**: Kotlin, Jetpack Compose, Material Design 3, adaptive `NavigationBar` / `NavigationRail` (`BoxWithConstraints` at `600.dp` breakpoint), custom `Canvas` blueprint diagrams, bundled Google Fonts (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`).
- **Architecture**: MVVM with `ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`, sealed `UiState`, and constructor-injected repositories.
- **Authentication**: Firebase Auth + Jetpack `CredentialManager` Google Sign-In (`GetGoogleIdOption` silent sign-in + `GetSignInWithGoogleOption` interactive sign-in) with `NonCancellable` sign-out and full in-app account & data deletion.
- **Cloud Database**: Cloud Firestore (named database configured via `R.string.firestore_database_id`) with zero-trust per-user security rules (`firestore.rules`), schema blueprint (`firebase-blueprint.json`), and local emulator rule unit tests (`firestore.test.js`).
- **Generative AI**: Firebase AI Logic (`Firebase.ai`) protected by **Firebase App Check** (reCAPTCHA Enterprise in release, Debug provider in debug builds).
- **Release Optimization**: R8 code shrinking (`isMinifyEnabled = true`), resource shrinking (`isShrinkResources = true`), hardened `app/proguard-rules.pro`, and `app/src/main/res/raw/keep.xml`.

---

## Project Structure

```text
.
├── app/
│   ├── build.gradle.kts                  # Android app module config (R8 + resource shrinking enabled)
│   ├── proguard-rules.pro                # Hardened R8/ProGuard keep rules for Firestore & Firebase
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml       # INTERNET permission, Theme.NecXPlorer, MainActivity
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt       # App Check bootstrap, Theme switching, Auth gate, Adaptive shell
│       │   │   ├── data/firebase/
│       │   │   │   ├── AppCheckConfig.kt
│       │   │   │   ├── FirestoreErrorHandler.kt
│       │   │   │   ├── FirestoreModels.kt
│       │   │   │   ├── NecAiRepository.kt
│       │   │   │   └── StudyRepository.kt
│       │   │   ├── data/nec/
│       │   │   │   ├── NecArticlesPart1.kt
│       │   │   │   ├── NecArticlesPart2.kt
│       │   │   │   ├── NecFlashcardBank.kt
│       │   │   │   ├── NecModels.kt
│       │   │   │   └── NecQuizBank.kt
│       │   │   ├── ui/
│       │   │   │   ├── auth/AuthScreen.kt
│       │   │   │   ├── components/NecDiagrams.kt
│       │   │   │   ├── components/TesterFeedbackDialog.kt
│       │   │   │   ├── screens/
│       │   │   │   │   ├── AiTutorScreen.kt
│       │   │   │   │   ├── CodeDatabaseScreen.kt
│       │   │   │   │   ├── DashboardScreen.kt
│       │   │   │   │   ├── FlashcardScreen.kt
│       │   │   │   │   └── QuizScreen.kt
│       │   │   │   └── theme/
│       │   │   │       ├── Color.kt
│       │   │   │       ├── Theme.kt
│       │   │   │       ├── ThemePreferences.kt
│       │   │   │       └── Type.kt
│       │   │   └── viewmodel/NecMasterViewModel.kt
│       │   └── res/
│       │       ├── drawable/             # Adaptive launcher layers & blueprint hero asset
│       │       ├── font/                 # Bundled TTF typography
│       │       ├── mipmap-*/             # Adaptive & legacy RGBA PNG app icons
│       │       ├── raw/keep.xml          # Resource shrinker keep rules for Firebase resources
│       │       └── values/               # strings.xml, themes.xml, firebase_applet_config.xml
│       └── test/java/com/example/
│           ├── ExampleRobolectricTest.kt # App name & Firestore resource verification
│           └── NecCurriculumUnitTest.kt  # NEC database, quiz bank & flashcard ID integrity tests
├── firebase-blueprint.json               # Firestore schema blueprint
├── firebase.json                         # Local Firestore emulator config (port 8085)
├── firestore.rules                       # Zero-trust Firestore security rules
├── firestore.test.js                     # Automated Node.js security rules test suite
├── gradle/libs.versions.toml             # Centralized dependency version catalog
├── metadata.json                         # Platform app identity metadata
└── settings.gradle.kts                   # Gradle project settings (rootProject.name = "NEC X-PLORER")
```

---

## Setup & Build Instructions

### Prerequisites
- **JDK 11+** & **Android SDK (API 36)** (`ANDROID_SDK_ROOT` configured)
- **Firebase Project** with Authentication (Google Sign-In), Cloud Firestore (named database), Firebase AI Logic, and App Check enabled
- `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` configured for your project

### Common Commands

```bash
# Compile debug APK
gradle :app:assembleDebug

# Run JVM & Robolectric unit tests
gradle :app:testDebugUnitTest

# Compile & minify release build (verifies R8 + resource shrinking)
gradle :app:compileReleaseKotlin
gradle :app:lintVitalRelease

# Run Firestore Security Rules unit tests against local emulator (port 8085)
firebase emulators:start --only firestore --project demo-no-project &
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

---

## Firestore Collections & Security Model

All collections enforce strict authentication (`request.auth != null`), strict schema/type/range validation, server-timestamp verification (`<= request.time`), and per-user data isolation:

| Path | Access Pattern | Notes |
| --- | --- | --- |
| `/users/{userId}` | Owner `get`, `create`, action-scoped `update`, `delete` | Exam goal, NEC edition, target score, aggregate study metrics |
| `/users/{userId}/quizAttempts/{attemptId}` | Owner `get`, `list`, `create`, `delete` | Immutable completed quiz history (`update: false`) |
| `/users/{userId}/flashcardProgress/{cardId}` | Owner `get`, `list`, `create`, action-scoped `update`, `delete` | Spaced-repetition streak, mastery tier, bookmark flag |
| `/users/{userId}/bookmarks/{bookmarkId}` | Owner `get`, `list`, `create`, note-only `update`, `delete` | Saved NEC standards with optional personal field notes |
| `/feedbackReports/{reportId}` | Owner `create`, `get`, `whereEqualTo("userId", uid)` `list`, `delete` | Beta tester bug reports, NEC corrections, feature ideas, and dev contact messages (`update: false`) |

---

## Beta Testing & Feedback

Testers installed on internal or closed testing tracks can send bug reports, code corrections, and feature suggestions directly inside the app:
1. Open **NEC X-PLORER** and sign in with Google.
2. On the **Dashboard**, tap the **Bug icon** in the top bar or the **Beta Tester Bug & Contact Form** card at the bottom of the screen.
3. Choose a category (**Bug Report**, **Suggestion**, **NEC Correction**, or **Contact Dev**), pick the affected screen, enter details, and tap **Send to Dev Team**.
4. View all submitted reports in the **Sent** tab; dev team members can triage all tester submissions centrally in the Cloud Firestore `feedbackReports` collection.

---

## Educational Disclaimer

NEC X-PLORER is an independent educational study guide for electrician licensing exam preparation. It is not affiliated with, endorsed by, or sponsored by the National Fire Protection Association (NFPA), Mike Holt Enterprises, or Tom Henry's Code Electrical Classes. Always verify final electrical installations against the official NEC edition adopted by your local Authority Having Jurisdiction (AHJ).
