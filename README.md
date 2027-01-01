<p align="center">
  <img src="app/src/main/res/drawable-nodpi/forge_brand_mark.png" alt="Forge Evolution Logo" width="128" />
</p>

<h1 align="center">Forge Evolution</h1>

<p align="center">
  <strong>AI-Powered Adaptive Hypertrophy &amp; Strength Training Platform</strong><br />
  Built with Kotlin Multiplatform (KMP), Jetpack Compose Material 3, Room KMP, Health Connect, and On-Device Gemini Nano
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.2.10" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose Material 3" />
  <img src="https://img.shields.io/badge/Architecture-KMP%20%2B%20MVVM-10B981" alt="KMP + MVVM" />
  <img src="https://img.shields.io/badge/Database-Room%20KMP%20v6-22D3EE" alt="Room KMP v6" />
  <img src="https://img.shields.io/badge/AI-Gemini%20Nano%20%2B%20Cloud%20BYOK-0EA5E9" alt="Hybrid AI Coach" />
  <img src="https://img.shields.io/badge/Android%20SDK-26%20%E2%80%93%2037-3DDC84?logo=android&logoColor=white" alt="Android SDK 26–37" />
</p>

---

## Overview

**Forge Evolution** is an intelligent, offline-first strength and hypertrophy training application designed to combine evidence-based exercise science with modern on-device and cloud AI coaching.

The codebase separates all domain logic, progression algorithms, Room persistence, and serialization into a **Kotlin Multiplatform (`:shared`)** module while delivering a responsive, adaptive **Jetpack Compose Material 3 (`:app`)** Android experience.

---

## Key Highlights

### 1. Adaptive Program Architecture & Exercise Science Engines (`:shared`)
- **Multi-Archetype Program Generation (`ProgramGenerator`):** Builds customized weekly training splits across **Bodybuilder, Athlete, Combat Athlete / MMA, Strength / Powerlifter, and Hybrid & Longevity** styles, honoring gym equipment inventories, session duration, schedule days, and muscle priority multipliers (`More Focus` / `Balanced` / `Less Focus`).
- **Auto-Regulated Progression (`ProgressionEngine`):** Tracks RIR/RPE, calculates estimated 1RM, adjusts target loads and rep ranges dynamically, and flags fatigue or deload opportunities.
- **Muscle Volume Analytics (`MuscleVolumeCalculator`):** Computes fractional primary + secondary weekly set volume across 20+ muscle groups (including obliques, serratus, adductors, forearms, and rear delts) against MEV/MAV/MRV landmarks.
- **Smart Warm-Up & Plate Math (`WarmupGenerator`, `PlateCalculator`):** Generates tailored ramp-up warm-up sets per exercise and computes exact per-side barbell plate breakdowns based on the active gym's available plates.

### 2. Hybrid AI Coach & Direct Workout Plan Editing
- **3-Tier AI Engine (`ForgeCoachService`):**
  - **On-Device Gemini Nano (`OnDeviceGeminiNanoCoach`):** Uses the **ML Kit GenAI Prompt API** (AICore) for private, local text and multimodal inference with zero cloud dependency.
  - **Cloud AI (BYOK):** Supports user-supplied **Google Gemini, OpenAI, and Anthropic Claude** keys directly from the client (no backend proxy or embedded API keys).
  - **Offline Smart Coach (`ForgeCoachEngine`):** Deterministic local coaching engine ensuring the app remains 100% functional without connectivity.
- **Structured AI Plan Modifications (`CoachPlanEditor`):** The AI Coach can propose validated, schema-checked workout edits—swapping workout/rest days, replacing/adding/removing exercises, tuning sets/reps, scaling day intensity, or adjusting muscle focus—presented as **1-tap confirmation cards** before applying to Room.
- **Private Multimodal Physique Weak-Point Analysis (`PhysiquePhotoHelper` & `ForgeAiProgramArchitect`):** Uses Android's `PickMultipleVisualMedia` photo picker to analyze up to 3 ephemeral in-memory images (never saved to disk) to identify lagging muscle groups and tailor program volume.
- **Persistent Coach Memory:** Stores conversation history in Room (`coach_messages`) with browser-style time-range deletion (`Last hour`, `Last 24 hours`, `Last 7 days`, `Last 30 days`, `All time`).

### 3. Original Design System & Custom Visuals (`:app`)
- **Daylight & Midnight Adaptive Theme:** Full dual-palette **Midnight Slate & Electric Emerald/Cyan** design system supporting **Phone Auto**, **Day / Night schedule**, **Daylight (Light)**, and **Midnight (Dark)** modes with dynamic edge-to-edge system bars.
- **Kinetic Today Hub & Progress Data Suite:** Interactive 7-day training strip, swipeable hero deck, floating 3-tab glass dock (`Today · Train · Progress`) paired with a glowing AI Coach orb, and a unified **Data** analytics tab (7D volume, daily steps, body composition pace, and 30-day consistency matrices).
- **Custom Vector & Canvas Craft:**
  - Interactive **Anatomical Front/Back Body Map** with tap-to-inspect muscle workout history (`AnatomicalBodyMap`).
  - Cohesive monochrome outline **Equipment Icon Library** (`ForgeEquipmentIcons`).
  - Step-by-step **Exercise & Warm-Up Form Guides** with primary/secondary muscle highlighting (`ExerciseIllustrations`).
- **Platform Integrations:** **Health Connect** step/distance sync with Android 13/14+ permission rationale (`PermissionsRationaleActivity`), lock-screen Rest Timer notifications & haptics (`GymFeedbackController`), and full JSON backup/restore (`ForgeBackupSerializer`).

---

## Architecture

```mermaid
flowchart TB
    subgraph App[":app (Android — Jetpack Compose Material 3)"]
        UI["Screens & Custom Canvas Components\nToday · Train · Progress · Onboarding · AI Coach"]
        VM["ForgeViewModel\nUnidirectional StateFlow + Coroutines"]
        AI["Hybrid AI Layer\nML Kit Gemini Nano · Cloud BYOK · Photo Helper"]
        Platform["Android Platform\nHealth Connect · Rest Timer Notifications · DataStore"]
        UI --> VM
        VM --> AI
        VM --> Platform
    end

    subgraph Shared[":shared (Kotlin Multiplatform — commonMain / androidMain / iosMain)"]
        Repo["ForgeRepository & ForgeBackupSerializer"]
        Engines["Pure Domain Engines\nProgramGenerator · ProgressionEngine · CoachPlanEditor\nMuscleVolumeCalculator · WarmupGenerator · PlateCalculator · ForgeCoachEngine"]
        DB["Room KMP Database (v6)\nEntities · DAOs · Migrations (1→6) · SQLite Bundled"]
        Repo --> Engines
        Repo --> DB
    end

    VM --> Repo
    AI --> Engines
```

### Module Layout
```text
ForgeEvolution/
├── app/                                  # Android application module (Jetpack Compose)
│   └── src/main/java/com/fourleaftime/forgeevolution/
│       ├── data/coach/                   # ML Kit Gemini Nano, Cloud BYOK, AI Program Architect, Photo Helper
│       ├── platform/                     # Rest timer notifications, haptics, and theme preferences
│       └── ui/
│           ├── components/               # Anatomical body map, equipment icons, exercise guides, AI Coach UI
│           ├── screens/                  # Today, Train, Workout Logger, Progress, Profile, Onboarding Wizard
│           └── theme/                    # Daylight & Midnight adaptive color tokens & typography
└── shared/                               # Kotlin Multiplatform shared module (Android + iOS targets)
    └── src/
        ├── commonMain/.../shared/
        │   ├── data/                     # Room KMP entities, DAOs, migrations (v1→v6), seed data, backup serializer
        │   ├── domain/engine/            # Program, progression, volume, warm-up, plate, & AI plan-edit engines
        │   └── model/                    # Shared enums & domain models
        └── commonTest/.../shared/        # Multiplatform unit tests for engines & serialization
```

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Language & Multiplatform** | Kotlin 2.2.10, Kotlin Multiplatform (`:shared`), Kotlin Coroutines & Flow, Kotlinx Serialization |
| **UI & Design** | Jetpack Compose (BOM `2026.05.01`), Material 3, Adaptive Navigation 3, Custom Compose Canvas |
| **Persistence** | Room KMP (`2.8.5`) with bundled SQLite (`2.7.1`), KSP, Schema Migrations (v1 → v6), DataStore Preferences |
| **AI & On-Device ML** | ML Kit GenAI Prompt API (Gemini Nano / AICore), OkHttp 5, Retrofit 3, Moshi |
| **Android Platform** | Health Connect SDK (`1.1.0`), Edge-to-Edge Activity Compose, NotificationCompat, PickMultipleVisualMedia |
| **Testing** | Kotlin Test, JUnit 4, `kotlinx-coroutines-test` |

---

## Building & Running

### Prerequisites
- **Android Studio** (supporting AGP 9.x and JDK 11+)
- **Android SDK 37** (`minSdk = 26`, `compileSdk = 37`)

### Build & Run Tests
```bash
# Run shared KMP domain & serializer unit tests + Android unit tests
./gradlew :shared:testAndroidHostTest :app:testDebugUnitTest

# Assemble the debug APK
./gradlew :app:assembleDebug
```

> **Note on AI Keys & Privacy:** No API keys are bundled in this repository. Out of the box, Forge Evolution runs with the built-in **Offline Smart Coach** and supports **On-Device Gemini Nano** on compatible AICore devices. Users can optionally enter their own Gemini, OpenAI, or Claude API key inside **Profile → AI Coach Engine**; keys are stored locally on-device only.

---

## Security & Privacy
- Zero hardcoded credentials or backend secrets.
- All workout logs, body metrics, and AI chat history are stored locally in an on-device Room database.
- Physique photos selected for weak-point coaching are processed transiently in memory and never persisted to storage.
- See [docs/privacy-policy.html](docs/privacy-policy.html) for Health Connect privacy details.
