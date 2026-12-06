<div align="center">

<img src="app/src/main/res/drawable/ic_launcher_potato_full.png" alt="Potato" width="88" />

# Potato

**Offline mental math trainer, arcade mini-games, and companion studio for Android.**

Kotlin `2.4.21` · Jetpack Compose (Material 3) · Room `2.7.0` · API `24–36`

</div>

---

Potato (`com.aistudio.numspark.vxkrmq`, v2.2) is a 100% offline Android app for building mental arithmetic speed and accuracy. Everything—question generation, bot opponents, local database persistence, notifications, and procedural game audio—runs locally on-device with no network permission, accounts, or ads.

## Highlights

- **Smart Question Engine**: Canonical per-session deduplication, 140-question cross-session memory, anti-echo filtering, and a **Spaced Repetition** queue that brings missed problems back 4–6 questions later as `REVIEW` items.
- **10 Operation Modes**: `All Mix`, `Add (+)`, `Sub (−)`, `Mul (×)`, `Div (÷)`, `Squares (x²)`, `Percent (%)`, `Roots & Cubes (√³)`, `Missing (?=)`, and `2-Step Chains`.
- **Dynamic Difficulty & Combos**: Real-time **Speed Tiers (1–4)** scale with your momentum; hit a `5×` streak to trigger **Fever Mode** (`2×` at `5×`, `3×` at `10×`, `4×` at `15×` combo) with a 3-try retry system before locking in a miss.
- **5 Game Tabs**: **Train**, **Quests**, **Games**, **Stats**, and **Studio**, switching cleanly between bottom `NavigationBar` (phones) and side `NavigationRail` (tablets/foldables `>= 700dp`).

---

## Training Modes & Exam Dojo

### Speed Sprints & Daily Modes
| Mode | Rules |
| :--- | :--- |
| **Speed Sprint** | Pick difficulty (`Easy`, `Medium`, `Hard`, `Expert`), duration (`1m`, `2m`, `5m`), and any of the 10 operations. |
| **Daily Gauntlet** | Fixed 2-minute `Medium` `All Mix` sprint deterministically seeded per calendar day. Earn **Bronze** (`350+`), **Silver** (`750+`), **Gold** (`1300+`), or **Diamond** (`2000+`) medals. |
| **Endless Surge** | Survival sprint with **3 hearts** and a per-question countdown bar. |
| **Smart Drill** | 1-tap drill targeting your lowest-accuracy / slowest tracked operation (or a `60s` mixed warm-up). |

### Custom Drill Lab
Build focused drills with custom operand bounds (`minA..maxA`, `minB..maxB`), negative-number toggle, custom operation subsets, and duration—or launch one of 5 built-in presets:
- **Zetamac Classic** (`2m`, `+ / − / × / ÷`, `2–100` × `2–12`)
- **2-Digit × 1-Digit** (`60s`)
- **Squares 11–50** (`60s`)
- **CAT Percentages** (`2m`)
- **Negative Blitz** (`60s`, signed `+ / −`)

### Exam Tricks Dojo
**16 interactive shortcut lessons** grouped into **Core**, **Tactical**, and **Master** tiers for **SSC / Quant**, **CAT / GMAT**, and **Olympiad** prep. Each lesson walks through a step-by-step mental breakdown followed by live generated practice problems:

<details>
<summary>All 16 Exam Dojo Lessons</summary>

| Tier | Lesson | Technique | Focus |
| :--- | :--- | :--- | :--- |
| Core | Instant ×25, ×125 & ÷5 | `÷4 × 100`, `÷8 × 1000`, `×2 ÷ 10` | SSC / Quant |
| Core | 10% · 5% · 1% Decomposition | Decimal-shift building blocks & symmetry | CAT / GMAT |
| Core | All from 9, Last from 10 | Borrow-free complement subtraction from `10ⁿ` | SSC / Quant |
| Core | Squares Near 50 & Ending in 5 | `(50 ± d)² = (25 ± d)\|d²`, `(n5)² = n(n+1)\|25` | SSC / Quant |
| Core | Instant 2-Second Cube Root | Units mapping (`2↔8`, `3↔7`) + left-block bounding | SSC / Quant |
| Tactical | Difference of Squares | `(m − d)(m + d) = m² − d²` | Olympiad |
| Tactical | Mod 9 & Mod 11 Missing Digit | Casting out 9s & alternating position parity | SSC / Quant |
| Tactical | Base-100 Nikhilam | `(100 ± a)(100 ± b)` cross-addition | CAT / GMAT |
| Tactical | Golden Fraction ↔ % Ratios | Eighths, sixths & fifths mental conversions | CAT / GMAT |
| Tactical | Power Last-Digit Cyclicity | `dⁿ ≡ dʳ (mod 10)` via mod-4 cycle reduction | Olympiad |
| Tactical | Successive % Change | `a + b + (a × b) / 100` | CAT / GMAT |
| Tactical | Alligation Teeter-Totter | Inverse gap ratio for weighted mixtures | CAT / GMAT |
| Master | Crisscross 2×2 Multiply | Left-to-right `100(ac) + 10(ad+bc) + bd` | Olympiad |
| Master | CP↔SP Trap & Reverse % | Quantity flips & `+1/n ↔ −1/(n+1)` reciprocals | CAT / GMAT |
| Master | Negative Remainder & Fermat | Grouping powers to hit `±1 (mod d)` | CAT / GMAT |
| Master | LCM Pipes & Harmonic Speed | LCM unit work & `2ab/(a+b)` round-trip speed | Olympiad |

</details>

---

## Quests & Bot Duel Arena

### 4-Chapter Quest Campaign (`16 Stages` · `48 Stars`)
Progress through 4 themed chapters featuring **Speed Goals**, **Precision Trials**, **Squares Mastery**, **Streak Trials**, and **Chapter Bosses**, plus 4 **Chapter Chests** (unlocked at 8 stars per chapter):
1. **Spark Valley** (`Easy`) — *Valley Guardian*
2. **Cloud Foundry** (`Medium`) — *Foundry Overlord*
3. **Prism Peak** (`Hard`) — *Prism Titan*
4. **Nova Summit** (`Expert`) — *Apex Singularity*

### Bot Duel Arena
Real-time offline 1v1 matches against **6 Elo-rated AI bots** with distinct pacing profiles and live tug-of-war scoring:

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

- **Math Drop** — 3-lane falling expression blocks with 3 hearts, Golden Freeze blocks, particle bursts, and rising drop speed.
- **True/False Blitz** — Rapid equation truth checks under timer pressure.
- **Target Matrix** — Scan a grid and tap all expressions matching the target value.
- **Operator Rush** — Pick the missing operator (`+`, `−`, `×`, `÷`) as quickly as possible.
- **2P Split Duel** — Local two-player split-screen battle (`First to 10`, `First to 15`, or `60s Blitz`) with custom player names, difficulty selector, and operation-aware distractors.

---

## Companions, Progression & Studio

### 6 Collectible 2D Mascots
All companions are rendered procedurally with Compose `Canvas`, feature Bond Levels **1–10**, daily `+25 Coin` High-Five treats, autonomous idle chatter, and passive reward perks:

| Companion | Species | Passive Perk | Cost |
| :--- | :--- | :--- | :---: |
| **Pip** | Spark Fox | `+10% Sprint XP` | Starter |
| **Mochi** | Cloud Bunny | `+15% Combo Coins` | `400` |
| **Kibo** | Scholar Owl | `+20% Squares XP` | `950` |
| **Lumi** | Starlight Axolotl | `+15% Quest Coins` | `1,650` |
| **Byte** | 8-Bit Bot | `+20% Arcade Coins` | `2,600` |
| **Aero** | Arc-Suit Hero | `+20% All Rewards` | `4,200` |

### Customization & Daily Loops
- **Studio Vault**: **11 Hats** (6 universal + 5 mascot-exclusive gear items), **6 Live Canvas FX** (`Soft Sparkles` to `Aurora Ring`), **6 Coats**, **5 Profile Titles**, **Streak Freezes** (up to 5 stocked), and **Prestige Stars**.
- **Daily & Weekly Loops**: Daily Goals (`5`, `10`, `15`, or `25` min/day), 3 Daily Missions, 3 Weekly Missions, 3-tier Daily Milestone Chests (*Bronze Pouch*, *Silver Crate*, *Royal Chest*), and optional daily reminder notifications (`AlarmManager` + `BroadcastReceiver`).
- **Onboarding & Help**: First-launch placement/goal setup (`OnboardingTourScreen`) and a replayable interactive **App Walkthrough** (`GuidedAppTourOverlay`), plus a Settings promo-code drawer (`FRENCHFRIES` grants tester Spark Coins).

---

## Analytics & Personalization

- **Potato Speed Index (`0–999`)**: Weighted composite of Speed (`bestQpm`), Overall Accuracy, Arena Elo, and Best Streak (`Rookie` to `Grandmaster`).
- **Charts & Reviews**: **Skill Radar Chart**, **12-Session Trend Chart** (`Speed QPM`, `Accuracy %`, or `Score`), **35-Day Activity Heatmap**, **Per-Mode Records**, **6 Milestone Badges**, **Missed Question Review** with step hints, and one-tap **Share Result** cards.
- **7 Surface Themes × 6 Accents**:
  - *Light*: **Warm Paper** (default `#F3EEE3`), **Pure Snow**, **Sage Mist**
  - *Dark*: **Midnight Navy** (`#081226`), **Warm Espresso**, **Graphite**, **AMOLED Pitch**
  - *Accents*: **Navy Cobalt**, **Forest Emerald**, **Ocean Teal**, **Honey Amber**, **Crimson Rose**, **Plum Violet**
- **Input Ergonomics**: Custom tactile keypad with optional **Auto-Submit Answers**, **Haptic Feedback** toggle, and automatic pause when backgrounded.

---

## Offline Procedural Audio Engine

Instead of bundling static `.mp3` or `.ogg` assets, Potato synthesizes all sound effects at runtime in Kotlin (`44.1 kHz` PCM cached as WAVs and played via `SoundPool`, with lazy pack loading and LRU eviction):

- **5 Sound Packs** (`42` synthesized clips per pack):
  - **Duolingo (`crystal`)** — Celesta bells & major-3rd chimes
  - **Mario 8-Bit (`arcade`)** — NES-style pulse/triangle coins & 1-Up motifs
  - **Kalimba (`wood`)** — Thumb-piano tines & water-drop pops
  - **Sci-Fi HUD (`cyber`)** — Analog synths, sub-drops & target locks
  - **Zen ASMR (`minimal`)** — Mechanical key thocks & warm Rhodes chords
- **Mascot Voices**: Dual-formant (`F1`/`F2`) vocal-tract synthesis layered with species foley for all 6 companions (toggleable separately from SFX with a live Settings volume slider and preview triggers).

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Edge-to-edge setup & audio lifecycle hooks
├── audio/
│   ├── PackAudioDsp.kt              # Band-limited oscillators, filters, reverb & limiter
│   ├── PackSoundPresets.kt          # 5 themed sound packs
│   └── SoundEffectEngine.kt         # SoundPool cache manager & formant mascot voices
├── data/
│   ├── local/                       # Room v9 DB, 7 entities, DAO & migrations
│   ├── model/                       # Catalogs (Mascots, Bots, Quests, 16 Exam Tricks)
│   └── repository/                  # Offline progression, economy & stat updates
├── domain/
│   ├── MathQuestionGenerator.kt     # Anti-repetition & spaced-repetition problem engine
│   └── CustomDrillGenerator.kt      # Custom Drill Lab presets & bounded generator
├── notifications/                   # Daily reminder AlarmManager scheduler & receiver
├── ui/
│   ├── NumSparkApp.kt               # NavHost & adaptive NavigationBar / NavigationRail
│   ├── components/                  # 2D Mascots, Charts, Keypad, Workout Cards & Tour
│   ├── screens/                     # 14 Jetpack Compose screens
│   └── theme/                       # 7 surface themes, 6 accent palettes & typography
├── util/                            # Plain-text result share helper
└── viewmodel/                       # AppViewModel & GameSessionViewModel
```

---

## Tech Stack & Build

| Component | Details |
| :--- | :--- |
| **Language / UI** | Kotlin `2.4.21`, Jetpack Compose BOM `2024.09.00` (Material 3), Navigation Compose `2.8.9` |
| **Persistence / Async** | Room `2.7.0` (`KSP 2.3.14`), Kotlin Coroutines `1.10.2`, Lifecycle `2.8.7` |
| **Build / SDK** | AGP `9.1.1`, `minSdk 24`, `targetSdk 36`, `compileSdk 36`, Java `11` |
| **Permissions** | `VIBRATE`, `POST_NOTIFICATIONS` (no `INTERNET` permission) |

### Build & Unit Tests
```bash
# Build debug APK
gradle assembleDebug

# Run core math generator & procedural audio tests
gradle :app:testDebugUnitTest --tests "com.example.ExampleUnitTest" --tests "com.example.MathQuestionGeneratorTest"
```
