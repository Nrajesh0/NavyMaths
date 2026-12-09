<div align="center">

<img src="app/src/main/res/drawable/ic_launcher_potato_full.png" alt="Potato Math" width="88" />

# Potato Math

**Offline mental math trainer, 20-chapter campaign, arcade mini-games, backup/restore, and 2D companion studio for Android.**

Kotlin `2.4.21` · Jetpack Compose (Material 3) · Room `2.7.0` · API `24–36` · v`4.8` · `AGPL-3.0-only`

</div>

---

Potato Math (`com.aistudio.numspark.vxkrmq`) is a 100% offline Android mental arithmetic trainer crafted by Navya. All question generation, AI bot pacing, database storage, local reminders, speech-answer parsing, and procedural audio synthesis run directly on-device with no accounts, ads, trackers, or internet permission.

- **License:** [GNU Affero General Public License v3.0 (`AGPL-3.0-only`)](LICENSE)
- **Privacy Policy:** [docs/privacy-policy.html](docs/privacy-policy.html) · [PRIVACY_POLICY.md](PRIVACY_POLICY.md)

---

## Core Gameplay Engine

- **10 Operation Modes**: `All Mix`, `Add (+)`, `Sub (−)`, `Mul (×)`, `Div (÷)`, `Squares (x²)`, `Percent (%)`, `Roots & Cubes (√³)`, `Missing (?=)`, and `2-Step Chains`.
- **Anti-Repetition & Pattern Breaking**: Canonical per-session deduplication, a 140-question cross-session ring buffer, answer/operand echo filtering, commutative operand swapping (`+`/`×`), and balanced mixed topic rotation.
- **Spaced Repetition & Mistake Coach**: Missed problems automatically resurface 4–6 questions later with a `REVIEW` tag, and post-session summaries list missed items with step-by-step mental math hints.
- **Memory Vault & Mistake Notebook**: Spaced-repetition mastery decks (tables, squares, cubes, fractions↔%) and a tracked Mistake Notebook with redemption streaks.
- **Dynamic Speed Tiers & Fever Mode**: Momentum advances through **Speed Tiers 1–4**; consecutive first-try answers trigger **Fever Mode** (`2×` at `5×`, `3×` at `10×`, `4×` at `15×`), paired with a 3-try retry allowance before locking in a miss.
- **Custom Ergonomics**: Built-in tactile keypad with Standard or Calculator row layouts, toggleable **Auto-Submit**, **Haptics**, and automatic pause when backgrounded.

---

## Training Modes & Exam Dojo

### Drills & Survival
| Mode | Overview |
| :--- | :--- |
| **Speed Sprint** | Choose difficulty (`Easy`, `Medium`, `Hard`, `Expert`), duration (`1m`, `2m`, `5m`), and any operation filter. |
| **Daily Gauntlet** | Fixed 2-minute `Medium` `All Mix` sprint deterministically seeded per calendar day. Medals at **Bronze** (`350+`), **Silver** (`750+`), **Gold** (`1300+`), and **Diamond** (`2000+`). |
| **Endless Surge** | Survival mode with **3 hearts** and a shrinking per-question countdown bar. |
| **Smart Drill** | Targets your weakest tracked operation from `operation_stats` (or runs a `60s` mixed warm-up). |
| **Daily Workout** | 3-step daily checklist (Sprint/Gauntlet, Quest/Focus, Arcade/Duel) tracking daily practice minutes (`5`, `10`, `15`, or `25` min targets). |

### Custom Drill Lab
Configure custom lower/upper bounds (`minA..maxA`, `minB..maxB`), toggle **negative results**, select operation subsets and duration, or launch 5 built-in presets:
- **Zetamac Classic** (`2m`, `+ / − / × / ÷`)
- **2-Digit × 1-Digit** (`60s`)
- **Squares 11–50** (`60s`)
- **CAT Percentages** (`2m`)
- **Negative Blitz** (`60s`, signed `+ / −`)

### Exam Tricks Dojo
**16 interactive shortcut lessons** across **Core**, **Tactical**, and **Master** tiers (**SSC / Quant**, **CAT / GMAT**, **Olympiad**), each pairing a 3-step visual breakdown with generated practice problems:

<details>
<summary>All 16 Exam Dojo Lessons</summary>

| Tier | Lesson | Technique | Track |
| :--- | :--- | :--- | :--- |
| Core | Instant ×25, ×125 & ÷5 | `÷4 × 100`, `÷8 × 1000`, `×2 ÷ 10` | SSC / Quant |
| Core | 10% · 5% · 1% Decomposition | Decimal shifts & `%` symmetry | CAT / GMAT |
| Core | All from 9, Last from 10 | Borrow-free complement subtraction from `10ⁿ` | SSC / Quant |
| Core | Squares Near 50 & Ending in 5 | `(50 ± d)² = (25 ± d)\|d²`, `(n5)² = n(n+1)\|25` | SSC / Quant |
| Core | Instant 2-Second Cube Root | Units mapping (`2↔8`, `3↔7`) + left-block bounding | SSC / Quant |
| Tactical | Difference of Squares | `(m − d)(m + d) = m² − d²` | Olympiad |
| Tactical | Mod 9 & Mod 11 Missing Digit | Casting out 9s & alternating position parity | SSC / Quant |
| Tactical | Base-100 Nikhilam | `(100 ± a)(100 ± b)` cross-addition | CAT / GMAT |
| Tactical | Golden Fraction ↔ % Ratios | Eighths, sixths & fifths conversions | CAT / GMAT |
| Tactical | Power Last-Digit Cyclicity | `dⁿ ≡ dʳ (mod 10)` via mod-4 cycle | Olympiad |
| Tactical | Successive % Change | `a + b + (a × b) / 100` | CAT / GMAT |
| Tactical | Alligation Teeter-Totter | Inverse gap ratios for weighted mixtures | CAT / GMAT |
| Master | Crisscross 2×2 Multiply | `100(ac) + 10(ad+bc) + bd` | Olympiad |
| Master | CP↔SP Trap & Reverse % | Quantity flips & `+1/n ↔ −1/(n+1)` | CAT / GMAT |
| Master | Negative Remainder & Fermat | Grouping powers to reach `±1 (mod d)` | CAT / GMAT |
| Master | LCM Pipes & Harmonic Speed | Unit-work LCM & `2ab/(a+b)` | Olympiad |

</details>

---

## 20-Chapter Quest Campaign (`170 Stages` · `510 Stars`)

A monotonic **Beginner → Pro** 20-chapter campaign divided into **5 Arcs**. Chapters 1–2 contain 4 starter stages each (`8` stages total); Chapters 3–20 contain 9 stages each (including a mid-chapter mini-boss and a chapter boss), for **170 stages** and **20 Chapter Milestone Chests**, plus adaptive assist after repeated attempts.

| Arc | Chapters | Difficulty | Focus |
| :--- | :--- | :--- | :--- |
| **Arc I · Core Reflexes** | Ch 1–4 (`Spark Valley` → `Jade Basin`) | `Easy → Medium` | Left-to-right `+`, count-up `−`, round & adjust, core `%` fractions (`50%`, `25%`, `20%`, `10%`) |
| **Arc II · Memory & Tables** | Ch 5–8 (`Amber Canyon` → `Frost Spire`) | `Easy/Med → Medium` | Teen tables & reverse `÷`, memorize `11²–30²` & ending-in-5, missing `?=`, memorize `1³–12³` & `√`/`³√` |
| **Arc III · Speed & Accuracy** | Ch 9–12 (`Volt Harbor` → `Horizon Citadel`) | `Medium → Hard` | 2-step chains, Base-50 squares (`41²–50²`), `92%–93%` accuracy gates, 3-min stamina drills |
| **Arc IV · Exam Pace** | Ch 13–16 (`Nimbus Spire` → `Nova Summit`) | `Hard → Expert` | Exam `%` eighths (`12.5%`–`87.5%`), `2×2` products, `31²–50²` & `13³–20³` recall, 5-min marathon |
| **Arc V · Pro Gauntlet** | Ch 17–20 (`Eclipse Keep` → `Astral Crown`) | `Expert` | 3–5 min Expert endurance, `14×–18×` streaks, `94%–95%` accuracy gates & **Omega Potato** boss |

---

## Arcade Mini-Games & Bot Arena

### 5 Mini-Games
- **Math Drop** — 3-lane falling expressions with 3 hearts, Golden Freeze & Lives Drop blocks, optional **on-device Voice Mode**, scaling drop speed, and high-score celebration animations.
- **True/False Blitz** — Rapid equation truth checks under countdown pressure.
- **Target Matrix** — Tap every cell on the grid whose expression equals the round target.
- **Operator Rush** — Identify the missing operator (`+`, `−`, `×`, `÷`) at speed.
- **2P Split Duel** — Local two-player split-screen battle with **First to 10**, **First to 15**, or **60s Blitz** rules, custom names, difficulty selection, and operation-aware distractors.

### Ranked Bot Duel Arena
| Bot | Title | Elo | Style | Accuracy |
| :--- | :--- | :---: | :--- | :---: |
| **Beeper** | Rookie Spark | `800` | Steady Rhythm | `88%` |
| **Zappy** | Bolt Runner | `1100` | Fast Opener | `91%` |
| **Prism-7** | Grid Tactician | `1400` | Burst Waves | `93%` |
| **Nova Core** | Turbo Solver | `1750` | Final-30s Surge | `94%` |
| **Cipher X** | Speed Architect | `2100` | Cold Sniper | `96%` |
| **Quantum Apex** | Grandmaster AI | `2450` | Adaptive Overclock | `97%` |

---

## Companions, Progression & Personalization

### Procedural 2D Companions
Rendered directly via Jetpack Compose `Canvas` with Bond Levels **1–10**, interactive tap tricks, daily `+25 Coin` High-Five treats, and passive perks:
- **Pip** (*Spark Fox*, `+10% Sprint XP`) — Starter
- **Mochi** (*Cloud Bunny*, `+15% Combo Coins`) — `400` coins
- **Kibo** (*Scholar Owl*, `+20% Squares XP`) — `950` coins
- **Lumi** (*Starlight Axolotl*, `+15% Quest Coins`) — `1,650` coins
- **Byte** (*8-Bit Bot*, `+20% Arcade Coins`) — `2,600` coins
- **Aero** (*Nova-Suit Ace*, `+20% All Rewards`) — `4,200` coins
- Plus limited-time seasonal storybook companions with complimentary full-app UI themes.

### Studio, Daily Loops & Analytics
- **Studio Vault**: Hats (universal + companion-exclusive), Live Canvas FX, Full-App UI Themes, Coats, Profile Titles, Streak Freezes (up to 5), and Mastery Prestige Stars.
- **Missions & Chests**: 3 Daily Missions, 3 Weekly Missions, 3 Daily Milestone Chests (*Bronze Pouch*, *Silver Crate*, *Royal Chest*), and optional daily `AlarmManager` notifications.
- **Stats & Sharing**: **Potato Speed Index (`0–999`)**, **Skill Radar Chart**, **12-Session Trend Chart** (`QPM`, `Accuracy`, `Score`), **35-Day Activity Heatmap**, **Per-Mode Records**, and formatted **Share Result** cards via Android `ACTION_SEND`.
- **Full-Database Backup & Restore**: Export and import SHA-256 verified `.json` snapshots covering all 9 Room tables via zero-permission Android SAF and `FileProvider`.

---

## Procedural Audio Engine

Zero static `.mp3`/`.ogg` audio files are bundled. `PackAudioDsp` synthesizes `44.1 kHz` PCM clips at runtime (cached as WAVs in app cache and played via `SoundPool` with lazy pack loading and LRU eviction):
- **5 Sound Packs (`42` clips each)**: **Celesta Bells (`crystal`)**, **Retro 8-Bit (`arcade`)**, **Kalimba (`wood`)**, **Sci-Fi HUD (`cyber`)**, **Zen ASMR (`minimal`)**.
- **Mascot Voices**: Dual-formant (`F1`/`F2`) speech synthesis paired with per-species foley, separate SFX volume slider, voice toggle, and live preview triggers in Settings.

---

## Data Persistence & FOSS Build

- **Non-Destructive Room Database**: `NumSparkDatabase` runs schema `v15` with explicit migrations (`MIGRATION_7_8` through `MIGRATION_14_15`) and zero destructive table-drop fallbacks across all 9 entities (`user_profile`, `session_history`, `quest_progress`, `unlocked_rewards`, `claimed_chests`, `daily_missions`, `operation_stats`, `memory_fact_mastery`, `mistake_records`).
- **Pure-FOSS Dependencies**: Uses strictly open-source AndroidX, Jetpack Compose, Room, KSP, and Kotlin Coroutines libraries with `dependenciesInfo { includeInApk = false }` and no Google Play Services or Firebase SDKs.

### Tech Stack & Commands
- **Stack**: Kotlin `2.4.21`, Jetpack Compose BOM `2024.09.00` (Material 3), Navigation Compose `2.8.9`, Room `2.7.0` (`KSP 2.3.14`), Kotlin Coroutines `1.10.2`, AGP `9.1.1`, `minSdk 24`, `targetSdk 36`.
- **Permissions**: `VIBRATE`, `POST_NOTIFICATIONS`, and optional `RECORD_AUDIO` (strictly for on-device Voice Mode in Math Drop; no `INTERNET` permission).

```bash
# Build debug APK
./gradlew assembleDebug

# Run core generator, repository, backup & audio unit tests
./gradlew :app:testDebugUnitTest --tests "com.example.NumSparkRepositoryTest" --tests "com.example.MathQuestionGeneratorTest" --tests "com.example.SpokenNumberParserAndTarget24Test" --tests "com.example.ExampleUnitTest"
```
