package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * 100% Offline studio-grade procedural sound effects & mascot voice engine for NavyMaths.
 * - Uses Android's low-latency [SoundPool] backed by procedurally generated 44.1 kHz WAV clips
 *   cached in app cacheDir for instant, polyphonic, zero-cutoff playback across all devices.
 * - Features 6 unique mascot signature voices & bespoke mascot unlock fanfares, plus mode-specific
 *   cues for Speed Sprint, Quests, Arcade Games, and Studio unlocks.
 * - Automatically ducks [MusicEngine] during major fanfares and supports independent SFX volume
 *   & mascot voice controls.
 */
object SoundEffectEngine {
    private const val SAMPLE_RATE = 44100
    private const val CACHE_DIR_NAME = "numspark_sfx_v3"
    private const val MAX_FALLBACK_VOICES = 4

    private val initExecutor = Executors.newSingleThreadExecutor()
    private val fallbackExecutor = Executors.newFixedThreadPool(MAX_FALLBACK_VOICES)
    private val activeFallbackVoices = AtomicInteger(0)
    private val lastTapAtMs = AtomicLong(0L)
    private val tapCounter = AtomicInteger(0)
    private val initialized = AtomicBoolean(false)

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var sfxVolume: Float = 0.85f

    @Volatile
    var mascotVoicesEnabled: Boolean = true

    @Volatile
    private var soundPool: SoundPool? = null

    private val clipIds = ConcurrentHashMap<String, Int>()
    private val loadedSampleIds = ConcurrentHashMap.newKeySet<Int>()

    private val comboScale = doubleArrayOf(
        523.25, 587.33, 659.25, 783.99, 880.0, 1046.5, 1174.66, 1318.5
    )

    private val mascotIds = listOf(
        "mascot_pip",
        "mascot_mochi",
        "mascot_kibo",
        "mascot_astro",
        "mascot_bloop",
        "mascot_pebble"
    )

    private enum class Timbre {
        BELL,      // Clean warm Rhodes/bell harmonics
        SPARK,     // Bright electric FM shimmer (Pip)
        HARP,      // Soft celesta/harp decay (Mochi)
        WOOD,      // Warm hollow wooden marimba/owl flute (Kibo)
        LIQUID,    // Shimmering bubbly glass-bell (Lumi)
        CHIPTUNE,  // Crisp 8-bit retro square/pulse (Byte)
        SCIFI      // Metallic arc-reactor synth brass/chime (Aero)
    }

    fun bindContext(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        initExecutor.execute {
            try {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()

                val pool = SoundPool.Builder()
                    .setMaxStreams(10)
                    .setAudioAttributes(attrs)
                    .build()

                pool.setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) {
                        loadedSampleIds.add(sampleId)
                    }
                }
                soundPool = pool

                val dir = File(appContext.cacheDir, CACHE_DIR_NAME).apply { mkdirs() }

                // Core UI & gameplay clips
                preloadClip(pool, dir, "tap") { synthTap() }
                preloadClip(pool, dir, "lesson_step") { synthLessonStep() }
                comboScale.indices.forEach { idx ->
                    preloadClip(pool, dir, "correct_$idx") { synthCorrect(idx) }
                }
                preloadClip(pool, dir, "duel_p1") { synthDuelPoint(true) }
                preloadClip(pool, dir, "duel_p2") { synthDuelPoint(false) }
                preloadClip(pool, dir, "tick_normal") { synthCountdownTick(false) }
                preloadClip(pool, dir, "tick_urgent") { synthCountdownTick(true) }
                preloadClip(pool, dir, "fever") { synthFever() }
                preloadClip(pool, dir, "tier_up") { synthTierUp() }
                preloadClip(pool, dir, "wrong") { synthWrong() }
                preloadClip(pool, dir, "retry_soft") { synthRetrySoft() }
                preloadClip(pool, dir, "pause") { synthPause() }
                preloadClip(pool, dir, "resume") { synthResume() }

                // Mode-specific cues (Speed Sprint, Quests, Arcade Games, Economy)
                preloadClip(pool, dir, "sprint_start") { synthSprintStart() }
                preloadClip(pool, dir, "quest_start") { synthQuestStart() }
                preloadClip(pool, dir, "block_blast") { synthBlockBlast(false) }
                preloadClip(pool, dir, "block_golden") { synthBlockBlast(true) }
                preloadClip(pool, dir, "heart_lost") { synthHeartLost() }
                for (step in 0..4) {
                    preloadClip(pool, dir, "matrix_$step") { synthMatrixSelect(step) }
                }
                preloadClip(pool, dir, "coin_sparkle") { synthCoinSparkle() }
                preloadClip(pool, dir, "purchase") { synthPurchase() }
                preloadClip(pool, dir, "equip") { synthEquip() }
                for (star in 1..3) {
                    preloadClip(pool, dir, "star_$star") { synthStarEarned(star) }
                }

                // Celebration & fanfare clips
                preloadClip(pool, dir, "chest_open") { synthChestOpen() }
                preloadClip(pool, dir, "streak_milestone") { synthStreakMilestone() }
                preloadClip(pool, dir, "victory") { synthVictory() }
                preloadClip(pool, dir, "unlock_fanfare") { synthUnlockFanfare() }

                // 6 Bespoke Mascot Voices (3 varied expressions each) + 6 Signature Unlock Fanfares
                for (id in mascotIds) {
                    for (variant in 0..2) {
                        preloadClip(pool, dir, "voice_${id}_$variant") { synthMascotVoice(id, variant) }
                    }
                    preloadClip(pool, dir, "unlock_$id") { synthMascotUnlockFanfare(id) }
                }
            } catch (_: Throwable) {
                initialized.set(false)
            }
        }
    }

    private fun preloadClip(
        pool: SoundPool,
        dir: File,
        key: String,
        synth: () -> ShortArray
    ) {
        try {
            val file = File(dir, "$key.wav")
            if (!file.exists() || file.length() < 64L) {
                val pcm = synth()
                writeWavFile(file, pcm)
            }
            val sampleId = pool.load(file.absolutePath, 1)
            if (sampleId > 0) {
                clipIds[key] = sampleId
            }
        } catch (_: Throwable) {
            // Fallback handles unloaded clips seamlessly
        }
    }

    // ---- Public Sound Trigger API ----

    fun playTap() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        val prev = lastTapAtMs.get()
        if (now - prev < 22L || !lastTapAtMs.compareAndSet(prev, now)) return
        val subtlePitch = 0.97f + (tapCounter.incrementAndGet() % 4) * 0.02f
        playClip(key = "tap", priority = 1, droppable = true, rate = subtlePitch) { synthTap() }
    }

    fun playLessonStep() {
        if (!enabled) return
        playClip(key = "lesson_step", priority = 2, droppable = true) { synthLessonStep() }
    }

    fun playSprintStart() {
        if (!enabled) return
        playClip(key = "sprint_start", priority = 4) { synthSprintStart() }
    }

    fun playQuestStart() {
        if (!enabled) return
        playClip(key = "quest_start", priority = 4) { synthQuestStart() }
    }

    fun playCorrect(combo: Int = 1) {
        if (!enabled) return
        val idx = (combo - 1).coerceIn(0, comboScale.lastIndex)
        playClip(key = "correct_$idx", priority = 3) { synthCorrect(idx) }
    }

    fun playTierUp() {
        if (!enabled) return
        MusicEngine.duckBriefly(650L)
        playClip(key = "tier_up", priority = 5) { synthTierUp() }
    }

    fun playDuelPoint(playerOne: Boolean) {
        if (!enabled) return
        val key = if (playerOne) "duel_p1" else "duel_p2"
        playClip(key = key, priority = 3) { synthDuelPoint(playerOne) }
    }

    fun playCountdownTick(urgent: Boolean = false) {
        if (!enabled) return
        val key = if (urgent) "tick_urgent" else "tick_normal"
        playClip(key = key, priority = 2, droppable = true) { synthCountdownTick(urgent) }
    }

    fun playFever() {
        if (!enabled) return
        playClip(key = "fever", priority = 4) { synthFever() }
    }

    fun playRetrySoft() {
        if (!enabled) return
        playClip(key = "retry_soft", priority = 3) { synthRetrySoft() }
    }

    fun playWrong() {
        if (!enabled) return
        playClip(key = "wrong", priority = 3) { synthWrong() }
    }

    fun playHeartLost() {
        if (!enabled) return
        playClip(key = "heart_lost", priority = 4) { synthHeartLost() }
    }

    fun playBlockBlast(isGolden: Boolean = false) {
        if (!enabled) return
        val key = if (isGolden) "block_golden" else "block_blast"
        playClip(key = key, priority = 4) { synthBlockBlast(isGolden) }
    }

    fun playMatrixSelect(step: Int = 0) {
        if (!enabled) return
        val clamped = step.coerceIn(0, 4)
        playClip(key = "matrix_$clamped", priority = 2, droppable = true) { synthMatrixSelect(clamped) }
    }

    fun playCoinSparkle() {
        if (!enabled) return
        playClip(key = "coin_sparkle", priority = 4) { synthCoinSparkle() }
    }

    fun playPurchase() {
        if (!enabled) return
        playClip(key = "purchase", priority = 4) { synthPurchase() }
    }

    fun playEquip() {
        if (!enabled) return
        playClip(key = "equip", priority = 3) { synthEquip() }
    }

    fun playStarEarned(starIndex: Int = 1) {
        if (!enabled) return
        val clamped = starIndex.coerceIn(1, 3)
        playClip(key = "star_$clamped", priority = 4) { synthStarEarned(clamped) }
    }

    fun playPause() {
        if (!enabled) return
        playClip(key = "pause", priority = 2) { synthPause() }
    }

    fun playResume() {
        if (!enabled) return
        playClip(key = "resume", priority = 2) { synthResume() }
    }

    /**
     * Plays a bespoke voice/chime tailored to the specific mascot ([mascotId]),
     * cycling through 3 unique expressive variations so tapping a companion feels alive!
     */
    fun playMascotJoy(variant: Int = 0, mascotId: String? = null) {
        if (!enabled || !mascotVoicesEnabled) return
        val resolvedId = if (mascotId != null && mascotId in mascotIds) mascotId else "mascot_pip"
        val v = Math.floorMod(variant, 3)
        playClip(key = "voice_${resolvedId}_$v", priority = 4) { synthMascotVoice(resolvedId, v) }
    }

    /**
     * Plays a signature celebratory reveal fanfare tailored specifically to the unlocked mascot!
     */
    fun playMascotUnlockFanfare(mascotId: String) {
        if (!enabled) return
        MusicEngine.duckBriefly(1400L)
        val resolvedId = if (mascotId in mascotIds) mascotId else "mascot_pip"
        playClip(key = "unlock_$resolvedId", priority = 6) { synthMascotUnlockFanfare(resolvedId) }
    }

    fun playChestOpen() {
        if (!enabled) return
        MusicEngine.duckBriefly(1100L)
        playClip(key = "chest_open", priority = 5) { synthChestOpen() }
    }

    fun playStreakMilestone() {
        if (!enabled) return
        MusicEngine.duckBriefly(1000L)
        playClip(key = "streak_milestone", priority = 5) { synthStreakMilestone() }
    }

    fun playVictory() {
        if (!enabled) return
        MusicEngine.duckBriefly(1100L)
        playClip(key = "victory", priority = 5) { synthVictory() }
    }

    fun playUnlockFanfare() {
        if (!enabled) return
        MusicEngine.duckBriefly(1200L)
        playClip(key = "unlock_fanfare", priority = 6) { synthUnlockFanfare() }
    }

    private fun playClip(
        key: String,
        priority: Int,
        droppable: Boolean = false,
        rate: Float = 1.0f,
        fallbackSynth: () -> ShortArray
    ) {
        if (!enabled) return
        val vol = sfxVolume.coerceIn(0f, 1f)
        if (vol <= 0.005f) return

        val pool = soundPool
        val sampleId = clipIds[key]
        if (pool != null && sampleId != null && loadedSampleIds.contains(sampleId)) {
            try {
                val streamId = pool.play(sampleId, vol, vol, priority, 0, rate.coerceIn(0.85f, 1.15f))
                if (streamId != 0) return
            } catch (_: Throwable) {
                // Fall through to AudioTrack stream fallback
            }
        }
        playViaStreamFallback(droppable = droppable, volume = vol, synth = fallbackSynth)
    }

    private fun playViaStreamFallback(droppable: Boolean, volume: Float, synth: () -> ShortArray) {
        if (droppable && activeFallbackVoices.get() >= MAX_FALLBACK_VOICES - 1) return
        if (activeFallbackVoices.get() >= MAX_FALLBACK_VOICES) return
        try {
            activeFallbackVoices.incrementAndGet()
            fallbackExecutor.execute {
                try {
                    if (!enabled) return@execute
                    val raw = synth()
                    val scaled = if (volume < 0.99f) {
                        ShortArray(raw.size) { i -> (raw[i] * volume).toInt().toShort() }
                    } else raw
                    writePcmStreaming(scaled)
                } catch (_: Throwable) {
                    // Fail silently on headless/no-audio environments
                } finally {
                    activeFallbackVoices.decrementAndGet()
                }
            }
        } catch (_: Throwable) {
            activeFallbackVoices.decrementAndGet()
        }
    }

    // ---- Bespoke Mascot Voices & Unlock Fanfares ----

    private fun synthMascotVoice(mascotId: String, variant: Int): ShortArray {
        return when (mascotId) {
            // Pip (Electric Spark Cat): Zippy bright FM electric chirps!
            "mascot_pip" -> when (variant) {
                0 -> synthesizeNotes(listOf(880.0 to 42, 1174.66 to 48, 1567.98 to 88), gain = 0.62, timbre = Timbre.SPARK)
                1 -> synthesizeSweep(startHz = 740.0, endHz = 1480.0, durationMs = 115, gain = 0.58, timbre = Timbre.SPARK)
                else -> synthesizeNotes(listOf(987.77 to 40, 1318.51 to 44, 1760.0 to 90), gain = 0.60, timbre = Timbre.SPARK)
            }
            // Mochi (Cloud Fox): Soft dreamy pastel harp & sakura celesta!
            "mascot_mochi" -> when (variant) {
                0 -> synthesizeChordArpeggio(listOf(659.25, 783.99, 987.77, 1318.51), stepMs = 46, tailMs = 200, gain = 0.60, timbre = Timbre.HARP)
                1 -> synthesizeChordArpeggio(listOf(587.33, 739.99, 880.0, 1174.66), stepMs = 48, tailMs = 210, gain = 0.58, timbre = Timbre.HARP)
                else -> synthesizeNotes(listOf(783.99 to 65, 987.77 to 75, 1174.66 to 125), gain = 0.58, timbre = Timbre.HARP)
            }
            // Kibo (Wisdom Owl): Warm wooden marimba + gentle resonant owl-hoot fifths!
            "mascot_kibo" -> when (variant) {
                0 -> synthesizeNotes(listOf(440.0 to 72, 659.25 to 110), gain = 0.66, timbre = Timbre.WOOD)
                1 -> synthesizeNotes(listOf(523.25 to 60, 392.0 to 58, 587.33 to 115), gain = 0.64, timbre = Timbre.WOOD)
                else -> synthesizeChordArpeggio(listOf(392.0, 493.88, 587.33, 783.99), stepMs = 54, tailMs = 175, gain = 0.64, timbre = Timbre.WOOD)
            }
            // Lumi (Neon Axolotl): Shimmering aquatic bubble-pop & glass lagoon chimes!
            "mascot_astro" -> when (variant) {
                0 -> synthesizeChordArpeggio(listOf(698.46, 880.0, 1046.5, 1396.91), stepMs = 42, tailMs = 190, gain = 0.62, timbre = Timbre.LIQUID)
                1 -> synthesizeSweep(startHz = 520.0, endHz = 1240.0, durationMs = 125, gain = 0.58, timbre = Timbre.LIQUID)
                else -> synthesizeNotes(listOf(783.99 to 54, 1046.5 to 58, 1318.51 to 105), gain = 0.60, timbre = Timbre.LIQUID)
            }
            // Byte (8-Bit Retro Bot): Crisp NES/GameBoy chiptune coin & power-up chirps!
            "mascot_bloop" -> when (variant) {
                0 -> synthesizeNotes(listOf(987.77 to 52, 1318.51 to 112), gain = 0.54, timbre = Timbre.CHIPTUNE)
                1 -> synthesizeNotes(listOf(523.25 to 42, 659.25 to 42, 783.99 to 42, 1046.5 to 95), gain = 0.54, timbre = Timbre.CHIPTUNE)
                else -> synthesizeNotes(listOf(659.25 to 46, 783.99 to 46, 1318.51 to 50, 1046.5 to 95), gain = 0.54, timbre = Timbre.CHIPTUNE)
            }
            // Aero (Arc-Suit Hero): Sleek sci-fi arc-reactor charge hum + supersonic repulsor chime!
            "mascot_pebble" -> when (variant) {
                0 -> synthesizeSweep(startHz = 320.0, endHz = 1280.0, durationMs = 155, gain = 0.64, timbre = Timbre.SCIFI)
                1 -> synthesizeChordArpeggio(listOf(440.0, 659.25, 880.0, 1318.51), stepMs = 40, tailMs = 195, gain = 0.66, timbre = Timbre.SCIFI)
                else -> synthesizeNotes(listOf(587.33 to 52, 880.0 to 58, 1174.66 to 118), gain = 0.64, timbre = Timbre.SCIFI)
            }
            else -> synthesizeNotes(listOf(660.0 to 56, 880.0 to 92), gain = 0.60, timbre = Timbre.BELL)
        }
    }

    private fun synthMascotUnlockFanfare(mascotId: String): ShortArray {
        return when (mascotId) {
            "mascot_pip" -> synthesizeChordArpeggio(
                freqs = listOf(523.25, 659.25, 783.99, 1046.5, 1318.51, 1567.98, 2093.0),
                stepMs = 48,
                tailMs = 280,
                gain = 0.74,
                timbre = Timbre.SPARK
            )
            "mascot_mochi" -> synthesizeChordArpeggio(
                freqs = listOf(523.25, 659.25, 783.99, 987.77, 1174.66, 1567.98),
                stepMs = 62,
                tailMs = 340,
                gain = 0.72,
                timbre = Timbre.HARP
            )
            "mascot_kibo" -> synthesizeChordArpeggio(
                freqs = listOf(392.0, 493.88, 587.33, 783.99, 987.77, 1174.66),
                stepMs = 64,
                tailMs = 300,
                gain = 0.76,
                timbre = Timbre.WOOD
            )
            "mascot_astro" -> synthesizeChordArpeggio(
                freqs = listOf(587.33, 739.99, 880.0, 1108.73, 1318.51, 1760.0),
                stepMs = 56,
                tailMs = 320,
                gain = 0.74,
                timbre = Timbre.LIQUID
            )
            "mascot_bloop" -> synthesizeChordArpeggio(
                freqs = listOf(523.25, 659.25, 783.99, 1046.5, 783.99, 1046.5, 1567.98),
                stepMs = 52,
                tailMs = 260,
                gain = 0.62,
                timbre = Timbre.CHIPTUNE
            )
            "mascot_pebble" -> synthesizeChordArpeggio(
                freqs = listOf(329.63, 440.0, 587.33, 659.25, 880.0, 1174.66, 1318.51),
                stepMs = 54,
                tailMs = 340,
                gain = 0.76,
                timbre = Timbre.SCIFI
            )
            else -> synthUnlockFanfare()
        }
    }

    // ---- Mode & UI Procedural Waveform Presets (44.1 kHz, clean punchy headroom) ----

    private fun synthTap(): ShortArray =
        synthesizeSweep(startHz = 860.0, endHz = 510.0, durationMs = 34, gain = 0.46, timbre = Timbre.BELL)

    private fun synthLessonStep(): ShortArray =
        synthesizeNotes(notes = listOf(659.25 to 46, 880.0 to 72), gain = 0.54, timbre = Timbre.HARP)

    private fun synthSprintStart(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(440.0, 554.37, 659.25, 880.0),
            stepMs = 44,
            tailMs = 155,
            gain = 0.66,
            timbre = Timbre.SPARK
        )

    private fun synthQuestStart(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(523.25, 659.25, 783.99, 1046.5),
            stepMs = 56,
            tailMs = 200,
            gain = 0.66,
            timbre = Timbre.WOOD
        )

    private fun synthCorrect(idx: Int): ShortArray {
        val note = comboScale[idx.coerceIn(0, comboScale.lastIndex)]
        return synthesizeNotes(notes = listOf(note to 64, (note * 1.25) to 108), gain = 0.62, timbre = Timbre.BELL)
    }

    private fun synthTierUp(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(587.33, 739.99, 880.0, 1174.66, 1479.98),
            stepMs = 46,
            tailMs = 210,
            gain = 0.72,
            timbre = Timbre.SPARK
        )

    private fun synthDuelPoint(playerOne: Boolean): ShortArray {
        val notes = if (playerOne) {
            listOf(587.33 to 58, 880.0 to 94)
        } else {
            listOf(523.25 to 58, 783.99 to 94)
        }
        return synthesizeNotes(notes = notes, gain = 0.62, timbre = Timbre.BELL)
    }

    private fun synthCountdownTick(urgent: Boolean): ShortArray = if (urgent) {
        synthesizeSweep(startHz = 1046.5, endHz = 784.0, durationMs = 52, gain = 0.56, timbre = Timbre.WOOD)
    } else {
        synthesizeSweep(startHz = 700.0, endHz = 520.0, durationMs = 40, gain = 0.46, timbre = Timbre.WOOD)
    }

    private fun synthFever(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(659.25, 783.99, 1046.5, 1318.5),
            stepMs = 46,
            tailMs = 175,
            gain = 0.70,
            timbre = Timbre.SPARK
        )

    private fun synthRetrySoft(): ShortArray =
        synthesizeNotes(listOf(330.0 to 46, 277.18 to 68), gain = 0.50, timbre = Timbre.WOOD)

    private fun synthWrong(): ShortArray =
        synthesizeSweep(startHz = 260.0, endHz = 136.0, durationMs = 148, gain = 0.58, timbre = Timbre.BELL)

    private fun synthHeartLost(): ShortArray =
        synthesizeNotes(listOf(293.66 to 68, 220.0 to 125), gain = 0.64, timbre = Timbre.SCIFI)

    private fun synthBlockBlast(isGolden: Boolean): ShortArray = if (isGolden) {
        synthesizeChordArpeggio(
            freqs = listOf(783.99, 987.77, 1174.66, 1567.98, 1975.53),
            stepMs = 36,
            tailMs = 210,
            gain = 0.70,
            timbre = Timbre.LIQUID
        )
    } else {
        synthesizeNotes(listOf(783.99 to 44, 1174.66 to 88), gain = 0.62, timbre = Timbre.SPARK)
    }

    private fun synthMatrixSelect(step: Int): ShortArray {
        val pentatonic = doubleArrayOf(587.33, 659.25, 783.99, 880.0, 1046.5)
        val hz = pentatonic[step.coerceIn(0, pentatonic.lastIndex)]
        return synthesizeNotes(listOf(hz to 72), gain = 0.54, timbre = Timbre.LIQUID)
    }

    private fun synthCoinSparkle(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(1046.5, 1318.51, 1567.98, 2093.0),
            stepMs = 38,
            tailMs = 180,
            gain = 0.64,
            timbre = Timbre.HARP
        )

    private fun synthPurchase(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(659.25, 880.0, 1174.66, 1318.51),
            stepMs = 44,
            tailMs = 195,
            gain = 0.68,
            timbre = Timbre.BELL
        )

    private fun synthEquip(): ShortArray =
        synthesizeNotes(listOf(587.33 to 44, 880.0 to 82), gain = 0.58, timbre = Timbre.SCIFI)

    private fun synthStarEarned(starIndex: Int): ShortArray = when (starIndex) {
        1 -> synthesizeNotes(listOf(783.99 to 56, 1046.5 to 110), gain = 0.64, timbre = Timbre.HARP)
        2 -> synthesizeNotes(listOf(880.0 to 56, 1174.66 to 115), gain = 0.66, timbre = Timbre.HARP)
        else -> synthesizeChordArpeggio(listOf(1046.5, 1318.51, 1567.98), stepMs = 44, tailMs = 190, gain = 0.70, timbre = Timbre.HARP)
    }

    private fun synthPause(): ShortArray =
        synthesizeNotes(listOf(520.0 to 48, 390.0 to 72), gain = 0.50, timbre = Timbre.BELL)

    private fun synthResume(): ShortArray =
        synthesizeNotes(listOf(390.0 to 48, 587.33 to 78), gain = 0.52, timbre = Timbre.BELL)

    private fun synthChestOpen(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(523.25, 659.25, 783.99, 1046.5, 1318.5, 1567.98),
            stepMs = 52,
            tailMs = 250,
            gain = 0.74,
            timbre = Timbre.HARP
        )

    private fun synthStreakMilestone(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(587.33, 739.99, 880.0, 1174.66, 1479.98),
            stepMs = 54,
            tailMs = 230,
            gain = 0.72,
            timbre = Timbre.SPARK
        )

    private fun synthVictory(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(523.25, 659.25, 783.99, 1046.5, 1318.51),
            stepMs = 64,
            tailMs = 260,
            gain = 0.74,
            timbre = Timbre.BELL
        )

    private fun synthUnlockFanfare(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(523.25, 659.25, 783.99, 987.77, 1046.5, 1318.51),
            stepMs = 58,
            tailMs = 290,
            gain = 0.76,
            timbre = Timbre.HARP
        )

    // ---- Rich Multi-Timbre DSP Synthesizers (44.1 kHz, click-free attack/release) ----

    private fun sampleWave(baseAngle: Double, t: Double, timbre: Timbre): Double {
        return when (timbre) {
            Timbre.BELL -> 0.70 * sin(baseAngle) +
                0.22 * sin(baseAngle * 2.0) +
                0.08 * sin(baseAngle * 3.0)
            Timbre.SPARK -> {
                val fm = sin(baseAngle * 2.0) * 0.65 * exp(-7.0 * t)
                0.66 * sin(baseAngle + fm) +
                    0.24 * sin(baseAngle * 2.0) +
                    0.10 * sin(baseAngle * 4.0)
            }
            Timbre.HARP -> {
                val shimmer = exp(-5.0 * t)
                0.76 * sin(baseAngle) +
                    0.16 * shimmer * sin(baseAngle * 2.0) +
                    0.08 * shimmer * sin(baseAngle * 3.0)
            }
            Timbre.WOOD -> {
                val knock = exp(-18.0 * t)
                0.82 * sin(baseAngle) +
                    0.12 * knock * sin(baseAngle * 3.98) +
                    0.06 * sin(baseAngle * 2.0)
            }
            Timbre.LIQUID -> {
                val wobble = 0.25 * sin(baseAngle * 0.04) * exp(-2.5 * t)
                0.70 * sin(baseAngle + wobble) +
                    0.22 * sin(baseAngle * 2.01) +
                    0.08 * sin(baseAngle * 3.0)
            }
            Timbre.CHIPTUNE -> {
                // Clean band-limited NES pulse wave (crisp & nostalgic, zero aliasing)
                0.62 * sin(baseAngle) +
                    0.22 * sin(baseAngle * 3.0) +
                    0.12 * sin(baseAngle * 5.0) +
                    0.06 * sin(baseAngle * 7.0)
            }
            Timbre.SCIFI -> {
                // Sleek metallic harmonic overtones + subtle turbine shimmer
                val shimmer = exp(-4.5 * t)
                0.58 * sin(baseAngle) +
                    0.24 * sin(baseAngle * 1.5) * shimmer +
                    0.18 * sin(baseAngle * 2.0) +
                    0.10 * sin(baseAngle * 3.0) * shimmer
            }
        }
    }

    private fun synthesizeSweep(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        gain: Double,
        timbre: Timbre = Timbre.BELL
    ): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count.coerceAtLeast(1)
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-3.8 * t) * (1.0 - exp(-50.0 * t)) * (1.0 - t * t * 0.15)
            val wave = sampleWave(phase, t, timbre)
            val sample = (tanh(wave * env * gain * 1.12) * Short.MAX_VALUE * 0.94).toInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthesizeNotes(
        notes: List<Pair<Double, Int>>,
        gain: Double,
        timbre: Timbre = Timbre.BELL
    ): ShortArray {
        val totalSamples = notes.sumOf { (SAMPLE_RATE * it.second) / 1000 }
        val out = ShortArray(totalSamples)
        var cursor = 0
        val decaySlope = when (timbre) {
            Timbre.HARP, Timbre.LIQUID -> 3.0
            Timbre.CHIPTUNE -> 2.4
            Timbre.WOOD -> 4.6
            else -> 3.8
        }
        for ((freq, durMs) in notes) {
            val count = (SAMPLE_RATE * durMs) / 1000
            val attackSamples = (SAMPLE_RATE * 0.004).coerceAtLeast(1.0)
            for (i in 0 until count) {
                val t = i.toDouble() / count.coerceAtLeast(1)
                val attack = (i.toDouble() / attackSamples).coerceAtMost(1.0)
                val release = if (t > 0.88) ((1.0 - t) / 0.12).coerceIn(0.0, 1.0) else 1.0
                val decay = exp(-decaySlope * t)
                val baseAngle = 2.0 * PI * freq * i / SAMPLE_RATE
                val wave = sampleWave(baseAngle, t, timbre)
                val sample = (tanh(wave * attack * decay * release * gain * 1.12) * Short.MAX_VALUE * 0.94).toInt()
                if (cursor < out.size) {
                    out[cursor++] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
        }
        return out
    }

    private fun synthesizeChordArpeggio(
        freqs: List<Double>,
        stepMs: Int,
        tailMs: Int,
        gain: Double,
        timbre: Timbre = Timbre.BELL
    ): ShortArray {
        if (freqs.isEmpty()) return ShortArray(0)
        val totalMs = stepMs * (freqs.size - 1) + tailMs
        val totalSamples = (SAMPLE_RATE * totalMs) / 1000
        val mix = DoubleArray(totalSamples)
        val stepSamples = (SAMPLE_RATE * stepMs) / 1000
        val noteLenSamples = (SAMPLE_RATE * tailMs) / 1000
        val attackSamples = (SAMPLE_RATE * 0.004).coerceAtLeast(1.0)
        val perVoiceGain = gain / 1.55
        val decaySlope = when (timbre) {
            Timbre.HARP, Timbre.LIQUID -> 2.6
            Timbre.CHIPTUNE -> 3.0
            else -> 3.2
        }

        freqs.forEachIndexed { idx, freq ->
            val start = idx * stepSamples
            val len = noteLenSamples.coerceAtMost(totalSamples - start)
            for (i in 0 until len) {
                val t = i.toDouble() / len.coerceAtLeast(1)
                val attack = (i.toDouble() / attackSamples).coerceAtMost(1.0)
                val decay = exp(-decaySlope * t)
                val baseAngle = 2.0 * PI * freq * i / SAMPLE_RATE
                val wave = sampleWave(baseAngle, t, timbre)
                mix[start + i] += wave * attack * decay * perVoiceGain
            }
        }

        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val softLimited = tanh(mix[i] * 1.10) * 0.95
            out[i] = (softLimited * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
    }

    // ---- Standard 44-byte RIFF/WAVE PCM16 Mono Writer for SoundPool ----

    private fun writeWavFile(target: File, pcm: ShortArray) {
        val dataBytes = pcm.size * 2
        val totalDataLen = dataBytes + 36
        val byteRate = SAMPLE_RATE * 2
        val baos = ByteArrayOutputStream(44 + dataBytes)

        fun writeAscii(s: String) {
            for (ch in s) baos.write(ch.code)
        }
        fun writeIntLE(v: Int) {
            baos.write(v and 0xFF)
            baos.write((v shr 8) and 0xFF)
            baos.write((v shr 16) and 0xFF)
            baos.write((v shr 24) and 0xFF)
        }
        fun writeShortLE(v: Int) {
            baos.write(v and 0xFF)
            baos.write((v shr 8) and 0xFF)
        }

        writeAscii("RIFF")
        writeIntLE(totalDataLen)
        writeAscii("WAVE")
        writeAscii("fmt ")
        writeIntLE(16)
        writeShortLE(1)
        writeShortLE(1)
        writeIntLE(SAMPLE_RATE)
        writeIntLE(byteRate)
        writeShortLE(2)
        writeShortLE(16)
        writeAscii("data")
        writeIntLE(dataBytes)

        for (s in pcm) {
            val v = s.toInt()
            baos.write(v and 0xFF)
            baos.write((v shr 8) and 0xFF)
        }

        FileOutputStream(target).use { fos ->
            fos.write(baos.toByteArray())
            fos.flush()
        }
    }

    // ---- Properly Drained AudioTrack MODE_STREAM Fallback ----

    private fun writePcmStreaming(pcm: ShortArray) {
        if (pcm.isEmpty()) return
        val minBufRaw = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBufRaw <= 0) return
        val bufSize = maxOf(minBufRaw * 2, 4096)

        val tailPadSamples = (SAMPLE_RATE * 200) / 1000
        val padded = ShortArray(pcm.size + tailPadSamples)
        pcm.copyInto(padded)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            try {
                track.release()
            } catch (_: Throwable) {
            }
            return
        }

        try {
            track.play()
            var offset = 0
            while (offset < padded.size) {
                val written = track.write(padded, offset, padded.size - offset, AudioTrack.WRITE_BLOCKING)
                if (written <= 0) break
                offset += written
            }
            Thread.sleep(90L)
        } finally {
            try {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.release()
            } catch (_: Throwable) {
            }
        }
    }
}
