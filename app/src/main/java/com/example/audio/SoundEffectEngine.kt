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
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * 5 Distinct global Sound Effect Packs that transform every tap, answer chime, combo,
 * countdown tick, quest star, arcade blast, and victory fanfare across the entire app.
 */
enum class SoundPackPreset(
    val id: String,
    val label: String,
    val subtitle: String
) {
    CRYSTAL("crystal", "Crystal", "Warm glass bells & crisp chimes"),
    ARCADE("arcade", "8-Bit", "Retro chiptune blips & power-ups"),
    WOOD("wood", "Bamboo", "Warm marimba & tactile wood clicks"),
    CYBER("cyber", "Cyber", "Sleek sci-fi synth & laser locks"),
    MINIMAL("minimal", "Minimal", "Soft low-profile focus pops");

    companion object {
        fun fromId(id: String?): SoundPackPreset =
            entries.firstOrNull { it.id == id } ?: CRYSTAL
    }
}

/**
 * 100% Offline studio-grade procedural sound effects & expressive mascot voice engine for NavyMaths.
 * - Supports 5 global [SoundPackPreset] themes applied everywhere across the app.
 * - Features expressive multi-syllable pitch-gliding mascot voices & bespoke unlock fanfares
 *   for all 6 mascots (Pip, Mochi, Kibo, Lumi, Byte, Aero).
 * - Uses low-latency [SoundPool] backed by cached 44.1 kHz WAV clips with automatic
 *   [AudioTrack.MODE_STREAM] fallback while a new pack warms up.
 */
object SoundEffectEngine {
    private const val SAMPLE_RATE = 44100
    private const val CACHE_DIR_NAME = "numspark_sfx_v4"
    private const val MAX_FALLBACK_VOICES = 4

    private val initExecutor = Executors.newSingleThreadExecutor()
    private val packLoadExecutor = Executors.newSingleThreadExecutor()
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
    var isForeground: Boolean = true

    @Volatile
    var currentPack: SoundPackPreset = SoundPackPreset.CRYSTAL
        private set

    @Volatile
    private var appCacheDir: File? = null

    @Volatile
    private var soundPool: SoundPool? = null

    private val clipIds = ConcurrentHashMap<String, Int>()
    private val loadedSampleIds = ConcurrentHashMap.newKeySet<Int>()
    private val loadedPacks = ConcurrentHashMap.newKeySet<String>()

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
        BELL,      // Warm Rhodes / glass bell
        SPARK,     // Bright FM shimmer
        HARP,      // Soft celesta / sakura harp
        WOOD,      // Hollow bamboo / marimba knock
        LIQUID,    // Resonant lagoon water-drop / glass
        CHIPTUNE,  // Crisp band-limited 8-bit pulse wave
        SCIFI,     // Sleek futuristic metallic synth / turbine
        SOFT_POP   // Gentle muted pillow sine pop
    }

    private data class ExpressiveSyllable(
        val startHz: Double,
        val endHz: Double,
        val durationMs: Int,
        val gapAfterMs: Int = 14,
        val timbre: Timbre = Timbre.BELL,
        val gain: Double = 0.68,
        val vibratoHz: Double = 0.0,
        val vibratoDepth: Double = 0.0,
        val flutterHz: Double = 0.0,
        val flutterDepth: Double = 0.0,
        val curveExp: Double = 1.0 // >1 for bubbly upward whip, <1 for fast scoop
    )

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
                    .setMaxStreams(12)
                    .setAudioAttributes(attrs)
                    .build()

                pool.setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) {
                        loadedSampleIds.add(sampleId)
                    }
                }
                soundPool = pool
                val dir = File(appContext.cacheDir, CACHE_DIR_NAME).apply { mkdirs() }
                appCacheDir = dir

                // Preload expressive Mascot Voices & Unlock Fanfares first
                for (id in mascotIds) {
                    for (variant in 0..2) {
                        preloadClip(pool, dir, "voice_${id}_$variant") { synthMascotVoice(id, variant) }
                    }
                    preloadClip(pool, dir, "unlock_$id") { synthMascotUnlockFanfare(id) }
                }

                // Preload active Sound Pack
                preloadPackInternal(pool, dir, currentPack)
            } catch (_: Throwable) {
                initialized.set(false)
            }
        }
    }

    fun onPause() {
        isForeground = false
        try {
            soundPool?.autoPause()
        } catch (_: Throwable) {
        }
    }

    fun onResume() {
        isForeground = true
        try {
            soundPool?.autoResume()
        } catch (_: Throwable) {
        }
    }

    fun setSoundPack(packId: String) {
        val next = SoundPackPreset.fromId(packId)
        if (currentPack == next && loadedPacks.contains(next.id)) return
        currentPack = next
        val pool = soundPool
        val dir = appCacheDir
        if (pool != null && dir != null && !loadedPacks.contains(next.id)) {
            packLoadExecutor.execute {
                preloadPackInternal(pool, dir, next)
            }
        }
    }

    private fun preloadPackInternal(pool: SoundPool, dir: File, pack: SoundPackPreset) {
        if (!loadedPacks.add(pack.id)) return
        try {
            val prefix = pack.id
            preloadClip(pool, dir, "${prefix}_tap") { synthTap(pack) }
            preloadClip(pool, dir, "${prefix}_lesson_step") { synthLessonStep(pack) }
            comboScale.indices.forEach { idx ->
                preloadClip(pool, dir, "${prefix}_correct_$idx") { synthCorrect(pack, idx) }
            }
            preloadClip(pool, dir, "${prefix}_duel_p1") { synthDuelPoint(pack, true) }
            preloadClip(pool, dir, "${prefix}_duel_p2") { synthDuelPoint(pack, false) }
            preloadClip(pool, dir, "${prefix}_tick_normal") { synthCountdownTick(pack, false) }
            preloadClip(pool, dir, "${prefix}_tick_urgent") { synthCountdownTick(pack, true) }
            preloadClip(pool, dir, "${prefix}_fever") { synthFever(pack) }
            preloadClip(pool, dir, "${prefix}_tier_up") { synthTierUp(pack) }
            preloadClip(pool, dir, "${prefix}_wrong") { synthWrong(pack) }
            preloadClip(pool, dir, "${prefix}_retry_soft") { synthRetrySoft(pack) }
            preloadClip(pool, dir, "${prefix}_pause") { synthPause(pack) }
            preloadClip(pool, dir, "${prefix}_resume") { synthResume(pack) }
            preloadClip(pool, dir, "${prefix}_sprint_start") { synthSprintStart(pack) }
            preloadClip(pool, dir, "${prefix}_quest_start") { synthQuestStart(pack) }
            preloadClip(pool, dir, "${prefix}_block_blast") { synthBlockBlast(pack, false) }
            preloadClip(pool, dir, "${prefix}_block_golden") { synthBlockBlast(pack, true) }
            preloadClip(pool, dir, "${prefix}_heart_lost") { synthHeartLost(pack) }
            for (step in 0..4) {
                preloadClip(pool, dir, "${prefix}_matrix_$step") { synthMatrixSelect(pack, step) }
            }
            preloadClip(pool, dir, "${prefix}_coin_sparkle") { synthCoinSparkle(pack) }
            preloadClip(pool, dir, "${prefix}_purchase") { synthPurchase(pack) }
            preloadClip(pool, dir, "${prefix}_equip") { synthEquip(pack) }
            for (star in 1..3) {
                preloadClip(pool, dir, "${prefix}_star_$star") { synthStarEarned(pack, star) }
            }
            preloadClip(pool, dir, "${prefix}_chest_open") { synthChestOpen(pack) }
            preloadClip(pool, dir, "${prefix}_streak_milestone") { synthStreakMilestone(pack) }
            preloadClip(pool, dir, "${prefix}_victory") { synthVictory(pack) }
            preloadClip(pool, dir, "${prefix}_unlock_fanfare") { synthUnlockFanfare(pack) }
        } catch (_: Throwable) {
            loadedPacks.remove(pack.id)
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
                writeWavFile(file, synth())
            }
            val sampleId = pool.load(file.absolutePath, 1)
            if (sampleId > 0) {
                clipIds[key] = sampleId
            }
        } catch (_: Throwable) {
            // AudioTrack fallback handles any uncached clip seamlessly
        }
    }

    // ---- Public Sound Trigger API ----

    fun playTap() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        val prev = lastTapAtMs.get()
        if (now - prev < 22L || !lastTapAtMs.compareAndSet(prev, now)) return
        val pack = currentPack
        val subtlePitch = 0.97f + (tapCounter.incrementAndGet() % 4) * 0.02f
        playPackClip(pack, "tap", priority = 1, droppable = true, rate = subtlePitch) { synthTap(pack) }
    }

    fun playLessonStep() {
        val pack = currentPack
        playPackClip(pack, "lesson_step", priority = 2, droppable = true) { synthLessonStep(pack) }
    }

    fun playSprintStart() {
        val pack = currentPack
        playPackClip(pack, "sprint_start", priority = 4) { synthSprintStart(pack) }
    }

    fun playQuestStart() {
        val pack = currentPack
        playPackClip(pack, "quest_start", priority = 4) { synthQuestStart(pack) }
    }

    fun playCorrect(combo: Int = 1) {
        val pack = currentPack
        val idx = (combo - 1).coerceIn(0, comboScale.lastIndex)
        playPackClip(pack, "correct_$idx", priority = 3) { synthCorrect(pack, idx) }
    }

    fun playTierUp() {
        val pack = currentPack
        playPackClip(pack, "tier_up", priority = 5) { synthTierUp(pack) }
    }

    fun playDuelPoint(playerOne: Boolean) {
        val pack = currentPack
        val key = if (playerOne) "duel_p1" else "duel_p2"
        playPackClip(pack, key, priority = 3) { synthDuelPoint(pack, playerOne) }
    }

    fun playCountdownTick(urgent: Boolean = false) {
        val pack = currentPack
        val key = if (urgent) "tick_urgent" else "tick_normal"
        playPackClip(pack, key, priority = 2, droppable = true) { synthCountdownTick(pack, urgent) }
    }

    fun playFever() {
        val pack = currentPack
        playPackClip(pack, "fever", priority = 4) { synthFever(pack) }
    }

    fun playRetrySoft() {
        val pack = currentPack
        playPackClip(pack, "retry_soft", priority = 3) { synthRetrySoft(pack) }
    }

    fun playWrong() {
        val pack = currentPack
        playPackClip(pack, "wrong", priority = 3) { synthWrong(pack) }
    }

    fun playHeartLost() {
        val pack = currentPack
        playPackClip(pack, "heart_lost", priority = 4) { synthHeartLost(pack) }
    }

    fun playBlockBlast(isGolden: Boolean = false) {
        val pack = currentPack
        val key = if (isGolden) "block_golden" else "block_blast"
        playPackClip(pack, key, priority = 4) { synthBlockBlast(pack, isGolden) }
    }

    fun playMatrixSelect(step: Int = 0) {
        val pack = currentPack
        val clamped = step.coerceIn(0, 4)
        playPackClip(pack, "matrix_$clamped", priority = 2, droppable = true) { synthMatrixSelect(pack, clamped) }
    }

    fun playCoinSparkle() {
        val pack = currentPack
        playPackClip(pack, "coin_sparkle", priority = 4) { synthCoinSparkle(pack) }
    }

    fun playPurchase() {
        val pack = currentPack
        playPackClip(pack, "purchase", priority = 4) { synthPurchase(pack) }
    }

    fun playEquip() {
        val pack = currentPack
        playPackClip(pack, "equip", priority = 3) { synthEquip(pack) }
    }

    fun playStarEarned(starIndex: Int = 1) {
        val pack = currentPack
        val clamped = starIndex.coerceIn(1, 3)
        playPackClip(pack, "star_$clamped", priority = 4) { synthStarEarned(pack, clamped) }
    }

    fun playPause() {
        val pack = currentPack
        playPackClip(pack, "pause", priority = 2) { synthPause(pack) }
    }

    fun playResume() {
        val pack = currentPack
        playPackClip(pack, "resume", priority = 2) { synthResume(pack) }
    }

    /**
     * Plays a vibrant, expressive multi-syllable character vocalization unique to [mascotId].
     */
    fun playMascotJoy(variant: Int = 0, mascotId: String? = null) {
        if (!enabled || !mascotVoicesEnabled) return
        val resolvedId = if (mascotId != null && mascotId in mascotIds) mascotId else "mascot_pip"
        val v = Math.floorMod(variant, 3)
        playClip(key = "voice_${resolvedId}_$v", priority = 5) { synthMascotVoice(resolvedId, v) }
    }

    fun playMascotUnlockFanfare(mascotId: String) {
        if (!enabled) return
        val resolvedId = if (mascotId in mascotIds) mascotId else "mascot_pip"
        playClip(key = "unlock_$resolvedId", priority = 6) { synthMascotUnlockFanfare(resolvedId) }
    }

    fun playChestOpen() {
        val pack = currentPack
        playPackClip(pack, "chest_open", priority = 5) { synthChestOpen(pack) }
    }

    fun playStreakMilestone() {
        val pack = currentPack
        playPackClip(pack, "streak_milestone", priority = 5) { synthStreakMilestone(pack) }
    }

    fun playVictory() {
        val pack = currentPack
        playPackClip(pack, "victory", priority = 5) { synthVictory(pack) }
    }

    fun playUnlockFanfare() {
        val pack = currentPack
        playPackClip(pack, "unlock_fanfare", priority = 6) { synthUnlockFanfare(pack) }
    }

    fun playPackPreview(packId: String) {
        if (!enabled) return
        val pack = SoundPackPreset.fromId(packId)
        playPackClip(pack, "fever", priority = 5) { synthFever(pack) }
    }

    private fun playPackClip(
        pack: SoundPackPreset,
        clipKey: String,
        priority: Int,
        droppable: Boolean = false,
        rate: Float = 1.0f,
        fallbackSynth: () -> ShortArray
    ) {
        playClip(
            key = "${pack.id}_$clipKey",
            priority = priority,
            droppable = droppable,
            rate = rate,
            fallbackSynth = fallbackSynth
        )
    }

    private fun playClip(
        key: String,
        priority: Int,
        droppable: Boolean = false,
        rate: Float = 1.0f,
        fallbackSynth: () -> ShortArray
    ) {
        if (!enabled || !isForeground) return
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
                    if (!enabled || !isForeground) return@execute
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

    // ---- Expressive Multi-Syllable Mascot Signature Voices & Fanfares ----

    private fun synthMascotVoice(mascotId: String, variant: Int): ShortArray {
        return when (mascotId) {
            // 1. Pip (Electric Spark Cat): Cute expressive meow-chirps, cat purr-trills & electric sparkles!
            "mascot_pip" -> when (variant) {
                0 -> mixLayers(
                    // "Mrr-oww~pip!"
                    synthesizeSyllables(
                        listOf(
                            ExpressiveSyllable(480.0, 960.0, 74, gapAfterMs = 8, timbre = Timbre.SPARK, gain = 0.64, flutterHz = 30.0, flutterDepth = 0.25, curveExp = 0.8),
                            ExpressiveSyllable(960.0, 720.0, 92, gapAfterMs = 14, timbre = Timbre.BELL, gain = 0.66, vibratoHz = 12.0, vibratoDepth = 18.0),
                            ExpressiveSyllable(1174.66, 1760.0, 68, gapAfterMs = 0, timbre = Timbre.SPARK, gain = 0.56, curveExp = 1.4)
                        )
                    ),
                    synthesizeChordArpeggio(listOf(1046.5, 1318.51, 1567.98), stepMs = 58, tailMs = 160, gain = 0.30, timbre = Timbre.HARP),
                    delaySecondMs = 120
                )
                1 -> synthesizeSyllables(
                    // Excited double cat-chirp "Pip-PIP-whee!"
                    listOf(
                        ExpressiveSyllable(700.0, 1180.0, 62, gapAfterMs = 26, timbre = Timbre.SPARK, gain = 0.66, curveExp = 1.3),
                        ExpressiveSyllable(860.0, 1480.0, 68, gapAfterMs = 22, timbre = Timbre.SPARK, gain = 0.72, curveExp = 1.4),
                        ExpressiveSyllable(1318.51, 1661.22, 110, gapAfterMs = 0, timbre = Timbre.BELL, gain = 0.62, vibratoHz = 14.0, vibratoDepth = 22.0)
                    )
                )
                else -> mixLayers(
                    // Happy purr-trill ascending into electric chord
                    synthesizeSyllables(
                        listOf(
                            ExpressiveSyllable(380.0, 760.0, 135, gapAfterMs = 10, timbre = Timbre.BELL, gain = 0.68, flutterHz = 26.0, flutterDepth = 0.42),
                            ExpressiveSyllable(880.0, 1396.91, 95, gapAfterMs = 0, timbre = Timbre.SPARK, gain = 0.68, curveExp = 1.2)
                        )
                    ),
                    synthesizeChordArpeggio(listOf(783.99, 1046.5, 1318.51, 1567.98), stepMs = 34, tailMs = 180, gain = 0.42, timbre = Timbre.SPARK),
                    delaySecondMs = 135
                )
            }

            // 2. Mochi (Cloud Fox): Joyful fox "Yip-yip!" glides, warm coo & dreamy sakura celesta dust!
            "mascot_mochi" -> when (variant) {
                0 -> mixLayers(
                    synthesizeSyllables(
                        listOf(
                            ExpressiveSyllable(620.0, 1080.0, 66, gapAfterMs = 24, timbre = Timbre.HARP, gain = 0.66, curveExp = 1.2),
                            ExpressiveSyllable(740.0, 1320.0, 88, gapAfterMs = 16, timbre = Timbre.HARP, gain = 0.68, vibratoHz = 10.0, vibratoDepth = 16.0),
                            ExpressiveSyllable(1174.66, 987.77, 108, gapAfterMs = 0, timbre = Timbre.BELL, gain = 0.56)
                        )
                    ),
                    synthesizeChordArpeggio(listOf(783.99, 987.77, 1318.51, 1567.98), stepMs = 42, tailMs = 200, gain = 0.36, timbre = Timbre.HARP),
                    delaySecondMs = 95
                )
                1 -> synthesizeSyllables(
                    // Gentle fox coo-trill "Mmmm-wah!"
                    listOf(
                        ExpressiveSyllable(523.25, 659.25, 110, gapAfterMs = 16, timbre = Timbre.BELL, gain = 0.62, vibratoHz = 8.5, vibratoDepth = 14.0),
                        ExpressiveSyllable(698.46, 1174.66, 94, gapAfterMs = 12, timbre = Timbre.HARP, gain = 0.66, curveExp = 1.35),
                        ExpressiveSyllable(1046.5, 1046.5, 130, gapAfterMs = 0, timbre = Timbre.HARP, gain = 0.50, vibratoHz = 9.0, vibratoDepth = 12.0)
                    )
                )
                else -> mixLayers(
                    // Playful 4-step fox giggle cascade
                    synthesizeSyllables(
                        listOf(
                            ExpressiveSyllable(980.0, 1240.0, 48, gapAfterMs = 18, timbre = Timbre.HARP, gain = 0.62),
                            ExpressiveSyllable(860.0, 1120.0, 48, gapAfterMs = 18, timbre = Timbre.HARP, gain = 0.62),
                            ExpressiveSyllable(760.0, 1040.0, 48, gapAfterMs = 18, timbre = Timbre.HARP, gain = 0.60),
                            ExpressiveSyllable(880.0, 1480.0, 105, gapAfterMs = 0, timbre = Timbre.HARP, gain = 0.66, curveExp = 1.25)
                        )
                    ),
                    synthesizeChordArpeggio(listOf(659.25, 880.0, 1174.66, 1479.98), stepMs = 45, tailMs = 210, gain = 0.34, timbre = Timbre.HARP),
                    delaySecondMs = 110
                )
            }

            // 3. Kibo (Wisdom Owl): Warm resonant owl "Hoo... HOOO!" flute calls + wooden marimba rhythm!
            "mascot_kibo" -> when (variant) {
                0 -> mixLayers(
                    synthesizeSyllables(
                        listOf(
                            ExpressiveSyllable(415.0, 385.0, 92, gapAfterMs = 42, timbre = Timbre.WOOD, gain = 0.72, vibratoHz = 6.5, vibratoDepth = 7.0),
                            ExpressiveSyllable(440.0, 620.0, 74, gapAfterMs = 6, timbre = Timbre.WOOD, gain = 0.70, curveExp = 0.85),
                            ExpressiveSyllable(620.0, 560.0, 145, gapAfterMs = 0, timbre = Timbre.WOOD, gain = 0.72, vibratoHz = 7.5, vibratoDepth = 11.0)
                        )
                    ),
                    synthesizeNotes(listOf(392.0 to 56, 587.33 to 72), gain = 0.44, timbre = Timbre.WOOD),
                    delaySecondMs = 210
                )
                1 -> synthesizeSyllables(
                    // Feather-flutter owl trill "Brrr-hoot!"
                    listOf(
                        ExpressiveSyllable(493.88, 554.37, 120, gapAfterMs = 18, timbre = Timbre.WOOD, gain = 0.68, flutterHz = 22.0, flutterDepth = 0.45),
                        ExpressiveSyllable(440.0, 659.25, 130, gapAfterMs = 0, timbre = Timbre.WOOD, gain = 0.72, vibratoHz = 7.0, vibratoDepth = 10.0)
                    )
                )
                else -> mixLayers(
                    synthesizeSyllables(
                        listOf(
                            ExpressiveSyllable(523.25, 493.88, 72, gapAfterMs = 28, timbre = Timbre.WOOD, gain = 0.68),
                            ExpressiveSyllable(392.0, 392.0, 72, gapAfterMs = 26, timbre = Timbre.WOOD, gain = 0.68),
                            ExpressiveSyllable(587.33, 659.25, 135, gapAfterMs = 0, timbre = Timbre.WOOD, gain = 0.70, vibratoHz = 6.5, vibratoDepth = 9.0)
                        )
                    ),
                    synthesizeChordArpeggio(listOf(392.0, 493.88, 587.33, 783.99), stepMs = 48, tailMs = 190, gain = 0.42, timbre = Timbre.WOOD),
                    delaySecondMs = 140
                )
            }

            // 4. Lumi (Neon Axolotl): True underwater resonant bubble pops ("Blub-blub-POP!") + lagoon sparkle!
            "mascot_astro" -> when (variant) {
                0 -> mixLayers(
                    synthesizeSyllables(
                        listOf(
                            ExpressiveSyllable(340.0, 880.0, 56, gapAfterMs = 24, timbre = Timbre.LIQUID, gain = 0.68, curveExp = 2.4),
                            ExpressiveSyllable(460.0, 1180.0, 58, gapAfterMs = 22, timbre = Timbre.LIQUID, gain = 0.72, curveExp = 2.5),
                            ExpressiveSyllable(620.0, 1560.0, 66, gapAfterMs = 14, timbre = Timbre.LIQUID, gain = 0.74, curveExp = 2.6),
                            ExpressiveSyllable(1046.5, 1396.91, 110, gapAfterMs = 0, timbre = Timbre.HARP, gain = 0.56, vibratoHz = 11.0, vibratoDepth = 20.0)
                        )
                    ),
                    synthesizeChordArpeggio(listOf(880.0, 1108.73, 1318.51, 1760.0), stepMs = 40, tailMs = 180, gain = 0.34, timbre = Timbre.LIQUID),
                    delaySecondMs = 130
                )
                1 -> synthesizeSyllables(
                    // Buoyant aquatic "Wheee-bloop-pop!"
                    listOf(
                        ExpressiveSyllable(587.33, 1174.66, 115, gapAfterMs = 18, timbre = Timbre.LIQUID, gain = 0.68, vibratoHz = 13.0, vibratoDepth = 24.0, curveExp = 1.3),
                        ExpressiveSyllable(420.0, 1046.5, 56, gapAfterMs = 18, timbre = Timbre.LIQUID, gain = 0.70, curveExp = 2.4),
                        ExpressiveSyllable(660.0, 1620.0, 62, gapAfterMs = 0, timbre = Timbre.LIQUID, gain = 0.74, curveExp = 2.6)
                    )
                )
                else -> synthesizeChordArpeggio(
                    // 5-bubble Lydian crystal ripple + cheerful pop
                    freqs = listOf(587.33, 739.99, 880.0, 1108.73, 1318.51, 1760.0),
                    stepMs = 36,
                    tailMs = 200,
                    gain = 0.66,
                    timbre = Timbre.LIQUID
                ).let { ripple ->
                    mixLayers(
                        ripple,
                        synthesizeSyllables(listOf(ExpressiveSyllable(700.0, 1780.0, 65, gapAfterMs = 0, timbre = Timbre.LIQUID, gain = 0.68, curveExp = 2.5))),
                        delaySecondMs = 175
                    )
                }
            }

            // 5. Byte (8-Bit Retro Bot): Expressive R2-style chiptune chatter + NES power-up trills!
            "mascot_bloop" -> when (variant) {
                0 -> synthesizeSyllables(
                    // "Bleep-bloop-WHEE-coin!"
                    listOf(
                        ExpressiveSyllable(784.0, 1046.5, 48, gapAfterMs = 14, timbre = Timbre.CHIPTUNE, gain = 0.56, curveExp = 0.9),
                        ExpressiveSyllable(1174.66, 659.25, 56, gapAfterMs = 14, timbre = Timbre.CHIPTUNE, gain = 0.56),
                        ExpressiveSyllable(659.25, 1567.98, 86, gapAfterMs = 20, timbre = Timbre.CHIPTUNE, gain = 0.58, curveExp = 1.5),
                        ExpressiveSyllable(987.77, 987.77, 45, gapAfterMs = 0, timbre = Timbre.CHIPTUNE, gain = 0.56),
                        ExpressiveSyllable(1318.51, 1318.51, 110, gapAfterMs = 0, timbre = Timbre.CHIPTUNE, gain = 0.58)
                    )
                )
                1 -> synthesizeSyllables(
                    // Rapid 8-bit turbo trill laugh!
                    listOf(
                        ExpressiveSyllable(523.25, 523.25, 36, gapAfterMs = 6, timbre = Timbre.CHIPTUNE, gain = 0.54),
                        ExpressiveSyllable(659.25, 659.25, 36, gapAfterMs = 6, timbre = Timbre.CHIPTUNE, gain = 0.54),
                        ExpressiveSyllable(783.99, 783.99, 36, gapAfterMs = 6, timbre = Timbre.CHIPTUNE, gain = 0.54),
                        ExpressiveSyllable(1046.5, 1046.5, 36, gapAfterMs = 6, timbre = Timbre.CHIPTUNE, gain = 0.56),
                        ExpressiveSyllable(1318.51, 1318.51, 36, gapAfterMs = 6, timbre = Timbre.CHIPTUNE, gain = 0.56),
                        ExpressiveSyllable(1567.98, 2093.0, 110, gapAfterMs = 0, timbre = Timbre.CHIPTUNE, gain = 0.58, flutterHz = 28.0, flutterDepth = 0.35)
                    )
                )
                else -> synthesizeSyllables(
                    // Cheerful retro droid wobble
                    listOf(
                        ExpressiveSyllable(880.0, 1318.51, 64, gapAfterMs = 14, timbre = Timbre.CHIPTUNE, gain = 0.56, flutterHz = 32.0, flutterDepth = 0.4),
                        ExpressiveSyllable(1046.5, 587.33, 64, gapAfterMs = 14, timbre = Timbre.CHIPTUNE, gain = 0.56),
                        ExpressiveSyllable(783.99, 1567.98, 120, gapAfterMs = 0, timbre = Timbre.CHIPTUNE, gain = 0.58, vibratoHz = 16.0, vibratoDepth = 28.0)
                    )
                )
            }

            // 6. Aero (Arc-Suit Hero): Iconic Arc-Reactor turbine power-up + supersonic repulsor chime!
            "mascot_pebble" -> when (variant) {
                0 -> mixLayers(
                    synthesizeSyllables(
                        listOf(
                            ExpressiveSyllable(210.0, 1260.0, 185, gapAfterMs = 0, timbre = Timbre.SCIFI, gain = 0.68, curveExp = 1.65)
                        )
                    ),
                    synthesizeChordArpeggio(listOf(659.25, 987.77, 1318.51, 1975.53), stepMs = 28, tailMs = 210, gain = 0.60, timbre = Timbre.SCIFI),
                    delaySecondMs = 155
                )
                1 -> mixLayers(
                    // HUD lock-on "Bip-bip!" + supersonic repulsor sweep
                    synthesizeSyllables(
                        listOf(
                            ExpressiveSyllable(1174.66, 1174.66, 38, gapAfterMs = 28, timbre = Timbre.SCIFI, gain = 0.62),
                            ExpressiveSyllable(1479.98, 1479.98, 38, gapAfterMs = 24, timbre = Timbre.SCIFI, gain = 0.64),
                            ExpressiveSyllable(380.0, 1680.0, 140, gapAfterMs = 0, timbre = Timbre.SCIFI, gain = 0.72, curveExp = 1.55)
                        )
                    ),
                    synthesizeChordArpeggio(listOf(587.33, 880.0, 1174.66), stepMs = 30, tailMs = 190, gain = 0.48, timbre = Timbre.SPARK),
                    delaySecondMs = 150
                )
                else -> mixLayers(
                    // Heroic thruster burst + titanium triad salute
                    synthesizeSyllables(
                        listOf(
                            ExpressiveSyllable(160.0, 440.0, 110, gapAfterMs = 10, timbre = Timbre.SCIFI, gain = 0.64, flutterHz = 28.0, flutterDepth = 0.28),
                            ExpressiveSyllable(440.0, 880.0, 80, gapAfterMs = 0, timbre = Timbre.SCIFI, gain = 0.66)
                        )
                    ),
                    synthesizeChordArpeggio(listOf(440.0, 659.25, 880.0, 1318.51, 1760.0), stepMs = 38, tailMs = 240, gain = 0.58, timbre = Timbre.SCIFI),
                    delaySecondMs = 125
                )
            }

            else -> synthesizeNotes(listOf(660.0 to 56, 880.0 to 92), gain = 0.60, timbre = Timbre.BELL)
        }
    }

    private fun synthMascotUnlockFanfare(mascotId: String): ShortArray {
        return when (mascotId) {
            "mascot_pip" -> mixLayers(
                synthMascotVoice("mascot_pip", 0),
                synthesizeChordArpeggio(
                    freqs = listOf(523.25, 659.25, 783.99, 1046.5, 1318.51, 1567.98, 2093.0),
                    stepMs = 46,
                    tailMs = 300,
                    gain = 0.66,
                    timbre = Timbre.SPARK
                ),
                delaySecondMs = 140
            )
            "mascot_mochi" -> mixLayers(
                synthMascotVoice("mascot_mochi", 0),
                synthesizeChordArpeggio(
                    freqs = listOf(523.25, 659.25, 783.99, 987.77, 1174.66, 1567.98),
                    stepMs = 58,
                    tailMs = 340,
                    gain = 0.66,
                    timbre = Timbre.HARP
                ),
                delaySecondMs = 130
            )
            "mascot_kibo" -> mixLayers(
                synthMascotVoice("mascot_kibo", 0),
                synthesizeChordArpeggio(
                    freqs = listOf(392.0, 493.88, 587.33, 783.99, 987.77, 1174.66),
                    stepMs = 60,
                    tailMs = 310,
                    gain = 0.68,
                    timbre = Timbre.WOOD
                ),
                delaySecondMs = 160
            )
            "mascot_astro" -> mixLayers(
                synthMascotVoice("mascot_astro", 0),
                synthesizeChordArpeggio(
                    freqs = listOf(587.33, 739.99, 880.0, 1108.73, 1318.51, 1760.0),
                    stepMs = 52,
                    tailMs = 330,
                    gain = 0.66,
                    timbre = Timbre.LIQUID
                ),
                delaySecondMs = 140
            )
            "mascot_bloop" -> mixLayers(
                synthMascotVoice("mascot_bloop", 1),
                synthesizeChordArpeggio(
                    freqs = listOf(523.25, 659.25, 783.99, 1046.5, 783.99, 1046.5, 1567.98),
                    stepMs = 50,
                    tailMs = 260,
                    gain = 0.56,
                    timbre = Timbre.CHIPTUNE
                ),
                delaySecondMs = 150
            )
            "mascot_pebble" -> mixLayers(
                synthMascotVoice("mascot_pebble", 0),
                synthesizeChordArpeggio(
                    freqs = listOf(329.63, 440.0, 587.33, 659.25, 880.0, 1174.66, 1318.51),
                    stepMs = 50,
                    tailMs = 340,
                    gain = 0.68,
                    timbre = Timbre.SCIFI
                ),
                delaySecondMs = 160
            )
            else -> synthUnlockFanfare(SoundPackPreset.CRYSTAL)
        }
    }

    // ---- Pack-Aware Sound Design (5 Truly Distinct Sonic Profiles) ----

    private fun packTimbre(pack: SoundPackPreset, accent: Boolean = false): Timbre = when (pack) {
        SoundPackPreset.CRYSTAL -> if (accent) Timbre.HARP else Timbre.BELL
        SoundPackPreset.ARCADE -> Timbre.CHIPTUNE
        SoundPackPreset.WOOD -> Timbre.WOOD
        SoundPackPreset.CYBER -> if (accent) Timbre.SPARK else Timbre.SCIFI
        SoundPackPreset.MINIMAL -> Timbre.SOFT_POP
    }

    private fun packGain(pack: SoundPackPreset, base: Double): Double = when (pack) {
        SoundPackPreset.ARCADE -> base * 0.84
        SoundPackPreset.MINIMAL -> base * 0.82
        SoundPackPreset.WOOD -> base * 1.05
        else -> base
    }

    private fun synthTap(pack: SoundPackPreset): ShortArray = when (pack) {
        SoundPackPreset.CRYSTAL -> synthesizeSweep(860.0, 520.0, 32, gain = 0.44, timbre = Timbre.BELL)
        SoundPackPreset.ARCADE -> synthesizeNotes(listOf(987.77 to 22, 1318.51 to 22), gain = 0.40, timbre = Timbre.CHIPTUNE)
        SoundPackPreset.WOOD -> synthesizeSweep(620.0, 340.0, 28, gain = 0.50, timbre = Timbre.WOOD)
        SoundPackPreset.CYBER -> synthesizeSweep(1420.0, 760.0, 26, gain = 0.44, timbre = Timbre.SCIFI)
        SoundPackPreset.MINIMAL -> synthesizeSweep(520.0, 420.0, 24, gain = 0.36, timbre = Timbre.SOFT_POP)
    }

    private fun synthLessonStep(pack: SoundPackPreset): ShortArray = when (pack) {
        SoundPackPreset.ARCADE -> synthesizeNotes(listOf(523.25 to 38, 783.99 to 58), gain = 0.46, timbre = Timbre.CHIPTUNE)
        SoundPackPreset.WOOD -> synthesizeNotes(listOf(440.0 to 48, 659.25 to 72), gain = 0.56, timbre = Timbre.WOOD)
        SoundPackPreset.CYBER -> synthesizeSweep(680.0, 1120.0, 76, gain = 0.52, timbre = Timbre.SCIFI)
        SoundPackPreset.MINIMAL -> synthesizeNotes(listOf(523.25 to 44, 659.25 to 68), gain = 0.44, timbre = Timbre.SOFT_POP)
        SoundPackPreset.CRYSTAL -> synthesizeNotes(listOf(659.25 to 46, 880.0 to 72), gain = 0.54, timbre = Timbre.HARP)
    }

    private fun synthSprintStart(pack: SoundPackPreset): ShortArray = when (pack) {
        SoundPackPreset.ARCADE -> synthesizeChordArpeggio(listOf(392.0, 523.25, 659.25, 1046.5), 40, 145, 0.54, Timbre.CHIPTUNE)
        SoundPackPreset.WOOD -> synthesizeChordArpeggio(listOf(392.0, 493.88, 587.33, 783.99), 48, 165, 0.66, Timbre.WOOD)
        SoundPackPreset.CYBER -> synthesizeSweep(280.0, 1180.0, 180, 0.62, Timbre.SCIFI)
        SoundPackPreset.MINIMAL -> synthesizeChordArpeggio(listOf(440.0, 554.37, 659.25), 55, 160, 0.50, Timbre.SOFT_POP)
        SoundPackPreset.CRYSTAL -> synthesizeChordArpeggio(listOf(440.0, 554.37, 659.25, 880.0), 44, 155, 0.66, Timbre.SPARK)
    }

    private fun synthQuestStart(pack: SoundPackPreset): ShortArray {
        val t = packTimbre(pack, accent = true)
        val freqs = when (pack) {
            SoundPackPreset.WOOD -> listOf(392.0, 493.88, 587.33, 783.99)
            SoundPackPreset.CYBER -> listOf(440.0, 659.25, 880.0, 1318.51)
            else -> listOf(523.25, 659.25, 783.99, 1046.5)
        }
        return synthesizeChordArpeggio(freqs, stepMs = 54, tailMs = 200, gain = packGain(pack, 0.66), timbre = t)
    }

    private fun synthCorrect(pack: SoundPackPreset, idx: Int): ShortArray {
        val note = comboScale[idx.coerceIn(0, comboScale.lastIndex)]
        return when (pack) {
            SoundPackPreset.CRYSTAL -> synthesizeNotes(listOf(note to 60, (note * 1.25) to 105), 0.62, Timbre.BELL)
            SoundPackPreset.ARCADE -> synthesizeNotes(listOf(note to 42, (note * 1.5) to 84), 0.50, Timbre.CHIPTUNE)
            SoundPackPreset.WOOD -> synthesizeNotes(listOf((note * 0.75) to 58, note to 98), 0.66, Timbre.WOOD)
            SoundPackPreset.CYBER -> synthesizeNotes(listOf(note to 48, (note * 1.5) to 95), 0.60, Timbre.SCIFI)
            SoundPackPreset.MINIMAL -> synthesizeNotes(listOf((note * 0.75) to 56, (note * 1.125) to 88), 0.48, Timbre.SOFT_POP)
        }
    }

    private fun synthTierUp(pack: SoundPackPreset): ShortArray =
        synthesizeChordArpeggio(
            freqs = if (pack == SoundPackPreset.WOOD) listOf(392.0, 493.88, 587.33, 783.99, 987.77) else listOf(587.33, 739.99, 880.0, 1174.66, 1479.98),
            stepMs = 46,
            tailMs = 210,
            gain = packGain(pack, 0.72),
            timbre = packTimbre(pack, accent = true)
        )

    private fun synthDuelPoint(pack: SoundPackPreset, playerOne: Boolean): ShortArray {
        val t = packTimbre(pack)
        val notes = if (playerOne) listOf(587.33 to 55, 880.0 to 92) else listOf(523.25 to 55, 783.99 to 92)
        return synthesizeNotes(notes, gain = packGain(pack, 0.62), timbre = t)
    }

    private fun synthCountdownTick(pack: SoundPackPreset, urgent: Boolean): ShortArray {
        val t = packTimbre(pack)
        return if (urgent) {
            synthesizeSweep(1046.5, 784.0, 50, gain = packGain(pack, 0.56), timbre = t)
        } else {
            synthesizeSweep(700.0, 520.0, 38, gain = packGain(pack, 0.46), timbre = t)
        }
    }

    private fun synthFever(pack: SoundPackPreset): ShortArray = when (pack) {
        SoundPackPreset.ARCADE -> synthesizeChordArpeggio(listOf(523.25, 659.25, 783.99, 1046.5, 1318.51), 40, 160, 0.56, Timbre.CHIPTUNE)
        SoundPackPreset.WOOD -> synthesizeChordArpeggio(listOf(440.0, 554.37, 659.25, 880.0), 48, 185, 0.70, Timbre.WOOD)
        SoundPackPreset.CYBER -> synthesizeChordArpeggio(listOf(587.33, 880.0, 1174.66, 1760.0), 42, 180, 0.68, Timbre.SCIFI)
        SoundPackPreset.MINIMAL -> synthesizeChordArpeggio(listOf(523.25, 659.25, 783.99, 987.77), 54, 175, 0.52, Timbre.SOFT_POP)
        SoundPackPreset.CRYSTAL -> synthesizeChordArpeggio(listOf(659.25, 783.99, 1046.5, 1318.5), 46, 175, 0.70, Timbre.SPARK)
    }

    private fun synthRetrySoft(pack: SoundPackPreset): ShortArray =
        synthesizeNotes(listOf(330.0 to 46, 277.18 to 68), gain = packGain(pack, 0.50), timbre = packTimbre(pack))

    private fun synthWrong(pack: SoundPackPreset): ShortArray = when (pack) {
        SoundPackPreset.ARCADE -> synthesizeNotes(listOf(293.66 to 55, 220.0 to 65, 164.81 to 90), 0.50, Timbre.CHIPTUNE)
        SoundPackPreset.WOOD -> synthesizeSweep(240.0, 128.0, 130, 0.62, Timbre.WOOD)
        SoundPackPreset.CYBER -> synthesizeSweep(340.0, 140.0, 145, 0.58, Timbre.SCIFI)
        SoundPackPreset.MINIMAL -> synthesizeSweep(250.0, 180.0, 110, 0.45, Timbre.SOFT_POP)
        SoundPackPreset.CRYSTAL -> synthesizeSweep(260.0, 136.0, 145, 0.58, Timbre.BELL)
    }

    private fun synthHeartLost(pack: SoundPackPreset): ShortArray =
        synthesizeNotes(listOf(293.66 to 68, 220.0 to 125), gain = packGain(pack, 0.64), timbre = packTimbre(pack))

    private fun synthBlockBlast(pack: SoundPackPreset, isGolden: Boolean): ShortArray = if (isGolden) {
        synthesizeChordArpeggio(
            freqs = listOf(783.99, 987.77, 1174.66, 1567.98, 1975.53),
            stepMs = 36,
            tailMs = 210,
            gain = packGain(pack, 0.70),
            timbre = if (pack == SoundPackPreset.ARCADE) Timbre.CHIPTUNE else Timbre.LIQUID
        )
    } else {
        synthesizeNotes(listOf(783.99 to 44, 1174.66 to 88), gain = packGain(pack, 0.62), timbre = packTimbre(pack, accent = true))
    }

    private fun synthMatrixSelect(pack: SoundPackPreset, step: Int): ShortArray {
        val pentatonic = doubleArrayOf(587.33, 659.25, 783.99, 880.0, 1046.5)
        val hz = pentatonic[step.coerceIn(0, pentatonic.lastIndex)]
        return synthesizeNotes(listOf(hz to 68), gain = packGain(pack, 0.54), timbre = packTimbre(pack))
    }

    private fun synthCoinSparkle(pack: SoundPackPreset): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(1046.5, 1318.51, 1567.98, 2093.0),
            stepMs = 38,
            tailMs = 180,
            gain = packGain(pack, 0.64),
            timbre = packTimbre(pack, accent = true)
        )

    private fun synthPurchase(pack: SoundPackPreset): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(659.25, 880.0, 1174.66, 1318.51),
            stepMs = 44,
            tailMs = 195,
            gain = packGain(pack, 0.68),
            timbre = packTimbre(pack)
        )

    private fun synthEquip(pack: SoundPackPreset): ShortArray =
        synthesizeNotes(listOf(587.33 to 44, 880.0 to 82), gain = packGain(pack, 0.58), timbre = packTimbre(pack, accent = true))

    private fun synthStarEarned(pack: SoundPackPreset, starIndex: Int): ShortArray {
        val t = packTimbre(pack, accent = true)
        val g = packGain(pack, 0.66)
        return when (starIndex) {
            1 -> synthesizeNotes(listOf(783.99 to 56, 1046.5 to 110), g, t)
            2 -> synthesizeNotes(listOf(880.0 to 56, 1174.66 to 115), g, t)
            else -> synthesizeChordArpeggio(listOf(1046.5, 1318.51, 1567.98), 44, 190, g, t)
        }
    }

    private fun synthPause(pack: SoundPackPreset): ShortArray =
        synthesizeNotes(listOf(520.0 to 48, 390.0 to 72), gain = packGain(pack, 0.50), timbre = packTimbre(pack))

    private fun synthResume(pack: SoundPackPreset): ShortArray =
        synthesizeNotes(listOf(390.0 to 48, 587.33 to 78), gain = packGain(pack, 0.52), timbre = packTimbre(pack))

    private fun synthChestOpen(pack: SoundPackPreset): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(523.25, 659.25, 783.99, 1046.5, 1318.5, 1567.98),
            stepMs = 52,
            tailMs = 250,
            gain = packGain(pack, 0.74),
            timbre = packTimbre(pack, accent = true)
        )

    private fun synthStreakMilestone(pack: SoundPackPreset): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(587.33, 739.99, 880.0, 1174.66, 1479.98),
            stepMs = 54,
            tailMs = 230,
            gain = packGain(pack, 0.72),
            timbre = packTimbre(pack, accent = true)
        )

    private fun synthVictory(pack: SoundPackPreset): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(523.25, 659.25, 783.99, 1046.5, 1318.51),
            stepMs = 64,
            tailMs = 260,
            gain = packGain(pack, 0.74),
            timbre = packTimbre(pack)
        )

    private fun synthUnlockFanfare(pack: SoundPackPreset): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(523.25, 659.25, 783.99, 987.77, 1046.5, 1318.51),
            stepMs = 58,
            tailMs = 290,
            gain = packGain(pack, 0.76),
            timbre = packTimbre(pack, accent = true)
        )

    // ---- Studio Multi-Timbre & Expressive Character DSP Synthesizers (44.1 kHz) ----

    private fun sampleWave(baseAngle: Double, t: Double, timbre: Timbre): Double {
        return when (timbre) {
            Timbre.BELL -> 0.70 * sin(baseAngle) +
                0.22 * sin(baseAngle * 2.0) +
                0.08 * sin(baseAngle * 3.0)
            Timbre.SPARK -> {
                val fm = sin(baseAngle * 2.0) * 0.68 * exp(-6.5 * t)
                0.66 * sin(baseAngle + fm) +
                    0.24 * sin(baseAngle * 2.0) +
                    0.10 * sin(baseAngle * 4.0)
            }
            Timbre.HARP -> {
                val shimmer = exp(-4.8 * t)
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
                0.62 * sin(baseAngle) +
                    0.22 * sin(baseAngle * 3.0) +
                    0.12 * sin(baseAngle * 5.0) +
                    0.06 * sin(baseAngle * 7.0)
            }
            Timbre.SCIFI -> {
                val shimmer = exp(-4.2 * t)
                0.58 * sin(baseAngle) +
                    0.24 * sin(baseAngle * 1.5) * shimmer +
                    0.18 * sin(baseAngle * 2.0) +
                    0.10 * sin(baseAngle * 3.0) * shimmer
            }
            Timbre.SOFT_POP -> {
                0.90 * sin(baseAngle) +
                    0.10 * exp(-10.0 * t) * sin(baseAngle * 2.0)
            }
        }
    }

    private fun synthesizeSyllables(syllables: List<ExpressiveSyllable>): ShortArray {
        val totalSamples = syllables.sumOf { (SAMPLE_RATE * (it.durationMs + it.gapAfterMs)) / 1000 }
        val out = ShortArray(totalSamples)
        var cursor = 0
        for (syl in syllables) {
            val count = (SAMPLE_RATE * syl.durationMs) / 1000
            val gapSamples = (SAMPLE_RATE * syl.gapAfterMs) / 1000
            val attackSamples = (SAMPLE_RATE * 0.005).coerceAtLeast(1.0)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count.coerceAtLeast(1)
                val shapedT = t.pow(syl.curveExp)
                val baseHz = syl.startHz + (syl.endHz - syl.startHz) * shapedT
                val vib = if (syl.vibratoHz > 0.0) {
                    syl.vibratoDepth * sin(2.0 * PI * syl.vibratoHz * (i.toDouble() / SAMPLE_RATE))
                } else 0.0
                val instHz = (baseHz + vib).coerceAtLeast(60.0)
                phase += 2.0 * PI * instHz / SAMPLE_RATE

                val attack = (i.toDouble() / attackSamples).coerceAtMost(1.0)
                val release = if (t > 0.80) ((1.0 - t) / 0.20).coerceIn(0.0, 1.0) else 1.0
                val decay = exp(-2.2 * t)
                val flutter = if (syl.flutterHz > 0.0) {
                    1.0 - syl.flutterDepth * (0.5 - 0.5 * sin(2.0 * PI * syl.flutterHz * (i.toDouble() / SAMPLE_RATE)))
                } else 1.0

                val wave = sampleWave(phase, t, syl.timbre)
                val sample = (tanh(wave * attack * release * decay * flutter * syl.gain * 1.15) * Short.MAX_VALUE * 0.94).toInt()
                if (cursor < out.size) {
                    out[cursor++] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            cursor = (cursor + gapSamples).coerceAtMost(out.size)
        }
        return out
    }

    private fun mixLayers(
        first: ShortArray,
        second: ShortArray,
        delaySecondMs: Int = 0
    ): ShortArray {
        val delaySamples = (SAMPLE_RATE * delaySecondMs) / 1000
        val total = maxOf(first.size, delaySamples + second.size)
        val out = ShortArray(total)
        for (i in 0 until total) {
            val a = if (i < first.size) first[i].toDouble() / Short.MAX_VALUE else 0.0
            val bIdx = i - delaySamples
            val b = if (bIdx in second.indices) second[bIdx].toDouble() / Short.MAX_VALUE else 0.0
            val mixed = tanh((a + b) * 0.95) * 0.95
            out[i] = (mixed * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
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
            Timbre.SOFT_POP -> 4.8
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
