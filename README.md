<div align="center">

<img src="app/src/main/res/drawable/ic_launcher_potato_full.png" alt="Potato App Icon" width="96" />

# Potato — Offline Mental Math, Arcade & Companion Studio

**A high-speed, 100% offline Android mental arithmetic trainer built with Kotlin, Jetpack Compose, Material 3, Room, and a custom procedural DSP audio engine.**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Min%20SDK-24%20%7C%20Target%20SDK-36-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Room](https://img.shields.io/badge/Persistence-Room%202.7.0%20Offline-0E9460?style=for-the-badge)](https://developer.android.com/training/data-storage/room)
[![Audio](https://img.shields.io/badge/Audio-Procedural%20DSP%20Engine-F59E0B?style=for-the-badge)](#procedural-dsp-audio-engine)

<br />

<img src="docs/screenshots/hero-banner.jpg" alt="Potato Hero Banner" width="100%" />

</div>

---

## Table of Contents

- [Overview](#overview)
- [Screenshots](#screenshots)
- [Core Training & Exam Dojo](#core-training--exam-dojo)
- [Quest Campaign & Bot Arena](#quest-campaign--bot-arena)
- [Arcade Mini-Games](#arcade-mini-games)
- [Companion Studio & Progression](#companion-studio--progression)
- [Procedural DSP Audio Engine](#procedural-dsp-audio-engine)
- [Analytics, Themes & Accessibility](#analytics-themes--accessibility)
- [Architecture & Project Structure](#architecture--project-structure)
- [Tech Stack](#tech-stack)
- [Build & Test Setup](#build--test-setup)

---

## Overview

**Potato** (`v2.2`, `com.aistudio.numspark.vxkrmq`) turns rapid mental calculation into an engaging, distraction-free daily habit. Designed around an offline-first architecture with zero cloud lock-in, ads, or network latency, every calculation drill, arcade game, campaign boss, companion voice, and Room persistence flow runs locally on-device.

Whether preparing for quantitative exams (**CAT / GMAT / SSC / Olympiad**), sharpening everyday arithmetic speed, or challenging a friend in **2-Player Split Duel**, Potato pairs tactile Material 3 ergonomics with real-time performance telemetry.

---

## Screenshots

<div align="center">

| Train Hub (`Warm Paper`) | 4-Chapter Quests (`Warm Paper`) | Games & Bot Arena (`Midnight Navy`) | Companion Studio (`Midnight Navy`) |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/screen-train.jpg" alt="Potato Train Hub Screen" width="200" /> | <img src="docs/screenshots/screen-quests.jpg" alt="Potato Quest Map Screen" width="200" /> | <img src="docs/screenshots/screen-games.jpg" alt="Potato Games Hub Screen" width="200" /> | <img src="docs/screenshots/screen-studio.jpg" alt="Potato Companion Studio Screen" width="200" /> |

</div>

---

## Core Training & Exam Dojo

### 1. Timed Speed Sprints & Daily Modes
* **Quick Sprint Configurator**: Pick **4 Difficulty Tiers** (`Easy`, `Medium`, `Hard`, `Expert`), **3 Durations** (`1m`, `2m`, `5m`), and **10 Operation Modes**:
  * `All Mix`, `Add (+)`, `Sub (−)`, `Mul (×)`, `Div (÷)`, `Squares (x²)`, `Percent (%)`, `Roots & Cubes (√³)`, `Missing (?=)`, and `2-Step Chains`.
* **Daily Challenge**: Deterministic daily seed with medal tiers (**Bronze** `350+`, **Silver** `750+`, **Gold** `1300+`, **Diamond** `2000+`).
* **Endless Surge (`SURVIVAL`)**: High-pressure lives-based endurance run that ramps difficulty as combos grow.
* **Smart Weak-Spot Drill**: Automatically identifies your lowest-accuracy or slowest operation from `OperationStatEntity` history and launches a targeted 1-tap drill.

### 2. Custom Drill Lab (`CustomDrillLabScreen`)
Fine-tune number ranges via `RangeSlider`, pick custom operation subsets, toggle timer/auto-submit rules, and generate focused drills on demand.

### 3. Exam Tricks Dojo (`ExamTricksCatalog`)
**16 interactive shortcut lessons** organized into **Core**, **Tactical**, and **Master** tiers for competitive exams (**SSC / Quant**, **CAT / GMAT**, **Olympiad**), each featuring step-by-step mental breakdowns and live generated practice problems:

<details>
<summary><strong>Explore all 16 Exam Trick Lessons</strong></summary>

| Tier | Lesson | Formula / Technique | Tag |
| :--- | :--- | :--- | :--- |
| **Core** | Instant ×25, ×125 & ÷5 | `÷4 × 100`, `÷8 × 1000`, `×2 ÷ 10` | `SSC / QUANT` |
| **Core** | 10% · 5% · 1% Decomposition | Decimal-shift building blocks & symmetry | `CAT / GMAT` |
| **Core** | All from 9, Last from 10 | Borrow-free complement subtraction from `10ⁿ` | `SSC / QUANT` |
| **Core** | Squares Near 50 & Ending in 5 | `(50 ± d)² = (25 ± d)\|d²`, `(n5)² = n(n+1)\|25` | `SSC / QUANT` |
| **Core** | Instant 2-Second Cube Root | Units mapping (`2↔8`, `3↔7`) + left-block bounding | `SSC / QUANT` |
| **Tactical** | Difference of Squares | `(m − d)(m + d) = m² − d²` | `OLYMPIAD` |
| **Tactical** | Mod 9 & Mod 11 Missing Digit | Casting out 9s & alternating parity sum | `SSC / QUANT` |
| **Tactical** | Base-100 Nikhilam | `(100 ± a)(100 ± b) = (100 ± a ± b)\|(a × b)` | `CAT / GMAT` |
| **Tactical** | Golden Fraction ↔ % Ratios | Eighths, sixths & ninths rapid conversion | `CAT / GMAT` |
| **Tactical** | Power Last-Digit Cyclicity | `dⁿ ≡ dʳ (mod 10)` via mod-4 cycle reduction | `OLYMPIAD` |
| **Tactical** | Successive % Change | `Net % = a + b + (a × b) / 100` | `CAT / GMAT` |
| **Tactical** | Alligation Teeter-Totter | Inverse distance ratio for weighted mixtures | `CAT / GMAT` |
| **Master** | Crisscross 2×2 Multiply | Left-to-right `100(ac) + 10(ad+bc) + bd` | `OLYMPIAD` |
| **Master** | CP↔SP Trap & Reverse % | Quantity flips & `+1/n ↔ −1/(n+1)` reciprocals | `CAT / GMAT` |
| **Master** | Negative Remainder & Fermat | Grouping powers to hit `±1 (mod d)` | `CAT / GMAT` |
| **Master** | LCM Pipes & Harmonic Speed | Unit-rate LCM work & `2ab/(a+b)` round-trip speed | `OLYMPIAD` |

</details>

---

## Quest Campaign & Bot Arena

### 4-Chapter Quest Map (`16 Stages` + `4 Chapter Chests`)
Progress sequentially across 4 themed chapters featuring **Speed Goals**, **Precision Trials**, **Squares Mastery**, **Streak Trials**, and **Chapter Bosses**, earning up to **48 stars**:

| Chapter | Name | Difficulty Focus | Boss Stage |
| :---: | :--- | :--- | :--- |
| **Ch 1** | **Spark Valley** | Foundations (`+`, `−`, squares to `20²`) | *Valley Guardian* |
| **Ch 2** | **Cloud Foundry** | Medium Speed (`8×` combo, `÷`, squares to `30²`) | *Foundry Overlord* |
| **Ch 3** | **Prism Peak** | Hard Mastery (`92%+` precision, squares to `42²`) | *Prism Titan* |
| **Ch 4** | **Nova Summit** | Expert Legends (`50²` club, 5-min marathon, `12×` combo) | *Apex Singularity* |

### Bot Duel Arena (`BotArenaScreen`)
Test your speed in **1v1 offline duels** against **6 AI bots** with distinct pacing profiles and live Elo rating progression:

| Bot | Title | Elo | Playstyle | Accuracy |
| :--- | :--- | :---: | :--- | :---: |
| **Beeper** | Rookie Spark | `800` | Steady Rhythm | `88%` |
| **Zappy** | Bolt Runner | `1100` | Fast Opener | `91%` |
| **Prism-7** | Grid Tactician | `1400` | Burst Waves | `93%` |
| **Nova Core** | Turbo Solver | `1750` | Final-30s Surge | `94%` |
| **Cipher X** | Speed Architect | `2100` | Cold Sniper | `96%` |
| **Quantum Apex** | Grandmaster AI | `2450` | Adaptive Overclock | `97%` |

---

## Arcade Mini-Games

Accessible from the **Games** tab with selectable difficulty and persistent mode high scores:

* **Math Drop** — Featured arcade action game: solve falling expression blocks before they hit the floor, with 3 lives and freeze bonuses.
* **True/False Blitz** — Rapid-fire equation verification under a ticking clock.
* **Target Matrix** — Spot all grid expressions matching the target value.
* **Operator Rush** — Pick the missing arithmetic operator (`+`, `−`, `×`, `÷`) at lightning speed.
* **2P Split Duel** — Head-to-head **same-device split-screen** multiplayer battle where Player 1 and Player 2 face off simultaneously on opposite halves of the screen.

---

## Companion Studio & Progression

### 6 Collectible 2D Companions
Every companion features custom Compose Canvas rendering, reactive facial moods (`PipMood`), bond leveling (**Levels 1–10**), autonomous chatter, daily mascot gifts, and unique **gameplay perks**:

| Mascot | Species | Gameplay Perk | Cost |
| :--- | :--- | :--- | :---: |
| **Pip** | Spark Fox | `+10% Sprint XP` | Starter |
| **Mochi** | Cloud Bunny | `+15% Combo Coins` | `400` Coins |
| **Kibo** | Scholar Owl | `+20% Squares XP` | `950` Coins |
| **Lumi** | Starlight Axolotl | `+15% Quest Coins` | `1,650` Coins |
| **Byte** | 8-Bit Bot | `+20% Arcade Coins` | `2,600` Coins |
| **Aero** | Arc-Suit Hero | `+20% All Rewards` | `4,200` Coins |

### Studio Customization & Retention Loops
* **Cosmetic Vault**: **11 Hats** (6 universal + 5 mascot-exclusive gear items like *Sakura Ribbon*, *Star Wizard Hat*, *Cyber Pearl Halo*, *Pixel Crown*, *Holo HUD Crest*), **6 Live Canvas FX** (*Soft Sparkles*, *Floating Bubbles*, *Starlight Orbit*, *Volt Surge*, *Aurora Ring*), **6 Coats**, and **5 Profile Titles**.
* **Missions & Economy**: Daily & Weekly missions, Daily Milestone Chests, Streak Freezes (up to 5 stocked), and Prestige Stars.
* **Daily Reminders**: Optional scheduled training notifications via `DailyReminderScheduler` and `ReminderBroadcastReceiver` (`POST_NOTIFICATIONS` requested gracefully at runtime on Android 13+).

---

## Procedural DSP Audio Engine

Potato ships **zero pre-recorded third-party SFX files**. Every click, chime, countdown, coin burst, and mascot reaction is synthesized offline in Kotlin (`SoundEffectEngine`, `PackAudioDsp`, `PackSoundPresets`) at **44.1 kHz**, rendered to speaker-safe WAV buffers, cached (`numspark_sfx_v6`), and lazy-loaded into `SoundPool` with a 2-pack LRU footprint:

* **5 Distinct Sound Packs** (*41 synthesized clips per pack*):
  * **Duolingo (`crystal`)** — Crisp celesta bells & warm major-3rd chimes
  * **Mario 8-Bit (`arcade`)** — Retro NES coins, 1-Up & Zelda-style secrets via PolyBLEP synthesis
  * **Kalimba (`wood`)** — Bouncy thumb-piano tines & tactile bubble pops
  * **Sci-Fi HUD (`cyber`)** — Plasma synths, sub-drops & target locks
  * **Zen ASMR (`minimal`)** — Mechanical key thocks & warm Rhodes chords
* **2-Formant Mascot Voices**: Each of the 6 companions speaks with dual-formant (`F1`/`F2`) vocal-tract bandpass resonators layered with species foley.
* **DSP Safeguards**: Anti-aliased PolyBLEP oscillators, zero-crossing fade-ins/outs, FDN room reverb, warm biquad filtering, and soft-knee mastering prevent clipping and harsh speaker transients.

---

## Analytics, Themes & Accessibility

* **Stats Dashboard (`StatsScreen`)**: Interactive **Speed QPM / Accuracy / Score** trend charts, multi-axis **Skill Radar Chart**, **Speed Index Gauge**, **Activity Heatmap**, mode records, and missed-question reviews with mental shortcut hints.
* **7 Surface Themes × 6 Accent Colors**:
  * *Light*: **Warm Paper** (default `#F3EEE3`), **Pure Snow**, **Sage Mist**
  * *Dark*: **Midnight Navy** (`#081226`), **Warm Espresso**, **Graphite**, **AMOLED Pitch**
  * *Accents*: **Navy Cobalt**, **Forest Emerald**, **Ocean Teal**, **Honey Amber**, **Crimson Rose**, **Plum Violet**
* **Adaptive Layout**: Automatically transitions between bottom `NavigationBar` on phones and side `NavigationRail` on tablets/foldables (`>=700dp`), paired with full edge-to-edge `WindowInsets` support, `48dp+` touch targets, `JetBrains Mono` numerical alignment, and toggleable haptics + auto-submit.

---

## Architecture & Project Structure

Potato follows an **MVVM + Offline Repository** architecture backed by reactive `StateFlow` streams:

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Edge-to-edge entry point & lifecycle audio hooks
├── audio/
│   ├── SoundEffectEngine.kt         # SoundPool + lazy LRU pack manager & formant voices
│   ├── PackAudioDsp.kt              # PolyBLEP oscillators, biquad filters, FDN reverb, Limiter
│   └── PackSoundPresets.kt          # 5 sound packs × 41 synthesized waveforms
├── data/
│   ├── local/
│   │   ├── Entities.kt              # 7 Room entities (UserProfile, SessionHistory, Quests, etc.)
│   │   ├── NumSparkDao.kt           # Flow & suspend queries
│   │   └── NumSparkDatabase.kt      # Room v9 database & migrations
│   ├── model/
│   │   ├── GameModels.kt            # Enums & domain models
│   │   ├── GameCatalog.kt           # 6 Mascots, 6 Bots, 16 Quests, 4 Chests, Studio Vault
│   │   └── ExamTricksCatalog.kt     # 16 Exam shortcut lessons & practice generators
│   └── repository/                  # Offline repository orchestration
├── domain/
│   ├── MathQuestionGenerator.kt     # Adaptive problem & shortcut-hint generator
│   └── CustomDrillGenerator.kt      # Range-customizable drill builder
├── notifications/
│   ├── DailyReminderScheduler.kt    # Exact/daily alarm scheduling
│   └── ReminderBroadcastReceiver.kt # Notification dispatch
├── ui/
│   ├── NumSparkApp.kt               # Navigation host & adaptive NavigationBar / Rail
│   ├── components/                  # MascotAvatar2D, BotAvatar2D, Charts, Keypad, Cards
│   ├── screens/                     # 14 Jetpack Compose screens
│   └── theme/                       # Color.kt, Theme.kt, Type.kt (Nunito & JetBrains Mono)
└── viewmodel/                       # StateFlow ViewModels managing active runs & vault state
```

---

## Tech Stack

| Layer | Technology | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin | `2.4.21` |
| **UI Toolkit** | Jetpack Compose + Material 3 (Compose BOM) | `2024.09.00` |
| **Navigation** | Navigation Compose | `2.8.9` |
| **Persistence** | Room (`runtime`, `ktx`, `compiler` via KSP) | `2.7.0` (`KSP 2.3.14`) |
| **Async / State** | Kotlin Coroutines & Lifecycle `StateFlow` | `1.10.2` / `2.8.7` |
| **Audio** | Custom PCM/WAV DSP (`SoundPool` + `AudioTrack`) | Offline Native |
| **Build System** | Android Gradle Plugin (Kotlin DSL) | `9.1.1` |
| **SDK Targets** | `minSdk 24` · `targetSdk 36` · `compileSdk 36` | Java 11 |

---

## Build & Test Setup

### Prerequisites
* Android Studio (Meerkat / Narwhal or newer) or Android SDK with **Platform 36** and **JDK 11+**
* No API keys, Firebase credentials, or network connection are required — the project compiles and runs completely offline.

### Build Debug APK
```bash
gradle assembleDebug
```

### Run Unit Tests
Run the core math generator and procedural DSP audio verification suite:
```bash
gradle :app:testDebugUnitTest --tests "com.example.ExampleUnitTest" --tests "com.example.MathQuestionGeneratorTest"
```
