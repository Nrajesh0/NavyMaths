package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * 5 Radically Distinct Popular-Game Sound Effect Packs that transform every tap, answer chime,
 * combo ladder, fever surge, countdown tick, block blast, coin reward, and victory fanfare
 * across the entire app using bespoke physical synthesis engines & iconic game motifs.
 */
enum class SoundPackPreset(
    val id: String,
    val label: String,
    val subtitle: String
) {
    CRYSTAL("crystal", "Duolingo", "Crisp celesta bells & major-3rd chimes"),
    ARCADE("arcade", "Mario 8-Bit", "Retro NES coins, 1-Up & Zelda secrets"),
    WOOD("wood", "Kalimba", "Bouncy thumb-piano & tactile bubble pops"),
    CYBER("cyber", "Sci-Fi HUD", "Plasma synths, sub-drops & target locks"),
    MINIMAL("minimal", "Zen ASMR", "Mechanical key thocks & warm Rhodes");

    companion object {
        fun fromId(id: String?): SoundPackPreset =
            entries.firstOrNull { it.id == id } ?: CRYSTAL
    }
}

/**
 * 100% Offline Studio-Grade Procedural Game Audio & Formant Mascot Voice Engine for NavyMaths.
 *
 * Each [SoundPackPreset] uses its own dedicated DSP physical model and musical motifs:
 * - [SoundPackPreset.CRYSTAL] ("Duolingo"): Celesta + glockenspiel overtones + wood-mallet strike
 *   transient + studio plate reverb; ascending Major-3rd double chimes (`F#5 -> A#5`).
 * - [SoundPackPreset.ARCADE] ("Mario 8-Bit"): Authentic 25%/50% NES pulse waves + quantized 8-bit
 *   triangle bass + LFSR noise channel; Mario Coin (`B5 -> E6`), 1-Up fanfare, and Zelda secret chime.
 * - [SoundPackPreset.WOOD] ("Kalimba"): Physical-modeled African Kalimba thumb-piano tine + hollow
 *   mahogany box resonance + tactile suction-cup bubble pops & water-drop plops.
 * - [SoundPackPreset.CYBER] ("Sci-Fi HUD"): Dual-detuned chorus plasma synth + 2-op FM metallic
 *   harmonics + sub-bass impact drops + high-tech HUD telemetry lock chirps.
 * - [SoundPackPreset.MINIMAL] ("Zen ASMR"): 14ms lubed mechanical keycap "thock" switch transients
 *   + warm, ear-friendly Neo-Soul Fender Rhodes Major-7th/9th chords.
 *
 * Mascot Signature Voices use a 2-Formant Vocal Tract Resonator (F1/F2 bandpass filtering) layered
 * with species foley (purr trills, bubble pops, ocarina flutter, R2-D2 droid bleeps, arc-reactor
 * turbine spool-up) and harmonic backing chords.
 */
object SoundEffectEngine {
    private const val SAMPLE_RATE = 44100
    private const val CACHE_DIR_NAME = "numspark_sfx_v5"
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

    private const val COMBO_STEPS = 8

    private val mascotIds = listOf(
        "mascot_pip",
        "mascot_mochi",
        "mascot_kibo",
        "mascot_astro",
        "mascot_bloop",
        "mascot_pebble"
    )

    private enum class SynthInstrument {
        CELESTA_BELL,    // Duolingo: crisp mallet transient + celesta fundamental + glockenspiel shimmer
        NES_PULSE_25,    // Mario 8-Bit: authentic raw 25% duty cycle pulse wave
        NES_SQUARE_50,   // Mario 8-Bit: authentic raw 50% square wave + triangle sub
        KALIMBA_TINE,    // Kalimba: thumb-piano metallic tine + warm mahogany box resonator
        PLASMA_SYNTH,    // Sci-Fi HUD: dual-detuned chorus saw + FM metallic harmonic + sub punch
        RHODES_CHORD,    // Zen ASMR: warm Neo-Soul Fender Rhodes electric piano with gentle tremolo
        OCARINA_WOOD,    // Kibo owl / woodwind ocarina
        LIQUID_HARP      // Lumi axolotl bioluminescent water harp
    }

    private data class NoteEvent(
        val freqHz: Double,
        val startMs: Int,
        val durationMs: Int,
        val instrument: SynthInstrument,
        val gain: Double = 0.72,
        val slideToHz: Double = freqHz,
        val attackMs: Double = 3.0,
        val malletClick: Double = 0.0
    )

    private data class FormantSyllable(
        val startHz: Double,
        val endHz: Double,
        val startMs: Int,
        val durationMs: Int,
        val f1StartHz: Double,
        val f1EndHz: Double,
        val f2StartHz: Double,
        val f2EndHz: Double,
        val gain: Double = 0.78,
        val vibratoHz: Double = 6.0,
        val vibratoDepth: Double = 0.018,
        val flutterHz: Double = 0.0,
        val flutterDepth: Double = 0.0,
        val breathiness: Double = 0.08,
        val curveExp: Double = 1.0
    )

    fun bindContext(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        initExecutor.execute {
            try {
                // Clean up obsolete audio cache folders from older versions
                for (oldName in listOf("numspark_sfx_v2", "numspark_sfx_v3", "numspark_sfx_v4")) {
                    try {
                        File(appContext.cacheDir, oldName).deleteRecursively()
                    } catch (_: Throwable) {
                    }
                }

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

                // 1. Preload active Sound Pack immediately so first taps/chimes have zero latency
                val active = currentPack
                preloadPackInternal(pool, dir, active)

                // 2. Preload expressive Mascot Voices & Unlock Fanfares
                for (id in mascotIds) {
                    for (variant in 0..2) {
                        preloadClip(pool, dir, "voice_${id}_$variant") { synthMascotVoice(id, variant) }
                    }
                    preloadClip(pool, dir, "unlock_$id") { synthMascotUnlockFanfare(id) }
                }

                // 3. Warm up remaining sound packs in background so switching in Settings is instant
                for (pack in SoundPackPreset.entries) {
                    if (pack != active) {
                        preloadPackInternal(pool, dir, pack)
                    }
                }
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
            preloadClip(pool, dir, "${prefix}_pack_preview") { synthPackPreview(pack) }
            preloadClip(pool, dir, "${prefix}_lesson_step") { synthLessonStep(pack) }
            for (idx in 0 until COMBO_STEPS) {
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

    // =========================================================================
    // PUBLIC SOUND TRIGGER API
    // =========================================================================

    fun playTap() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        val prev = lastTapAtMs.get()
        if (now - prev < 20L || !lastTapAtMs.compareAndSet(prev, now)) return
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
        val idx = (combo - 1).coerceIn(0, COMBO_STEPS - 1)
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
     * Plays a rich, formant-vocalized character signature expression unique to [mascotId].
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

    /**
     * Plays an unmistakable signature showcase clip for [packId] when selecting or testing packs.
     */
    fun playPackPreview(packId: String) {
        if (!enabled) return
        val pack = SoundPackPreset.fromId(packId)
        playPackClip(pack, "pack_preview", priority = 5) { synthPackPreview(pack) }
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
                    val pcm = synth()
                    if (pcm.isEmpty()) return@execute
                    val byteCount = pcm.size * 2
                    val minBuf = AudioTrack.getMinBufferSize(
                        SAMPLE_RATE,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                    ).coerceAtLeast(2048)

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
                        .setBufferSizeInBytes(minBuf.coerceAtLeast(byteCount.coerceAtMost(16384)))
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build()

                    try {
                        track.setVolume(volume.coerceIn(0f, 1f))
                        track.play()
                        track.write(pcm, 0, pcm.size)
                        val durationMs = (pcm.size * 1000L) / SAMPLE_RATE
                        Thread.sleep((durationMs + 28L).coerceAtMost(2400L))
                    } finally {
                        try {
                            track.stop()
                        } catch (_: Throwable) {
                        }
                        track.release()
                    }
                } catch (_: Throwable) {
                } finally {
                    activeFallbackVoices.decrementAndGet()
                }
            }
        } catch (_: Throwable) {
            activeFallbackVoices.decrementAndGet()
        }
    }

    // =========================================================================
    // 5 POPULAR-GAME SOUND PACK SYNTHESIZERS (RADICALLY DISTINCT MOTIFS & DSP)
    // =========================================================================

    /**
     * Signature showcase preview played when tapping a Sound Style chip in Settings.
     * Immediately demonstrates that pack's unique tap + signature chime + mini flourish!
     */
    private fun synthPackPreview(pack: SoundPackPreset): ShortArray {
        return when (pack) {
            SoundPackPreset.CRYSTAL -> {
                // Duolingo signature: crisp celesta tap + ascending Major-3rd double bell (F#5 -> A#5) + D#6 sparkle
                renderEvents(
                    totalMs = 460,
                    reverbWet = 0.24,
                    events = listOf(
                        NoteEvent(1174.66, 0, 28, SynthInstrument.CELESTA_BELL, gain = 0.42, malletClick = 0.65),
                        NoteEvent(739.99, 65, 130, SynthInstrument.CELESTA_BELL, gain = 0.78, malletClick = 0.55),
                        NoteEvent(932.33, 145, 260, SynthInstrument.CELESTA_BELL, gain = 0.88, malletClick = 0.60),
                        NoteEvent(1479.98, 155, 240, SynthInstrument.CELESTA_BELL, gain = 0.36, malletClick = 0.30),
                        NoteEvent(466.16, 145, 250, SynthInstrument.RHODES_CHORD, gain = 0.28)
                    )
                )
            }
            SoundPackPreset.ARCADE -> {
                // Super Mario signature: 8-bit jump blip + iconic Mario Coin (B5 -> E6) in crisp 25% pulse wave
                renderEvents(
                    totalMs = 420,
                    reverbWet = 0.0,
                    events = listOf(
                        NoteEvent(523.25, 0, 38, SynthInstrument.NES_PULSE_25, gain = 0.58, slideToHz = 1046.50, attackMs = 1.0),
                        NoteEvent(987.77, 68, 62, SynthInstrument.NES_PULSE_25, gain = 0.84, attackMs = 1.0),
                        NoteEvent(1318.51, 130, 250, SynthInstrument.NES_PULSE_25, gain = 0.88, attackMs = 1.0),
                        NoteEvent(329.63, 130, 210, SynthInstrument.NES_SQUARE_50, gain = 0.32, attackMs = 1.0)
                    )
                )
            }
            SoundPackPreset.WOOD -> {
                // Candy Crush / Kalimba signature: tactile suction bubble pop + upward water plop + Kalimba 5th chord
                val buf = DoubleArray((SAMPLE_RATE * 460) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 26, startHz = 780.0, endHz = 140.0, gain = 0.75)
                mixBubblePop(buf, startMs = 58, durationMs = 42, startHz = 280.0, endHz = 920.0, gain = 0.72)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(523.25, 95, 160, SynthInstrument.KALIMBA_TINE, gain = 0.80, malletClick = 0.55),
                        NoteEvent(783.99, 165, 250, SynthInstrument.KALIMBA_TINE, gain = 0.88, malletClick = 0.65),
                        NoteEvent(1046.50, 235, 200, SynthInstrument.KALIMBA_TINE, gain = 0.62, malletClick = 0.45)
                    )
                )
                applyStudioReverb(buf, wet = 0.16)
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> {
                // Overwatch / Iron-Man HUD signature: double telemetry lock chirp + sub drop + detuned plasma chord
                val buf = DoubleArray((SAMPLE_RATE * 460) / 1000)
                mixEventsInto(
                    buf,
                    listOf(
                        // Sub-bass impact drop
                        NoteEvent(155.0, 75, 170, SynthInstrument.RHODES_CHORD, gain = 0.72, slideToHz = 44.0, attackMs = 1.5),
                        // Double HUD telemetry lock chirp
                        NoteEvent(1960.0, 0, 24, SynthInstrument.PLASMA_SYNTH, gain = 0.52, slideToHz = 2480.0, attackMs = 1.0),
                        NoteEvent(2240.0, 34, 26, SynthInstrument.PLASMA_SYNTH, gain = 0.58, slideToHz = 2860.0, attackMs = 1.0),
                        // Detuned plasma power fifth
                        NoteEvent(440.0, 78, 290, SynthInstrument.PLASMA_SYNTH, gain = 0.68, slideToHz = 444.0, attackMs = 4.0),
                        NoteEvent(659.25, 110, 280, SynthInstrument.PLASMA_SYNTH, gain = 0.74, attackMs = 4.0),
                        NoteEvent(880.0, 145, 260, SynthInstrument.PLASMA_SYNTH, gain = 0.64, attackMs = 4.0)
                    )
                )
                applyStudioReverb(buf, wet = 0.22)
                finalizePcm(buf)
            }
            SoundPackPreset.MINIMAL -> {
                // Zen ASMR signature: double mechanical keycap "thock" + lush Fender Rhodes Fmaj9 chord swell
                val buf = DoubleArray((SAMPLE_RATE * 480) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = 1.0, gain = 0.82)
                mixKeycapThock(buf, startMs = 52, pitchScale = 1.14, gain = 0.85)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(349.23, 95, 340, SynthInstrument.RHODES_CHORD, gain = 0.54, attackMs = 8.0), // F4
                        NoteEvent(440.00, 105, 330, SynthInstrument.RHODES_CHORD, gain = 0.50, attackMs = 8.0), // A4
                        NoteEvent(523.25, 115, 320, SynthInstrument.RHODES_CHORD, gain = 0.52, attackMs = 8.0), // C5
                        NoteEvent(659.25, 125, 310, SynthInstrument.RHODES_CHORD, gain = 0.58, attackMs = 8.0), // E5
                        NoteEvent(783.99, 140, 295, SynthInstrument.RHODES_CHORD, gain = 0.44, attackMs = 10.0) // G5
                    )
                )
                applyStudioReverb(buf, wet = 0.18)
                finalizePcm(buf)
            }
        }
    }

    /**
     * 1. TAP / NUMPAD KEY PRESS — 5 completely different physical sensations!
     */
    private fun synthTap(pack: SoundPackPreset): ShortArray {
        return when (pack) {
            SoundPackPreset.CRYSTAL -> {
                // Duolingo: crisp celesta mallet tap with short glass ring
                renderEvents(
                    totalMs = 46,
                    reverbWet = 0.12,
                    events = listOf(
                        NoteEvent(1174.66, 0, 34, SynthInstrument.CELESTA_BELL, gain = 0.48, malletClick = 0.75, attackMs = 1.2)
                    )
                )
            }
            SoundPackPreset.ARCADE -> {
                // Mario 8-Bit: snappy 24ms NES 25%-pulse upward blip
                renderEvents(
                    totalMs = 32,
                    reverbWet = 0.0,
                    events = listOf(
                        NoteEvent(659.25, 0, 26, SynthInstrument.NES_PULSE_25, gain = 0.48, slideToHz = 1174.66, attackMs = 0.8)
                    )
                )
            }
            SoundPackPreset.WOOD -> {
                // Kalimba & Pop: authentic suction-cup bubble pop (760 Hz -> 140 Hz fast drop)
                val buf = DoubleArray((SAMPLE_RATE * 38) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 28, startHz = 760.0, endHz = 142.0, gain = 0.68)
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> {
                // Sci-Fi HUD: futuristic high-tech telemetry lock tick (2180 Hz -> 1240 Hz + 115 Hz micro-punch)
                renderEvents(
                    totalMs = 34,
                    reverbWet = 0.0,
                    events = listOf(
                        NoteEvent(2180.0, 0, 18, SynthInstrument.PLASMA_SYNTH, gain = 0.44, slideToHz = 1240.0, attackMs = 0.8),
                        NoteEvent(125.0, 0, 22, SynthInstrument.RHODES_CHORD, gain = 0.36, slideToHz = 65.0, attackMs = 0.8)
                    )
                )
            }
            SoundPackPreset.MINIMAL -> {
                // Zen ASMR: creamy 16ms lubed custom mechanical keycap "thock"
                val buf = DoubleArray((SAMPLE_RATE * 32) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = 1.0, gain = 0.78)
                finalizePcm(buf)
            }
        }
    }

    /**
     * 2. LESSON STEP / CARD ADVANCE
     */
    private fun synthLessonStep(pack: SoundPackPreset): ShortArray {
        return when (pack) {
            SoundPackPreset.CRYSTAL -> renderEvents(
                totalMs = 150,
                reverbWet = 0.16,
                events = listOf(
                    NoteEvent(659.25, 0, 60, SynthInstrument.CELESTA_BELL, gain = 0.52, malletClick = 0.45),
                    NoteEvent(880.00, 42, 95, SynthInstrument.CELESTA_BELL, gain = 0.62, malletClick = 0.50)
                )
            )
            SoundPackPreset.ARCADE -> renderEvents(
                totalMs = 120,
                reverbWet = 0.0,
                events = listOf(
                    NoteEvent(523.25, 0, 44, SynthInstrument.NES_PULSE_25, gain = 0.56, attackMs = 1.0),
                    NoteEvent(783.99, 44, 65, SynthInstrument.NES_PULSE_25, gain = 0.62, attackMs = 1.0)
                )
            )
            SoundPackPreset.WOOD -> {
                val buf = DoubleArray((SAMPLE_RATE * 140) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 34, startHz = 310.0, endHz = 790.0, gain = 0.64)
                mixEventsInto(buf, listOf(NoteEvent(659.25, 28, 95, SynthInstrument.KALIMBA_TINE, gain = 0.64, malletClick = 0.45)))
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> renderEvents(
                totalMs = 125,
                reverbWet = 0.10,
                events = listOf(
                    NoteEvent(1480.0, 0, 28, SynthInstrument.PLASMA_SYNTH, gain = 0.46, slideToHz = 1920.0, attackMs = 1.0),
                    NoteEvent(740.0, 26, 85, SynthInstrument.PLASMA_SYNTH, gain = 0.54, slideToHz = 980.0, attackMs = 2.0)
                )
            )
            SoundPackPreset.MINIMAL -> {
                val buf = DoubleArray((SAMPLE_RATE * 140) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = 1.12, gain = 0.72)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(392.00, 12, 115, SynthInstrument.RHODES_CHORD, gain = 0.45, attackMs = 6.0),
                        NoteEvent(493.88, 22, 105, SynthInstrument.RHODES_CHORD, gain = 0.42, attackMs = 6.0)
                    )
                )
                finalizePcm(buf)
            }
        }
    }

    /**
     * 3. CORRECT ANSWER + COMBO ESCALATION (0..7)
     * Every pack plays its own famous game motif that climbs dynamically with the combo streak!
     */
    private fun synthCorrect(pack: SoundPackPreset, comboIdx: Int): ShortArray {
        val clamped = comboIdx.coerceIn(0, COMBO_STEPS - 1)
        // Semitone transpose ladder across combo steps: 0, +2, +4, +5, +7, +9, +11, +12
        val semitones = intArrayOf(0, 2, 4, 5, 7, 9, 11, 12)[clamped]
        val pitchRatio = 2.0.pow(semitones / 12.0)

        return when (pack) {
            SoundPackPreset.CRYSTAL -> {
                // DUOLINGO SIGNATURE: Ascending Major-3rd double chime (F#5 739.99 Hz -> A#5 932.33 Hz)
                // with warm triad resonance + high celesta octave sparkle on higher combos
                val n1 = 739.99 * pitchRatio
                val n2 = 932.33 * pitchRatio
                val fifth = 1108.73 * pitchRatio
                val events = mutableListOf(
                    NoteEvent(n1, 0, 115, SynthInstrument.CELESTA_BELL, gain = 0.78, malletClick = 0.62),
                    NoteEvent(n2, 74, 220, SynthInstrument.CELESTA_BELL, gain = 0.88, malletClick = 0.68),
                    NoteEvent(n1 * 0.5, 74, 210, SynthInstrument.RHODES_CHORD, gain = 0.30, attackMs = 5.0)
                )
                if (clamped >= 3) {
                    events.add(NoteEvent(fifth, 138, 185, SynthInstrument.CELESTA_BELL, gain = 0.64, malletClick = 0.45))
                }
                if (clamped >= 6) {
                    events.add(NoteEvent(n1 * 2.0, 188, 195, SynthInstrument.CELESTA_BELL, gain = 0.58, malletClick = 0.50))
                }
                renderEvents(totalMs = 390, reverbWet = 0.24, events = events)
            }

            SoundPackPreset.ARCADE -> {
                // MARIO COIN SIGNATURE: B5 (987.77 Hz, 55ms) -> E6 (1318.51 Hz, 185ms) in crisp 25% pulse wave!
                val b5 = 987.77 * (1.0 + clamped * 0.045)
                val e6 = 1318.51 * (1.0 + clamped * 0.045)
                val events = mutableListOf(
                    NoteEvent(b5, 0, 56, SynthInstrument.NES_PULSE_25, gain = 0.82, attackMs = 0.8),
                    NoteEvent(e6, 56, 185, SynthInstrument.NES_PULSE_25, gain = 0.88, attackMs = 0.8),
                    NoteEvent(e6 * 0.25, 56, 150, SynthInstrument.NES_SQUARE_50, gain = 0.28, attackMs = 1.0)
                )
                if (clamped >= 4) {
                    // Add classic 8-bit octave sparkle blip at the tail for 5x+ combos
                    events.add(NoteEvent(e6 * 1.5, 145, 115, SynthInstrument.NES_PULSE_25, gain = 0.66, attackMs = 0.8))
                }
                renderEvents(totalMs = 285, reverbWet = 0.0, events = events)
            }

            SoundPackPreset.WOOD -> {
                // CANDY CRUSH / KALIMBA SIGNATURE: Bouncy upward water-drop plop + Kalimba Perfect-5th thumb pluck
                val root = 523.25 * pitchRatio
                val fifth = root * 1.4983
                val octave = root * 2.0
                val buf = DoubleArray((SAMPLE_RATE * 350) / 1000)
                // Upward water-drop plop
                mixBubblePop(
                    buf,
                    startMs = 0,
                    durationMs = 38,
                    startHz = 270.0 * (1.0 + clamped * 0.04),
                    endHz = 890.0 * (1.0 + clamped * 0.04),
                    gain = 0.72
                )
                val events = mutableListOf(
                    NoteEvent(root, 24, 145, SynthInstrument.KALIMBA_TINE, gain = 0.82, malletClick = 0.58),
                    NoteEvent(fifth, 88, 210, SynthInstrument.KALIMBA_TINE, gain = 0.88, malletClick = 0.64)
                )
                if (clamped >= 3) {
                    mixBubblePop(buf, startMs = 135, durationMs = 26, startHz = 740.0, endHz = 180.0, gain = 0.48)
                    events.add(NoteEvent(octave, 145, 185, SynthInstrument.KALIMBA_TINE, gain = 0.72, malletClick = 0.50))
                }
                mixEventsInto(buf, events)
                applyStudioReverb(buf, wet = 0.15)
                finalizePcm(buf)
            }

            SoundPackPreset.CYBER -> {
                // SCI-FI HUD SIGNATURE: High-tech telemetry lock chirp + sub-bass punch + detuned plasma power-chord
                val root = 440.0 * pitchRatio
                val fifth = root * 1.4983
                val octave = root * 2.0
                val events = mutableListOf(
                    // HUD lock-on chirp
                    NoteEvent(1820.0 + clamped * 90.0, 0, 22, SynthInstrument.PLASMA_SYNTH, gain = 0.50, slideToHz = 2420.0 + clamped * 110.0, attackMs = 0.8),
                    // Sub-bass impact
                    NoteEvent(145.0, 18, 125, SynthInstrument.RHODES_CHORD, gain = 0.62, slideToHz = 48.0, attackMs = 1.2),
                    // Plasma power fifth
                    NoteEvent(root, 22, 195, SynthInstrument.PLASMA_SYNTH, gain = 0.72, slideToHz = root * 1.01, attackMs = 3.0),
                    NoteEvent(fifth, 64, 215, SynthInstrument.PLASMA_SYNTH, gain = 0.80, attackMs = 3.0)
                )
                if (clamped >= 3) {
                    events.add(NoteEvent(octave, 112, 195, SynthInstrument.PLASMA_SYNTH, gain = 0.70, attackMs = 2.5))
                }
                renderEvents(totalMs = 340, reverbWet = 0.20, events = events)
            }

            SoundPackPreset.MINIMAL -> {
                // ZEN ASMR SIGNATURE: Creamy mechanical keycap thock + warm Fender Rhodes Major-7th chord swell
                val r = 349.23 * (1.0 + clamped * 0.06) // Gentle lo-fi voicing climb from F4
                val buf = DoubleArray((SAMPLE_RATE * 360) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = 1.0 + clamped * 0.04, gain = 0.82)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(r, 16, 290, SynthInstrument.RHODES_CHORD, gain = 0.52, attackMs = 8.0),
                        NoteEvent(r * 1.2599, 28, 280, SynthInstrument.RHODES_CHORD, gain = 0.48, attackMs = 8.0), // Maj 3rd
                        NoteEvent(r * 1.4983, 40, 270, SynthInstrument.RHODES_CHORD, gain = 0.50, attackMs = 8.0), // Perfect 5th
                        NoteEvent(r * 1.8877, 54, 265, SynthInstrument.RHODES_CHORD, gain = 0.56, attackMs = 9.0)  // Maj 7th
                    )
                )
                applyStudioReverb(buf, wet = 0.16)
                finalizePcm(buf)
            }
        }
    }

    /**
     * 4. FEVER MODE / STREAK IGNITION
     */
    private fun synthFever(pack: SoundPackPreset): ShortArray {
        return when (pack) {
            SoundPackPreset.CRYSTAL -> {
                // Duolingo Golden Lesson Streak: shimmering Lydian celesta arpeggio (F#5 - A#5 - C#6 - D#6 - F#6)
                val notes = doubleArrayOf(739.99, 932.33, 1108.73, 1244.51, 1479.98)
                val events = notes.mapIndexed { i, hz ->
                    NoteEvent(hz, i * 62, 230, SynthInstrument.CELESTA_BELL, gain = 0.82, malletClick = 0.55)
                } + listOf(
                    NoteEvent(369.99, 0, 480, SynthInstrument.RHODES_CHORD, gain = 0.32),
                    NoteEvent(554.37, 120, 400, SynthInstrument.RHODES_CHORD, gain = 0.30)
                )
                renderEvents(totalMs = 580, reverbWet = 0.28, events = events)
            }
            SoundPackPreset.ARCADE -> {
                // Super Mario 1-Up Mushroom 6-Note Fanfare: E6 - G6 - E7 - C7 - D7 - G7!
                val notes = doubleArrayOf(1318.51, 1567.98, 2637.02, 2093.00, 2349.32, 3135.96)
                val events = notes.mapIndexed { i, hz ->
                    NoteEvent(
                        freqHz = hz * 0.5, // Warm NES octave
                        startMs = i * 68,
                        durationMs = if (i == 5) 210 else 64,
                        instrument = SynthInstrument.NES_PULSE_25,
                        gain = 0.84,
                        attackMs = 0.8
                    )
                } + listOf(
                    NoteEvent(329.63, 0, 190, SynthInstrument.NES_SQUARE_50, gain = 0.30, attackMs = 1.0),
                    NoteEvent(523.25, 200, 320, SynthInstrument.NES_SQUARE_50, gain = 0.34, attackMs = 1.0)
                )
                renderEvents(totalMs = 640, reverbWet = 0.0, events = events)
            }
            SoundPackPreset.WOOD -> {
                // Kalimba & Pop: triple bubble-pop cascade + joyful syncopated African kalimba chord fanfare
                val buf = DoubleArray((SAMPLE_RATE * 580) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 36, startHz = 260.0, endHz = 840.0, gain = 0.72)
                mixBubblePop(buf, startMs = 110, durationMs = 36, startHz = 340.0, endHz = 980.0, gain = 0.72)
                mixBubblePop(buf, startMs = 220, durationMs = 38, startHz = 420.0, endHz = 1180.0, gain = 0.76)
                val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51)
                mixEventsInto(
                    buf,
                    notes.mapIndexed { i, hz ->
                        NoteEvent(hz, i * 64 + 18, 220, SynthInstrument.KALIMBA_TINE, gain = 0.82, malletClick = 0.60)
                    }
                )
                applyStudioReverb(buf, wet = 0.18)
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> {
                // Sci-Fi Overdrive: plasma turbine spool-up + sub-bass drop + soaring detuned synth chord
                renderEvents(
                    totalMs = 600,
                    reverbWet = 0.24,
                    events = listOf(
                        NoteEvent(220.0, 0, 210, SynthInstrument.PLASMA_SYNTH, gain = 0.65, slideToHz = 880.0, attackMs = 2.0),
                        NoteEvent(165.0, 195, 260, SynthInstrument.RHODES_CHORD, gain = 0.76, slideToHz = 44.0, attackMs = 1.5),
                        NoteEvent(587.33, 200, 360, SynthInstrument.PLASMA_SYNTH, gain = 0.74, attackMs = 3.0),
                        NoteEvent(880.00, 230, 340, SynthInstrument.PLASMA_SYNTH, gain = 0.78, attackMs = 3.0),
                        NoteEvent(1174.66, 260, 320, SynthInstrument.PLASMA_SYNTH, gain = 0.82, attackMs = 3.0),
                        NoteEvent(2349.32, 195, 32, SynthInstrument.PLASMA_SYNTH, gain = 0.48, slideToHz = 2960.0, attackMs = 1.0)
                    )
                )
            }
            SoundPackPreset.MINIMAL -> {
                // Zen ASMR: rhythmic double keycap thock + lush Neo-Soul Rhodes 9th chord bloom
                val buf = DoubleArray((SAMPLE_RATE * 600) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = 0.96, gain = 0.80)
                mixKeycapThock(buf, startMs = 65, pitchScale = 1.12, gain = 0.84)
                val chord = doubleArrayOf(349.23, 440.00, 523.25, 659.25, 783.99, 1046.50)
                mixEventsInto(
                    buf,
                    chord.mapIndexed { i, hz ->
                        NoteEvent(hz, 85 + i * 28, 440 - i * 35, SynthInstrument.RHODES_CHORD, gain = 0.52, attackMs = 9.0)
                    }
                )
                applyStudioReverb(buf, wet = 0.20)
                finalizePcm(buf)
            }
        }
    }

    /**
     * 5. TIER UP / LEVEL UP
     */
    private fun synthTierUp(pack: SoundPackPreset): ShortArray {
        return when (pack) {
            SoundPackPreset.CRYSTAL -> renderEvents(
                totalMs = 520,
                reverbWet = 0.25,
                events = listOf(
                    NoteEvent(587.33, 0, 110, SynthInstrument.CELESTA_BELL, gain = 0.76, malletClick = 0.55),
                    NoteEvent(739.99, 75, 120, SynthInstrument.CELESTA_BELL, gain = 0.80, malletClick = 0.55),
                    NoteEvent(880.00, 150, 130, SynthInstrument.CELESTA_BELL, gain = 0.84, malletClick = 0.60),
                    NoteEvent(1174.66, 225, 260, SynthInstrument.CELESTA_BELL, gain = 0.90, malletClick = 0.65)
                )
            )
            SoundPackPreset.ARCADE -> renderEvents(
                totalMs = 460,
                reverbWet = 0.0,
                events = listOf(
                    NoteEvent(440.00, 0, 65, SynthInstrument.NES_PULSE_25, gain = 0.80, attackMs = 1.0),
                    NoteEvent(554.37, 68, 65, SynthInstrument.NES_PULSE_25, gain = 0.82, attackMs = 1.0),
                    NoteEvent(659.25, 136, 65, SynthInstrument.NES_PULSE_25, gain = 0.84, attackMs = 1.0),
                    NoteEvent(880.00, 204, 220, SynthInstrument.NES_PULSE_25, gain = 0.88, attackMs = 1.0),
                    NoteEvent(220.00, 204, 210, SynthInstrument.NES_SQUARE_50, gain = 0.34, attackMs = 1.0)
                )
            )
            SoundPackPreset.WOOD -> {
                val buf = DoubleArray((SAMPLE_RATE * 480) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 36, startHz = 300.0, endHz = 960.0, gain = 0.72)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(523.25, 25, 130, SynthInstrument.KALIMBA_TINE, gain = 0.78, malletClick = 0.55),
                        NoteEvent(659.25, 95, 140, SynthInstrument.KALIMBA_TINE, gain = 0.82, malletClick = 0.58),
                        NoteEvent(783.99, 165, 150, SynthInstrument.KALIMBA_TINE, gain = 0.85, malletClick = 0.60),
                        NoteEvent(1046.50, 235, 220, SynthInstrument.KALIMBA_TINE, gain = 0.90, malletClick = 0.65)
                    )
                )
                applyStudioReverb(buf, wet = 0.16)
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> renderEvents(
                totalMs = 480,
                reverbWet = 0.22,
                events = listOf(
                    NoteEvent(330.0, 0, 140, SynthInstrument.PLASMA_SYNTH, gain = 0.68, slideToHz = 660.0, attackMs = 2.0),
                    NoteEvent(660.0, 125, 140, SynthInstrument.PLASMA_SYNTH, gain = 0.74, slideToHz = 990.0, attackMs = 2.0),
                    NoteEvent(990.0, 240, 220, SynthInstrument.PLASMA_SYNTH, gain = 0.84, slideToHz = 1320.0, attackMs = 2.0),
                    NoteEvent(140.0, 240, 180, SynthInstrument.RHODES_CHORD, gain = 0.66, slideToHz = 46.0, attackMs = 1.5)
                )
            )
            SoundPackPreset.MINIMAL -> {
                val buf = DoubleArray((SAMPLE_RATE * 500) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = 1.08, gain = 0.80)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(392.00, 20, 420, SynthInstrument.RHODES_CHORD, gain = 0.52, attackMs = 8.0),
                        NoteEvent(493.88, 65, 380, SynthInstrument.RHODES_CHORD, gain = 0.50, attackMs = 8.0),
                        NoteEvent(587.33, 110, 340, SynthInstrument.RHODES_CHORD, gain = 0.52, attackMs = 8.0),
                        NoteEvent(739.99, 155, 310, SynthInstrument.RHODES_CHORD, gain = 0.58, attackMs = 8.0)
                    )
                )
                applyStudioReverb(buf, wet = 0.18)
                finalizePcm(buf)
            }
        }
    }

    /**
     * 6. WRONG ANSWER / MISTAKE — Distinct & non-fatiguing per pack
     */
    private fun synthWrong(pack: SoundPackPreset): ShortArray {
        return when (pack) {
            SoundPackPreset.CRYSTAL -> {
                // Duolingo style: soft low muted wood-mallet double-thud (D4 -> A3)
                renderEvents(
                    totalMs = 240,
                    reverbWet = 0.10,
                    events = listOf(
                        NoteEvent(293.66, 0, 95, SynthInstrument.KALIMBA_TINE, gain = 0.68, malletClick = 0.45),
                        NoteEvent(220.00, 82, 140, SynthInstrument.KALIMBA_TINE, gain = 0.72, malletClick = 0.40)
                    )
                )
            }
            SoundPackPreset.ARCADE -> {
                // Mario 8-Bit style: classic 3-step NES descending power-down slide
                renderEvents(
                    totalMs = 250,
                    reverbWet = 0.0,
                    events = listOf(
                        NoteEvent(392.00, 0, 68, SynthInstrument.NES_SQUARE_50, gain = 0.72, slideToHz = 349.23, attackMs = 1.0),
                        NoteEvent(329.63, 72, 68, SynthInstrument.NES_SQUARE_50, gain = 0.72, slideToHz = 293.66, attackMs = 1.0),
                        NoteEvent(261.63, 144, 98, SynthInstrument.NES_SQUARE_50, gain = 0.76, slideToHz = 196.00, attackMs = 1.0)
                    )
                )
            }
            SoundPackPreset.WOOD -> {
                // Kalimba & Pop: downward deflated bubble bonk + hollow wood knock
                val buf = DoubleArray((SAMPLE_RATE * 230) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 55, startHz = 420.0, endHz = 135.0, gain = 0.72)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(246.94, 15, 90, SynthInstrument.KALIMBA_TINE, gain = 0.66, slideToHz = 196.0, malletClick = 0.40),
                        NoteEvent(185.00, 90, 125, SynthInstrument.KALIMBA_TINE, gain = 0.70, slideToHz = 146.8, malletClick = 0.35)
                    )
                )
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> {
                // Sci-Fi HUD: holographic shield-down warble (FM down-sweep + low warning pulse)
                renderEvents(
                    totalMs = 240,
                    reverbWet = 0.12,
                    events = listOf(
                        NoteEvent(440.0, 0, 95, SynthInstrument.PLASMA_SYNTH, gain = 0.64, slideToHz = 260.0, attackMs = 1.5),
                        NoteEvent(260.0, 88, 140, SynthInstrument.PLASMA_SYNTH, gain = 0.68, slideToHz = 135.0, attackMs = 1.5)
                    )
                )
            }
            SoundPackPreset.MINIMAL -> {
                // Zen ASMR: soft low felted-piano muted bass interval
                val buf = DoubleArray((SAMPLE_RATE * 220) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = 0.72, gain = 0.75)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(174.61, 14, 180, SynthInstrument.RHODES_CHORD, gain = 0.56, slideToHz = 146.83, attackMs = 6.0),
                        NoteEvent(220.00, 24, 170, SynthInstrument.RHODES_CHORD, gain = 0.46, slideToHz = 196.00, attackMs = 6.0)
                    )
                )
                finalizePcm(buf)
            }
        }
    }

    /**
     * 7. SOFT RETRY / GENTLE NUDGE
     */
    private fun synthRetrySoft(pack: SoundPackPreset): ShortArray {
        return when (pack) {
            SoundPackPreset.CRYSTAL -> renderEvents(
                totalMs = 175,
                reverbWet = 0.12,
                events = listOf(
                    NoteEvent(392.00, 0, 70, SynthInstrument.CELESTA_BELL, gain = 0.52, malletClick = 0.35),
                    NoteEvent(349.23, 62, 100, SynthInstrument.CELESTA_BELL, gain = 0.55, malletClick = 0.35)
                )
            )
            SoundPackPreset.ARCADE -> renderEvents(
                totalMs = 150,
                reverbWet = 0.0,
                events = listOf(
                    NoteEvent(392.00, 0, 60, SynthInstrument.NES_PULSE_25, gain = 0.56, attackMs = 1.0),
                    NoteEvent(329.63, 62, 80, SynthInstrument.NES_PULSE_25, gain = 0.58, attackMs = 1.0)
                )
            )
            SoundPackPreset.WOOD -> {
                val buf = DoubleArray((SAMPLE_RATE * 160) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 42, startHz = 460.0, endHz = 190.0, gain = 0.62)
                mixEventsInto(buf, listOf(NoteEvent(293.66, 35, 110, SynthInstrument.KALIMBA_TINE, gain = 0.58, malletClick = 0.35)))
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> renderEvents(
                totalMs = 160,
                reverbWet = 0.10,
                events = listOf(
                    NoteEvent(520.0, 0, 140, SynthInstrument.PLASMA_SYNTH, gain = 0.52, slideToHz = 310.0, attackMs = 2.0)
                )
            )
            SoundPackPreset.MINIMAL -> {
                val buf = DoubleArray((SAMPLE_RATE * 160) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = 0.84, gain = 0.70)
                mixEventsInto(buf, listOf(NoteEvent(246.94, 16, 130, SynthInstrument.RHODES_CHORD, gain = 0.48, attackMs = 6.0)))
                finalizePcm(buf)
            }
        }
    }

    /**
     * 8. HEART LOST (Math Drop)
     */
    private fun synthHeartLost(pack: SoundPackPreset): ShortArray {
        return when (pack) {
            SoundPackPreset.ARCADE -> {
                val buf = DoubleArray((SAMPLE_RATE * 280) / 1000)
                mixNesNoise(buf, startMs = 0, durationMs = 95, crunch = 6, gain = 0.55)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(330.0, 20, 110, SynthInstrument.NES_SQUARE_50, gain = 0.72, slideToHz = 165.0, attackMs = 1.0),
                        NoteEvent(165.0, 130, 140, SynthInstrument.NES_SQUARE_50, gain = 0.76, slideToHz = 98.0, attackMs = 1.0)
                    )
                )
                finalizePcm(buf)
            }
            else -> synthWrong(pack)
        }
    }

    /**
     * 9. COUNTDOWN TICK (Normal & Urgent last 5s)
     */
    private fun synthCountdownTick(pack: SoundPackPreset, urgent: Boolean): ShortArray {
        return when (pack) {
            SoundPackPreset.CRYSTAL -> renderEvents(
                totalMs = if (urgent) 95 else 65,
                reverbWet = 0.12,
                events = if (urgent) {
                    listOf(
                        NoteEvent(987.77, 0, 38, SynthInstrument.CELESTA_BELL, gain = 0.62, malletClick = 0.55),
                        NoteEvent(1318.51, 36, 50, SynthInstrument.CELESTA_BELL, gain = 0.68, malletClick = 0.55)
                    )
                } else {
                    listOf(NoteEvent(880.0, 0, 50, SynthInstrument.CELESTA_BELL, gain = 0.46, malletClick = 0.50))
                }
            )
            SoundPackPreset.ARCADE -> renderEvents(
                totalMs = if (urgent) 85 else 50,
                reverbWet = 0.0,
                events = if (urgent) {
                    listOf(
                        NoteEvent(880.0, 0, 34, SynthInstrument.NES_PULSE_25, gain = 0.64, attackMs = 0.8),
                        NoteEvent(1318.51, 36, 42, SynthInstrument.NES_PULSE_25, gain = 0.70, attackMs = 0.8)
                    )
                } else {
                    listOf(NoteEvent(783.99, 0, 38, SynthInstrument.NES_PULSE_25, gain = 0.48, attackMs = 0.8))
                }
            )
            SoundPackPreset.WOOD -> {
                val buf = DoubleArray((SAMPLE_RATE * (if (urgent) 95 else 60)) / 1000)
                mixBubblePop(
                    buf,
                    startMs = 0,
                    durationMs = 28,
                    startHz = if (urgent) 920.0 else 680.0,
                    endHz = if (urgent) 260.0 else 180.0,
                    gain = if (urgent) 0.72 else 0.54
                )
                if (urgent) {
                    mixEventsInto(buf, listOf(NoteEvent(880.0, 26, 60, SynthInstrument.KALIMBA_TINE, gain = 0.65, malletClick = 0.50)))
                }
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> renderEvents(
                totalMs = if (urgent) 90 else 55,
                reverbWet = 0.08,
                events = if (urgent) {
                    listOf(
                        NoteEvent(1760.0, 0, 34, SynthInstrument.PLASMA_SYNTH, gain = 0.58, slideToHz = 2340.0, attackMs = 0.8),
                        NoteEvent(2340.0, 38, 44, SynthInstrument.PLASMA_SYNTH, gain = 0.64, slideToHz = 2880.0, attackMs = 0.8)
                    )
                } else {
                    listOf(NoteEvent(1560.0, 0, 40, SynthInstrument.PLASMA_SYNTH, gain = 0.44, slideToHz = 1220.0, attackMs = 0.8))
                }
            )
            SoundPackPreset.MINIMAL -> {
                val buf = DoubleArray((SAMPLE_RATE * (if (urgent) 90 else 55)) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = if (urgent) 1.25 else 0.95, gain = if (urgent) 0.80 else 0.62)
                if (urgent) {
                    mixEventsInto(buf, listOf(NoteEvent(587.33, 18, 65, SynthInstrument.RHODES_CHORD, gain = 0.48, attackMs = 5.0)))
                }
                finalizePcm(buf)
            }
        }
    }

    /**
     * 10. SPLIT DUEL POINT (Player 1 vs Player 2)
     */
    private fun synthDuelPoint(pack: SoundPackPreset, playerOne: Boolean): ShortArray {
        val transpose = if (playerOne) 1.0 else 1.1892 // Minor 3rd higher for P2 so both players are distinct
        return when (pack) {
            SoundPackPreset.CRYSTAL -> renderEvents(
                totalMs = 210,
                reverbWet = 0.18,
                events = listOf(
                    NoteEvent(659.25 * transpose, 0, 75, SynthInstrument.CELESTA_BELL, gain = 0.72, malletClick = 0.55),
                    NoteEvent(880.00 * transpose, 58, 135, SynthInstrument.CELESTA_BELL, gain = 0.80, malletClick = 0.60)
                )
            )
            SoundPackPreset.ARCADE -> renderEvents(
                totalMs = 190,
                reverbWet = 0.0,
                events = listOf(
                    NoteEvent(783.99 * transpose, 0, 52, SynthInstrument.NES_PULSE_25, gain = 0.76, attackMs = 0.8),
                    NoteEvent(1046.50 * transpose, 52, 125, SynthInstrument.NES_PULSE_25, gain = 0.82, attackMs = 0.8)
                )
            )
            SoundPackPreset.WOOD -> {
                val buf = DoubleArray((SAMPLE_RATE * 200) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 34, startHz = 280.0 * transpose, endHz = 840.0 * transpose, gain = 0.68)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(587.33 * transpose, 24, 150, SynthInstrument.KALIMBA_TINE, gain = 0.78, malletClick = 0.55)
                    )
                )
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> renderEvents(
                totalMs = 200,
                reverbWet = 0.14,
                events = listOf(
                    NoteEvent(1640.0 * transpose, 0, 24, SynthInstrument.PLASMA_SYNTH, gain = 0.52, slideToHz = 2180.0 * transpose, attackMs = 0.8),
                    NoteEvent(523.25 * transpose, 24, 160, SynthInstrument.PLASMA_SYNTH, gain = 0.72, slideToHz = 659.25 * transpose, attackMs = 2.0)
                )
            )
            SoundPackPreset.MINIMAL -> {
                val buf = DoubleArray((SAMPLE_RATE * 210) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = transpose, gain = 0.76)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(392.00 * transpose, 16, 175, SynthInstrument.RHODES_CHORD, gain = 0.50, attackMs = 6.0),
                        NoteEvent(493.88 * transpose, 28, 165, SynthInstrument.RHODES_CHORD, gain = 0.48, attackMs = 6.0)
                    )
                )
                finalizePcm(buf)
            }
        }
    }

    /**
     * 11. PAUSE & RESUME
     */
    private fun synthPause(pack: SoundPackPreset): ShortArray {
        return when (pack) {
            SoundPackPreset.ARCADE -> renderEvents(
                totalMs = 170,
                reverbWet = 0.0,
                events = listOf(
                    NoteEvent(783.99, 0, 50, SynthInstrument.NES_PULSE_25, gain = 0.62, attackMs = 1.0),
                    NoteEvent(523.25, 52, 100, SynthInstrument.NES_PULSE_25, gain = 0.62, attackMs = 1.0)
                )
            )
            SoundPackPreset.WOOD -> {
                val buf = DoubleArray((SAMPLE_RATE * 170) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 34, startHz = 640.0, endHz = 220.0, gain = 0.62)
                mixEventsInto(buf, listOf(NoteEvent(440.0, 28, 120, SynthInstrument.KALIMBA_TINE, gain = 0.62)))
                finalizePcm(buf)
            }
            else -> renderEvents(
                totalMs = 180,
                reverbWet = 0.14,
                events = listOf(
                    NoteEvent(659.25, 0, 65, packPrimaryInstrument(pack), gain = 0.58),
                    NoteEvent(493.88, 60, 105, packPrimaryInstrument(pack), gain = 0.58)
                )
            )
        }
    }

    private fun synthResume(pack: SoundPackPreset): ShortArray {
        return when (pack) {
            SoundPackPreset.ARCADE -> renderEvents(
                totalMs = 170,
                reverbWet = 0.0,
                events = listOf(
                    NoteEvent(523.25, 0, 50, SynthInstrument.NES_PULSE_25, gain = 0.62, attackMs = 1.0),
                    NoteEvent(783.99, 52, 100, SynthInstrument.NES_PULSE_25, gain = 0.68, attackMs = 1.0)
                )
            )
            SoundPackPreset.WOOD -> {
                val buf = DoubleArray((SAMPLE_RATE * 170) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 34, startHz = 240.0, endHz = 720.0, gain = 0.62)
                mixEventsInto(buf, listOf(NoteEvent(587.33, 28, 120, SynthInstrument.KALIMBA_TINE, gain = 0.66)))
                finalizePcm(buf)
            }
            else -> renderEvents(
                totalMs = 180,
                reverbWet = 0.14,
                events = listOf(
                    NoteEvent(493.88, 0, 65, packPrimaryInstrument(pack), gain = 0.58),
                    NoteEvent(659.25, 60, 105, packPrimaryInstrument(pack), gain = 0.64)
                )
            )
        }
    }

    /**
     * 12. SPRINT START & QUEST START
     */
    private fun synthSprintStart(pack: SoundPackPreset): ShortArray {
        return when (pack) {
            SoundPackPreset.CRYSTAL -> renderEvents(
                totalMs = 380,
                reverbWet = 0.22,
                events = listOf(
                    NoteEvent(587.33, 0, 75, SynthInstrument.CELESTA_BELL, gain = 0.72, malletClick = 0.55),
                    NoteEvent(739.99, 68, 75, SynthInstrument.CELESTA_BELL, gain = 0.76, malletClick = 0.55),
                    NoteEvent(880.00, 136, 85, SynthInstrument.CELESTA_BELL, gain = 0.80, malletClick = 0.60),
                    NoteEvent(1174.66, 204, 160, SynthInstrument.CELESTA_BELL, gain = 0.88, malletClick = 0.65)
                )
            )
            SoundPackPreset.ARCADE -> renderEvents(
                totalMs = 360,
                reverbWet = 0.0,
                events = listOf(
                    // Classic Mario Kart / NES race start "beep-beep-BEEP!"
                    NoteEvent(523.25, 0, 58, SynthInstrument.NES_PULSE_25, gain = 0.74, attackMs = 0.8),
                    NoteEvent(523.25, 85, 58, SynthInstrument.NES_PULSE_25, gain = 0.74, attackMs = 0.8),
                    NoteEvent(1046.50, 170, 175, SynthInstrument.NES_PULSE_25, gain = 0.88, attackMs = 0.8),
                    NoteEvent(523.25, 170, 165, SynthInstrument.NES_SQUARE_50, gain = 0.34, attackMs = 1.0)
                )
            )
            SoundPackPreset.WOOD -> {
                val buf = DoubleArray((SAMPLE_RATE * 360) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 34, startHz = 280.0, endHz = 860.0, gain = 0.72)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(523.25, 25, 95, SynthInstrument.KALIMBA_TINE, gain = 0.76, malletClick = 0.55),
                        NoteEvent(659.25, 95, 105, SynthInstrument.KALIMBA_TINE, gain = 0.80, malletClick = 0.58),
                        NoteEvent(1046.50, 165, 180, SynthInstrument.KALIMBA_TINE, gain = 0.88, malletClick = 0.64)
                    )
                )
                applyStudioReverb(buf, wet = 0.15)
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> renderEvents(
                totalMs = 360,
                reverbWet = 0.18,
                events = listOf(
                    NoteEvent(260.0, 0, 140, SynthInstrument.PLASMA_SYNTH, gain = 0.66, slideToHz = 780.0, attackMs = 1.5),
                    NoteEvent(1960.0, 130, 26, SynthInstrument.PLASMA_SYNTH, gain = 0.55, slideToHz = 2540.0, attackMs = 0.8),
                    NoteEvent(783.99, 145, 195, SynthInstrument.PLASMA_SYNTH, gain = 0.82, attackMs = 2.5),
                    NoteEvent(145.0, 145, 140, SynthInstrument.RHODES_CHORD, gain = 0.65, slideToHz = 48.0, attackMs = 1.5)
                )
            )
            SoundPackPreset.MINIMAL -> {
                val buf = DoubleArray((SAMPLE_RATE * 360) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = 1.0, gain = 0.78)
                mixKeycapThock(buf, startMs = 70, pitchScale = 1.15, gain = 0.82)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(392.00, 90, 250, SynthInstrument.RHODES_CHORD, gain = 0.52, attackMs = 8.0),
                        NoteEvent(587.33, 110, 230, SynthInstrument.RHODES_CHORD, gain = 0.54, attackMs = 8.0),
                        NoteEvent(739.99, 130, 210, SynthInstrument.RHODES_CHORD, gain = 0.56, attackMs = 8.0)
                    )
                )
                applyStudioReverb(buf, wet = 0.16)
                finalizePcm(buf)
            }
        }
    }

    private fun synthQuestStart(pack: SoundPackPreset): ShortArray = synthSprintStart(pack)

    /**
     * 13. MATH DROP BLOCK BLAST (Normal & Golden Block)
     */
    private fun synthBlockBlast(pack: SoundPackPreset, isGolden: Boolean): ShortArray {
        val gMult = if (isGolden) 1.25 else 1.0
        return when (pack) {
            SoundPackPreset.CRYSTAL -> renderEvents(
                totalMs = if (isGolden) 440 else 310,
                reverbWet = 0.24,
                events = buildList {
                    add(NoteEvent(739.99 * gMult, 0, 95, SynthInstrument.CELESTA_BELL, gain = 0.80, malletClick = 0.70))
                    add(NoteEvent(1108.73 * gMult, 58, 185, SynthInstrument.CELESTA_BELL, gain = 0.88, malletClick = 0.65))
                    if (isGolden) {
                        add(NoteEvent(1479.98 * gMult, 125, 260, SynthInstrument.CELESTA_BELL, gain = 0.84, malletClick = 0.60))
                    }
                }
            )
            SoundPackPreset.ARCADE -> {
                // Authentic 8-bit retro block shatter (LFSR noise burst + Mario coin / power arpeggio)
                val buf = DoubleArray((SAMPLE_RATE * (if (isGolden) 420 else 280)) / 1000)
                mixNesNoise(buf, startMs = 0, durationMs = 55, crunch = 3, gain = 0.52)
                val events = mutableListOf(
                    NoteEvent(987.77, 18, 55, SynthInstrument.NES_PULSE_25, gain = 0.82, attackMs = 0.8),
                    NoteEvent(1318.51, 74, 175, SynthInstrument.NES_PULSE_25, gain = 0.88, attackMs = 0.8)
                )
                if (isGolden) {
                    events.add(NoteEvent(1567.98, 145, 75, SynthInstrument.NES_PULSE_25, gain = 0.84, attackMs = 0.8))
                    events.add(NoteEvent(2093.00, 220, 180, SynthInstrument.NES_PULSE_25, gain = 0.88, attackMs = 0.8))
                }
                mixEventsInto(buf, events)
                finalizePcm(buf)
            }
            SoundPackPreset.WOOD -> {
                // Juicy multi-bubble pop cascade + Kalimba chord!
                val buf = DoubleArray((SAMPLE_RATE * (if (isGolden) 430 else 300)) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 30, startHz = 780.0, endHz = 140.0, gain = 0.76)
                mixBubblePop(buf, startMs = 34, durationMs = 38, startHz = 280.0, endHz = 940.0, gain = 0.78)
                if (isGolden) {
                    mixBubblePop(buf, startMs = 82, durationMs = 40, startHz = 380.0, endHz = 1180.0, gain = 0.80)
                }
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(659.25 * gMult, 40, 160, SynthInstrument.KALIMBA_TINE, gain = 0.82, malletClick = 0.55),
                        NoteEvent(987.77 * gMult, 95, 210, SynthInstrument.KALIMBA_TINE, gain = 0.88, malletClick = 0.60)
                    )
                )
                applyStudioReverb(buf, wet = 0.16)
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> renderEvents(
                totalMs = if (isGolden) 430 else 300,
                reverbWet = 0.22,
                events = buildList {
                    add(NoteEvent(175.0, 0, 145, SynthInstrument.RHODES_CHORD, gain = 0.78, slideToHz = 42.0, attackMs = 1.0))
                    add(NoteEvent(2100.0, 0, 26, SynthInstrument.PLASMA_SYNTH, gain = 0.56, slideToHz = 920.0, attackMs = 0.8))
                    add(NoteEvent(587.33 * gMult, 25, 220, SynthInstrument.PLASMA_SYNTH, gain = 0.78, attackMs = 2.5))
                    add(NoteEvent(880.00 * gMult, 65, 220, SynthInstrument.PLASMA_SYNTH, gain = 0.82, attackMs = 2.5))
                    if (isGolden) {
                        add(NoteEvent(1174.66 * gMult, 120, 260, SynthInstrument.PLASMA_SYNTH, gain = 0.86, attackMs = 2.5))
                    }
                }
            )
            SoundPackPreset.MINIMAL -> {
                val buf = DoubleArray((SAMPLE_RATE * (if (isGolden) 420 else 300)) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = 1.06, gain = 0.84)
                if (isGolden) {
                    mixKeycapThock(buf, startMs = 48, pitchScale = 1.22, gain = 0.84)
                }
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(392.00 * gMult, 20, 250, SynthInstrument.RHODES_CHORD, gain = 0.54, attackMs = 7.0),
                        NoteEvent(493.88 * gMult, 35, 240, SynthInstrument.RHODES_CHORD, gain = 0.52, attackMs = 7.0),
                        NoteEvent(587.33 * gMult, 50, 230, SynthInstrument.RHODES_CHORD, gain = 0.54, attackMs = 7.0),
                        NoteEvent(739.99 * gMult, 65, 220, SynthInstrument.RHODES_CHORD, gain = 0.58, attackMs = 7.0)
                    )
                )
                applyStudioReverb(buf, wet = 0.16)
                finalizePcm(buf)
            }
        }
    }

    /**
     * 14. TARGET MATRIX TILE SELECT (Steps 0..4 climb a distinct pentatonic scale per pack)
     */
    private fun synthMatrixSelect(pack: SoundPackPreset, step: Int): ShortArray {
        val idx = step.coerceIn(0, 4)
        val pentatonic = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 1046.50)[idx]
        return when (pack) {
            SoundPackPreset.CRYSTAL -> renderEvents(
                totalMs = 115,
                reverbWet = 0.15,
                events = listOf(NoteEvent(pentatonic * 1.25, 0, 95, SynthInstrument.CELESTA_BELL, gain = 0.66, malletClick = 0.55))
            )
            SoundPackPreset.ARCADE -> renderEvents(
                totalMs = 90,
                reverbWet = 0.0,
                events = listOf(NoteEvent(pentatonic * 1.25, 0, 75, SynthInstrument.NES_PULSE_25, gain = 0.68, attackMs = 0.8))
            )
            SoundPackPreset.WOOD -> {
                val buf = DoubleArray((SAMPLE_RATE * 115) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 28, startHz = 260.0 + idx * 75.0, endHz = 780.0 + idx * 140.0, gain = 0.66)
                mixEventsInto(buf, listOf(NoteEvent(pentatonic, 18, 85, SynthInstrument.KALIMBA_TINE, gain = 0.68, malletClick = 0.45)))
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> renderEvents(
                totalMs = 100,
                reverbWet = 0.10,
                events = listOf(
                    NoteEvent(1400.0 + idx * 240.0, 0, 22, SynthInstrument.PLASMA_SYNTH, gain = 0.48, slideToHz = 1850.0 + idx * 260.0, attackMs = 0.8),
                    NoteEvent(pentatonic, 16, 75, SynthInstrument.PLASMA_SYNTH, gain = 0.62, attackMs = 2.0)
                )
            )
            SoundPackPreset.MINIMAL -> {
                val buf = DoubleArray((SAMPLE_RATE * 115) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = 0.92 + idx * 0.08, gain = 0.76)
                mixEventsInto(buf, listOf(NoteEvent(pentatonic * 0.75, 14, 90, SynthInstrument.RHODES_CHORD, gain = 0.48, attackMs = 6.0)))
                finalizePcm(buf)
            }
        }
    }

    /**
     * 15. COIN SPARKLE / PURCHASE / EQUIP / STAR EARNED
     */
    private fun synthCoinSparkle(pack: SoundPackPreset): ShortArray {
        return when (pack) {
            SoundPackPreset.ARCADE -> {
                // Double Mario Coin pickup!
                renderEvents(
                    totalMs = 380,
                    reverbWet = 0.0,
                    events = listOf(
                        NoteEvent(987.77, 0, 50, SynthInstrument.NES_PULSE_25, gain = 0.82, attackMs = 0.8),
                        NoteEvent(1318.51, 50, 120, SynthInstrument.NES_PULSE_25, gain = 0.86, attackMs = 0.8),
                        NoteEvent(1174.66, 150, 50, SynthInstrument.NES_PULSE_25, gain = 0.82, attackMs = 0.8),
                        NoteEvent(1567.98, 200, 160, SynthInstrument.NES_PULSE_25, gain = 0.88, attackMs = 0.8)
                    )
                )
            }
            SoundPackPreset.WOOD -> {
                val buf = DoubleArray((SAMPLE_RATE * 380) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 34, startHz = 320.0, endHz = 980.0, gain = 0.72)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(783.99, 25, 110, SynthInstrument.KALIMBA_TINE, gain = 0.78, malletClick = 0.55),
                        NoteEvent(1046.50, 85, 120, SynthInstrument.KALIMBA_TINE, gain = 0.82, malletClick = 0.60),
                        NoteEvent(1318.51, 145, 200, SynthInstrument.KALIMBA_TINE, gain = 0.88, malletClick = 0.65)
                    )
                )
                applyStudioReverb(buf, wet = 0.16)
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> renderEvents(
                totalMs = 360,
                reverbWet = 0.20,
                events = listOf(
                    NoteEvent(1960.0, 0, 26, SynthInstrument.PLASMA_SYNTH, gain = 0.54, slideToHz = 2640.0, attackMs = 0.8),
                    NoteEvent(880.0, 30, 120, SynthInstrument.PLASMA_SYNTH, gain = 0.74, attackMs = 2.0),
                    NoteEvent(1318.51, 95, 220, SynthInstrument.PLASMA_SYNTH, gain = 0.84, attackMs = 2.0)
                )
            )
            SoundPackPreset.MINIMAL -> {
                val buf = DoubleArray((SAMPLE_RATE * 380) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = 1.15, gain = 0.78)
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(523.25, 20, 280, SynthInstrument.RHODES_CHORD, gain = 0.52, attackMs = 8.0),
                        NoteEvent(659.25, 65, 260, SynthInstrument.RHODES_CHORD, gain = 0.54, attackMs = 8.0),
                        NoteEvent(783.99, 110, 240, SynthInstrument.RHODES_CHORD, gain = 0.56, attackMs = 8.0),
                        NoteEvent(987.77, 155, 210, SynthInstrument.RHODES_CHORD, gain = 0.58, attackMs = 8.0)
                    )
                )
                applyStudioReverb(buf, wet = 0.18)
                finalizePcm(buf)
            }
            SoundPackPreset.CRYSTAL -> renderEvents(
                totalMs = 390,
                reverbWet = 0.26,
                events = listOf(
                    NoteEvent(1046.50, 0, 110, SynthInstrument.CELESTA_BELL, gain = 0.78, malletClick = 0.60),
                    NoteEvent(1318.51, 60, 130, SynthInstrument.CELESTA_BELL, gain = 0.84, malletClick = 0.62),
                    NoteEvent(1567.98, 120, 230, SynthInstrument.CELESTA_BELL, gain = 0.90, malletClick = 0.65)
                )
            )
        }
    }

    private fun synthPurchase(pack: SoundPackPreset): ShortArray = synthCoinSparkle(pack)

    private fun synthEquip(pack: SoundPackPreset): ShortArray = synthLessonStep(pack)

    private fun synthStarEarned(pack: SoundPackPreset, starIndex: Int): ShortArray {
        val s = starIndex.coerceIn(1, 3)
        return synthCorrect(pack, comboIdx = s * 2)
    }

    /**
     * 16. CHEST OPEN / SECRET DISCOVERY / UNLOCK FANFARE / VICTORY
     */
    private fun synthChestOpen(pack: SoundPackPreset): ShortArray {
        return when (pack) {
            SoundPackPreset.ARCADE -> {
                // Iconic ZELDA 8-Note Secret Discovery Chime: G5 - F#5 - D#5 - A4 - G#4 - E5 - G#5 - C6!
                val zeldaNotes = doubleArrayOf(783.99, 739.99, 622.25, 440.00, 415.30, 659.25, 830.61, 1046.50)
                val events = zeldaNotes.mapIndexed { i, hz ->
                    NoteEvent(
                        freqHz = hz,
                        startMs = i * 74,
                        durationMs = if (i == 7) 260 else 70,
                        instrument = SynthInstrument.NES_PULSE_25,
                        gain = 0.85,
                        attackMs = 0.8
                    )
                }
                renderEvents(totalMs = 860, reverbWet = 0.0, events = events)
            }
            SoundPackPreset.CRYSTAL -> {
                // Duolingo Treasure Chest: sparkling celesta & glockenspiel harp cascade
                val notes = doubleArrayOf(587.33, 739.99, 880.00, 1174.66, 1479.98, 1760.00)
                val events = notes.mapIndexed { i, hz ->
                    NoteEvent(hz, i * 68, 280, SynthInstrument.CELESTA_BELL, gain = 0.84, malletClick = 0.58)
                } + listOf(
                    NoteEvent(293.66, 0, 680, SynthInstrument.RHODES_CHORD, gain = 0.34),
                    NoteEvent(440.00, 180, 520, SynthInstrument.RHODES_CHORD, gain = 0.34)
                )
                renderEvents(totalMs = 760, reverbWet = 0.28, events = events)
            }
            SoundPackPreset.WOOD -> {
                val buf = DoubleArray((SAMPLE_RATE * 720) / 1000)
                mixBubblePop(buf, startMs = 0, durationMs = 34, startHz = 720.0, endHz = 150.0, gain = 0.74)
                mixBubblePop(buf, startMs = 95, durationMs = 38, startHz = 280.0, endHz = 940.0, gain = 0.76)
                mixBubblePop(buf, startMs = 210, durationMs = 40, startHz = 360.0, endHz = 1180.0, gain = 0.80)
                val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51, 1567.98)
                mixEventsInto(
                    buf,
                    notes.mapIndexed { i, hz ->
                        NoteEvent(hz, i * 66 + 35, 250, SynthInstrument.KALIMBA_TINE, gain = 0.84, malletClick = 0.60)
                    }
                )
                applyStudioReverb(buf, wet = 0.18)
                finalizePcm(buf)
            }
            SoundPackPreset.CYBER -> {
                renderEvents(
                    totalMs = 720,
                    reverbWet = 0.24,
                    events = listOf(
                        NoteEvent(180.0, 0, 240, SynthInstrument.PLASMA_SYNTH, gain = 0.68, slideToHz = 720.0, attackMs = 2.0),
                        NoteEvent(155.0, 220, 260, SynthInstrument.RHODES_CHORD, gain = 0.78, slideToHz = 42.0, attackMs = 1.2),
                        NoteEvent(2150.0, 215, 26, SynthInstrument.PLASMA_SYNTH, gain = 0.55, slideToHz = 2840.0, attackMs = 0.8),
                        NoteEvent(523.25, 230, 440, SynthInstrument.PLASMA_SYNTH, gain = 0.74, attackMs = 3.0),
                        NoteEvent(783.99, 275, 410, SynthInstrument.PLASMA_SYNTH, gain = 0.78, attackMs = 3.0),
                        NoteEvent(1046.50, 320, 370, SynthInstrument.PLASMA_SYNTH, gain = 0.84, attackMs = 3.0),
                        NoteEvent(1567.98, 365, 340, SynthInstrument.PLASMA_SYNTH, gain = 0.80, attackMs = 3.0)
                    )
                )
            }
            SoundPackPreset.MINIMAL -> {
                val buf = DoubleArray((SAMPLE_RATE * 720) / 1000)
                mixKeycapThock(buf, startMs = 0, pitchScale = 0.95, gain = 0.82)
                mixKeycapThock(buf, startMs = 60, pitchScale = 1.12, gain = 0.84)
                mixKeycapThock(buf, startMs = 120, pitchScale = 1.28, gain = 0.84)
                val chord = doubleArrayOf(349.23, 440.00, 523.25, 659.25, 783.99, 987.77)
                mixEventsInto(
                    buf,
                    chord.mapIndexed { i, hz ->
                        NoteEvent(hz, 140 + i * 42, 520 - i * 40, SynthInstrument.RHODES_CHORD, gain = 0.54, attackMs = 10.0)
                    }
                )
                applyStudioReverb(buf, wet = 0.22)
                finalizePcm(buf)
            }
        }
    }

    private fun synthStreakMilestone(pack: SoundPackPreset): ShortArray = synthFever(pack)

    private fun synthVictory(pack: SoundPackPreset): ShortArray = synthChestOpen(pack)

    private fun synthUnlockFanfare(pack: SoundPackPreset): ShortArray = synthChestOpen(pack)

    private fun packPrimaryInstrument(pack: SoundPackPreset): SynthInstrument = when (pack) {
        SoundPackPreset.CRYSTAL -> SynthInstrument.CELESTA_BELL
        SoundPackPreset.ARCADE -> SynthInstrument.NES_PULSE_25
        SoundPackPreset.WOOD -> SynthInstrument.KALIMBA_TINE
        SoundPackPreset.CYBER -> SynthInstrument.PLASMA_SYNTH
        SoundPackPreset.MINIMAL -> SynthInstrument.RHODES_CHORD
    }

    // =========================================================================
    // MASCOT SIGNATURE VOICES & UNLOCK FANFARES (2-FORMANT VOCAL TRACT + FOLEY)
    // =========================================================================

    /**
     * Synthesizes a vibrant, multi-layered mascot vocalization using 2-Formant Vocal Tract
     * filtering (F1/F2 resonant vowels) + species foley + signature harmonic accompaniment!
     */
    private fun synthMascotVoice(mascotId: String, variant: Int): ShortArray {
        val v = Math.floorMod(variant, 3)
        return when (mascotId) {
            "mascot_pip" -> {
                // PIP (Spark Fox): Playful formant-filtered "Nyaa~pip-pip!" vowel chirp + crackling electric spark bells
                val buf = DoubleArray((SAMPLE_RATE * 540) / 1000)
                val syllables = when (v) {
                    0 -> listOf(
                        // "Nyaa~" (opening mouth F1 650->1120 Hz, F2 1500->2380 Hz) + "pip-pip!"
                        FormantSyllable(520.0, 940.0, 0, 145, 650.0, 1120.0, 1500.0, 2380.0, gain = 0.85, flutterHz = 28.0, flutterDepth = 0.08, curveExp = 0.75),
                        FormantSyllable(880.0, 1280.0, 165, 85, 820.0, 1180.0, 1850.0, 2520.0, gain = 0.88, curveExp = 1.2),
                        FormantSyllable(1040.0, 1520.0, 268, 125, 880.0, 1240.0, 1950.0, 2650.0, gain = 0.92, vibratoHz = 9.0, vibratoDepth = 0.025)
                    )
                    1 -> listOf(
                        // "Yip-yip-yaa!"
                        FormantSyllable(740.0, 1180.0, 0, 82, 760.0, 1140.0, 1750.0, 2450.0, gain = 0.86),
                        FormantSyllable(860.0, 1340.0, 98, 82, 820.0, 1200.0, 1850.0, 2550.0, gain = 0.88),
                        FormantSyllable(680.0, 1460.0, 196, 175, 700.0, 1250.0, 1650.0, 2620.0, gain = 0.92, flutterHz = 26.0, flutterDepth = 0.07, curveExp = 0.8)
                    )
                    else -> listOf(
                        // Purr-trill + joyful fox leap!
                        FormantSyllable(460.0, 780.0, 0, 135, 620.0, 980.0, 1480.0, 2150.0, gain = 0.84, flutterHz = 32.0, flutterDepth = 0.14),
                        FormantSyllable(820.0, 1380.0, 155, 115, 780.0, 1180.0, 1800.0, 2520.0, gain = 0.90),
                        FormantSyllable(1120.0, 1580.0, 285, 130, 860.0, 1240.0, 1960.0, 2680.0, gain = 0.92)
                    )
                }
                mixFormantVoiceInto(buf, syllables)
                // Layer Pip's signature crackling emerald/gold spark bells underneath
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(1046.50, 45, 120, SynthInstrument.CELESTA_BELL, gain = 0.34, malletClick = 0.50),
                        NoteEvent(1318.51, 145, 130, SynthInstrument.CELESTA_BELL, gain = 0.38, malletClick = 0.50),
                        NoteEvent(1567.98, 255, 220, SynthInstrument.CELESTA_BELL, gain = 0.44, malletClick = 0.55)
                    )
                )
                applyStudioReverb(buf, wet = 0.20)
                finalizePcm(buf)
            }

            "mascot_mochi" -> {
                // MOCHI (Cloud Bunny): Cute bouncy "Pyon-pyon~kyaa!" spring hop + sakura music-box celesta chord
                val buf = DoubleArray((SAMPLE_RATE * 560) / 1000)
                // Bouncy spring hop plops
                mixBubblePop(buf, startMs = 0, durationMs = 45, startHz = 340.0, endHz = 960.0, gain = 0.55)
                mixBubblePop(buf, startMs = 130, durationMs = 45, startHz = 410.0, endHz = 1120.0, gain = 0.58)
                val syllables = when (v) {
                    0 -> listOf(
                        // "Pyon~pyon~yip!"
                        FormantSyllable(620.0, 1140.0, 8, 110, 740.0, 1180.0, 1820.0, 2580.0, gain = 0.84, curveExp = 1.35),
                        FormantSyllable(720.0, 1280.0, 138, 110, 780.0, 1220.0, 1920.0, 2660.0, gain = 0.88, curveExp = 1.35),
                        FormantSyllable(980.0, 1540.0, 268, 165, 860.0, 1280.0, 2050.0, 2760.0, gain = 0.90, vibratoHz = 7.5, vibratoDepth = 0.022)
                    )
                    1 -> listOf(
                        // Cute bunny giggle cascade (4 bubbly high syllables)
                        FormantSyllable(880.0, 1240.0, 0, 75, 820.0, 1180.0, 1950.0, 2580.0, gain = 0.82),
                        FormantSyllable(960.0, 1340.0, 88, 75, 840.0, 1220.0, 2020.0, 2640.0, gain = 0.85),
                        FormantSyllable(1040.0, 1440.0, 176, 80, 860.0, 1250.0, 2080.0, 2700.0, gain = 0.88),
                        FormantSyllable(840.0, 1560.0, 270, 170, 780.0, 1280.0, 1950.0, 2780.0, gain = 0.92, curveExp = 0.8)
                    )
                    else -> listOf(
                        FormantSyllable(580.0, 1080.0, 0, 130, 720.0, 1150.0, 1780.0, 2520.0, gain = 0.85, curveExp = 1.25),
                        FormantSyllable(860.0, 1480.0, 150, 210, 820.0, 1260.0, 1980.0, 2720.0, gain = 0.90, vibratoHz = 7.0, vibratoDepth = 0.025)
                    )
                }
                mixFormantVoiceInto(buf, syllables)
                // Dreamy pastel music-box chord
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(659.25, 30, 260, SynthInstrument.CELESTA_BELL, gain = 0.34, malletClick = 0.35),
                        NoteEvent(830.61, 110, 260, SynthInstrument.CELESTA_BELL, gain = 0.36, malletClick = 0.35),
                        NoteEvent(987.77, 190, 260, SynthInstrument.CELESTA_BELL, gain = 0.40, malletClick = 0.40),
                        NoteEvent(1318.51, 270, 240, SynthInstrument.CELESTA_BELL, gain = 0.44, malletClick = 0.45)
                    )
                )
                applyStudioReverb(buf, wet = 0.26)
                finalizePcm(buf)
            }

            "mascot_kibo" -> {
                // KIBO (Scholar Owl): Rich wooden ocarina/owl "Hoo-hoo... HOO-hoo!" (rounded 'oo' vowel F1 380 Hz, F2 920 Hz)
                // with authentic 24 Hz owl throat flutter + syncopated bamboo marimba flourish!
                val buf = DoubleArray((SAMPLE_RATE * 600) / 1000)
                val syllables = when (v) {
                    0 -> listOf(
                        FormantSyllable(440.0, 493.88, 0, 105, 360.0, 420.0, 880.0, 960.0, gain = 0.86, flutterHz = 24.0, flutterDepth = 0.11, breathiness = 0.12),
                        FormantSyllable(440.0, 523.25, 122, 105, 360.0, 430.0, 880.0, 980.0, gain = 0.88, flutterHz = 24.0, flutterDepth = 0.11, breathiness = 0.12),
                        FormantSyllable(587.33, 659.25, 250, 225, 390.0, 460.0, 920.0, 1080.0, gain = 0.94, vibratoHz = 6.2, vibratoDepth = 0.022, flutterHz = 25.0, flutterDepth = 0.09, breathiness = 0.10)
                    )
                    1 -> listOf(
                        FormantSyllable(392.00, 440.00, 0, 95, 350.0, 410.0, 850.0, 940.0, gain = 0.84, flutterHz = 23.0, flutterDepth = 0.10, breathiness = 0.12),
                        FormantSyllable(523.25, 587.33, 115, 145, 380.0, 450.0, 910.0, 1040.0, gain = 0.90, flutterHz = 25.0, flutterDepth = 0.12, breathiness = 0.10),
                        FormantSyllable(659.25, 783.99, 280, 195, 410.0, 490.0, 960.0, 1150.0, gain = 0.92, vibratoHz = 6.5, vibratoDepth = 0.020, breathiness = 0.10)
                    )
                    else -> listOf(
                        FormantSyllable(493.88, 587.33, 0, 140, 370.0, 440.0, 890.0, 1020.0, gain = 0.88, flutterHz = 26.0, flutterDepth = 0.13, breathiness = 0.12),
                        FormantSyllable(587.33, 739.99, 160, 110, 390.0, 470.0, 940.0, 1120.0, gain = 0.90, breathiness = 0.10),
                        FormantSyllable(739.99, 880.00, 290, 190, 420.0, 510.0, 980.0, 1220.0, gain = 0.94, vibratoHz = 6.0, vibratoDepth = 0.022, breathiness = 0.10)
                    )
                }
                mixFormantVoiceInto(buf, syllables)
                // Syncopated scholar Kalimba/Marimba accompaniment
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(440.00, 10, 130, SynthInstrument.KALIMBA_TINE, gain = 0.44, malletClick = 0.55),
                        NoteEvent(554.37, 130, 140, SynthInstrument.KALIMBA_TINE, gain = 0.48, malletClick = 0.55),
                        NoteEvent(659.25, 255, 220, SynthInstrument.KALIMBA_TINE, gain = 0.54, malletClick = 0.60),
                        NoteEvent(880.00, 325, 210, SynthInstrument.KALIMBA_TINE, gain = 0.52, malletClick = 0.55)
                    )
                )
                applyStudioReverb(buf, wet = 0.22)
                finalizePcm(buf)
            }

            "mascot_astro" -> {
                // LUMI (Starlight Axolotl): Iconic 3-stage underwater bubble pop "Blub-blub-POP! ~ Kyaa!"
                // + glittering bioluminescent water-harp ripple!
                val buf = DoubleArray((SAMPLE_RATE * 580) / 1000)
                // 3-stage accelerating liquid bubble pops!
                mixBubblePop(buf, startMs = 0, durationMs = 44, startHz = 240.0, endHz = 780.0, gain = 0.78)
                mixBubblePop(buf, startMs = 68, durationMs = 42, startHz = 320.0, endHz = 960.0, gain = 0.82)
                mixBubblePop(buf, startMs = 134, durationMs = 38, startHz = 440.0, endHz = 1320.0, gain = 0.88)
                mixBubblePop(buf, startMs = 178, durationMs = 26, startHz = 860.0, endHz = 180.0, gain = 0.68)

                // Cute aquatic axolotl vowel chirp after the bubble pops
                val chirp = when (v) {
                    0 -> listOf(
                        FormantSyllable(680.0, 1380.0, 195, 190, 720.0, 1220.0, 1780.0, 2650.0, gain = 0.88, vibratoHz = 8.5, vibratoDepth = 0.026, curveExp = 1.35)
                    )
                    1 -> listOf(
                        FormantSyllable(760.0, 1240.0, 190, 100, 740.0, 1180.0, 1820.0, 2540.0, gain = 0.86, curveExp = 1.3),
                        FormantSyllable(940.0, 1560.0, 305, 155, 820.0, 1280.0, 1960.0, 2740.0, gain = 0.90, curveExp = 1.3)
                    )
                    else -> listOf(
                        FormantSyllable(620.0, 1480.0, 190, 210, 680.0, 1250.0, 1720.0, 2680.0, gain = 0.90, flutterHz = 28.0, flutterDepth = 0.08, curveExp = 1.4)
                    )
                }
                mixFormantVoiceInto(buf, chirp)

                // Bioluminescent water-harp shimmer
                val harpNotes = doubleArrayOf(587.33, 739.99, 880.00, 1174.66, 1479.98)
                mixEventsInto(
                    buf,
                    harpNotes.mapIndexed { i, hz ->
                        NoteEvent(hz, 160 + i * 52, 210, SynthInstrument.LIQUID_HARP, gain = 0.44)
                    }
                )
                applyStudioReverb(buf, wet = 0.28)
                finalizePcm(buf)
            }

            "mascot_bloop" -> {
                // BYTE (8-Bit Pixel Bot): Charismatic R2-D2 / GameBoy droid vocalization!
                // Rapid sample-and-hold 25%-pulse bleeps + expressive droid whistle bend + 8-bit 1-Up coin chord!
                val buf = DoubleArray((SAMPLE_RATE * 540) / 1000)
                val bleepSeq = when (v) {
                    0 -> doubleArrayOf(880.0, 1760.0, 1174.66, 2093.0, 1318.51, 2637.02)
                    1 -> doubleArrayOf(1046.5, 1567.98, 987.77, 1975.53, 1318.51, 2349.32)
                    else -> doubleArrayOf(783.99, 1567.98, 1318.51, 2093.0, 1760.0, 2637.02)
                }
                val events = mutableListOf<NoteEvent>()
                bleepSeq.forEachIndexed { i, hz ->
                    events.add(
                        NoteEvent(
                            freqHz = hz * 0.65,
                            startMs = i * 32,
                            durationMs = 29,
                            instrument = SynthInstrument.NES_PULSE_25,
                            gain = 0.80,
                            slideToHz = hz * 0.72,
                            attackMs = 0.6
                        )
                    )
                }
                // Expressive R2-D2 happy droid whistle bend + Mario Coin interval finish!
                events.add(NoteEvent(680.0, 200, 115, SynthInstrument.NES_PULSE_25, gain = 0.84, slideToHz = 1480.0, attackMs = 1.0))
                events.add(NoteEvent(987.77, 325, 55, SynthInstrument.NES_PULSE_25, gain = 0.86, attackMs = 0.8))
                events.add(NoteEvent(1318.51, 380, 145, SynthInstrument.NES_PULSE_25, gain = 0.90, attackMs = 0.8))
                events.add(NoteEvent(659.25, 380, 140, SynthInstrument.NES_SQUARE_50, gain = 0.36, attackMs = 1.0))
                mixEventsInto(buf, events)
                finalizePcm(buf)
            }

            "mascot_pebble" -> {
                // AERO (Arc-Suit Hero): Deep jet-turbine spool-up (140 Hz -> 1380 Hz) + dual repulsor capacitor
                // charge + crisp Iron-Man HUD target-lock double chirp + heroic plasma power chord!
                val buf = DoubleArray((SAMPLE_RATE * 620) / 1000)
                val pitchMul = when (v) {
                    0 -> 1.0
                    1 -> 1.122
                    else -> 1.259
                }
                // 1. Jet-turbine spool-up + sub-bass thruster ignition
                mixEventsInto(
                    buf,
                    listOf(
                        NoteEvent(145.0 * pitchMul, 0, 220, SynthInstrument.PLASMA_SYNTH, gain = 0.72, slideToHz = 1120.0 * pitchMul, attackMs = 2.0),
                        NoteEvent(72.0, 0, 190, SynthInstrument.RHODES_CHORD, gain = 0.64, slideToHz = 195.0, attackMs = 3.0),
                        // 2. Crisp HUD visor target-lock double chirp ("CHIRP-CHIRP!")
                        NoteEvent(1980.0 * pitchMul, 175, 28, SynthInstrument.PLASMA_SYNTH, gain = 0.64, slideToHz = 2640.0 * pitchMul, attackMs = 0.8),
                        NoteEvent(2320.0 * pitchMul, 212, 32, SynthInstrument.PLASMA_SYNTH, gain = 0.70, slideToHz = 3120.0 * pitchMul, attackMs = 0.8),
                        // 3. Repulsor palm blast sub-drop + heroic crimson-and-gold Arc-Reactor power chord!
                        NoteEvent(175.0, 250, 210, SynthInstrument.RHODES_CHORD, gain = 0.82, slideToHz = 44.0, attackMs = 1.2),
                        NoteEvent(440.0 * pitchMul, 252, 320, SynthInstrument.PLASMA_SYNTH, gain = 0.74, attackMs = 2.5),
                        NoteEvent(659.25 * pitchMul, 275, 300, SynthInstrument.PLASMA_SYNTH, gain = 0.80, attackMs = 2.5),
                        NoteEvent(880.0 * pitchMul, 300, 285, SynthInstrument.PLASMA_SYNTH, gain = 0.86, attackMs = 2.5)
                    )
                )
                // Add heroic robotic vocoder cheer vowel on top of the arc-chord
                mixFormantVoiceInto(
                    buf,
                    listOf(
                        FormantSyllable(
                            startHz = 440.0 * pitchMul,
                            endHz = 880.0 * pitchMul,
                            startMs = 248,
                            durationMs = 240,
                            f1StartHz = 580.0,
                            f1EndHz = 980.0,
                            f2StartHz = 1420.0,
                            f2EndHz = 2240.0,
                            gain = 0.68,
                            flutterHz = 36.0,
                            flutterDepth = 0.12
                        )
                    )
                )
                applyStudioReverb(buf, wet = 0.24)
                finalizePcm(buf)
            }

            else -> synthMascotVoice("mascot_pip", v)
        }
    }

    /**
     * Bespoke 950ms Mascot Unlock Showcase Fanfare combining each mascot's musical theme
     * with their signature vocal cheer at the climax!
     */
    private fun synthMascotUnlockFanfare(mascotId: String): ShortArray {
        val voicePcm = synthMascotVoice(mascotId, 0)
        val fanfarePcm = when (mascotId) {
            "mascot_bloop" -> synthChestOpen(SoundPackPreset.ARCADE)
            "mascot_pebble" -> synthChestOpen(SoundPackPreset.CYBER)
            "mascot_kibo" -> synthChestOpen(SoundPackPreset.WOOD)
            else -> synthChestOpen(SoundPackPreset.CRYSTAL)
        }
        val offsetSamples = (SAMPLE_RATE * 260) / 1000
        val totalLen = maxOf(fanfarePcm.size, offsetSamples + voicePcm.size)
        val out = ShortArray(totalLen)
        for (i in 0 until totalLen) {
            val a = if (i < fanfarePcm.size) fanfarePcm[i].toInt() else 0
            val b = if (i >= offsetSamples && (i - offsetSamples) < voicePcm.size) voicePcm[i - offsetSamples].toInt() else 0
            out[i] = ((a * 0.78 + b * 0.88).toInt()).coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    // =========================================================================
    // CORE PHYSICAL DSP & FORMANT VOCAL SYNTHESIS PRIMITIVES
    // =========================================================================

    private fun renderEvents(
        totalMs: Int,
        reverbWet: Double,
        events: List<NoteEvent>
    ): ShortArray {
        val totalSamples = ((SAMPLE_RATE.toLong() * totalMs) / 1000L).toInt().coerceAtLeast(64)
        val buf = DoubleArray(totalSamples)
        mixEventsInto(buf, events)
        if (reverbWet > 0.005) {
            applyStudioReverb(buf, wet = reverbWet)
        }
        return finalizePcm(buf)
    }

    private fun mixEventsInto(buf: DoubleArray, events: List<NoteEvent>) {
        for (ev in events) {
            val startIdx = ((SAMPLE_RATE.toLong() * ev.startMs) / 1000L).toInt().coerceAtLeast(0)
            val durSamples = ((SAMPLE_RATE.toLong() * ev.durationMs) / 1000L).toInt().coerceAtLeast(16)
            if (startIdx >= buf.size) continue
            val endIdx = (startIdx + durSamples).coerceAtMost(buf.size)
            val attackSamples = ((ev.attackMs / 1000.0) * SAMPLE_RATE).coerceAtLeast(8.0)

            var phase = 0.0
            var detunePhaseA = 0.0
            var detunePhaseB = 0.0
            var clickNoiseState = 0x5A3C91E7

            for (i in startIdx until endIdx) {
                val localIdx = i - startIdx
                val progress = localIdx.toDouble() / durSamples.toDouble()
                val tSec = localIdx.toDouble() / SAMPLE_RATE.toDouble()

                val curHz = ev.freqHz + (ev.slideToHz - ev.freqHz) * progress
                val step = (2.0 * PI * curHz) / SAMPLE_RATE.toDouble()
                phase += step

                // Natural percussion/keyboard amplitude envelope
                val attackEnv = (localIdx / attackSamples).coerceIn(0.0, 1.0)
                val releaseEnv = ((endIdx - i) / (SAMPLE_RATE * 0.008)).coerceIn(0.0, 1.0)
                val decayRate = when (ev.instrument) {
                    SynthInstrument.CELESTA_BELL -> 4.2
                    SynthInstrument.KALIMBA_TINE -> 5.4
                    SynthInstrument.NES_PULSE_25, SynthInstrument.NES_SQUARE_50 -> 1.8
                    SynthInstrument.PLASMA_SYNTH -> 2.8
                    SynthInstrument.RHODES_CHORD -> 2.4
                    SynthInstrument.OCARINA_WOOD -> 2.2
                    SynthInstrument.LIQUID_HARP -> 4.6
                }
                val env = attackEnv * releaseEnv * exp(-decayRate * progress)

                val wave = when (ev.instrument) {
                    SynthInstrument.CELESTA_BELL -> {
                        // Duolingo Celesta + Glockenspiel bell overtone (inharmonic 5.8x bell chime that decays fast)
                        val bellShimmer = exp(-14.0 * progress) * 0.24 * sin(phase * 5.8)
                        val octave = exp(-7.5 * progress) * 0.34 * sin(phase * 2.0)
                        val twelfth = exp(-9.0 * progress) * 0.16 * sin(phase * 3.0)
                        sin(phase) * 0.72 + octave + twelfth + bellShimmer
                    }

                    SynthInstrument.NES_PULSE_25 -> {
                        // Authentic 25% duty cycle NES pulse wave
                        val wrapped = phase % (2.0 * PI)
                        if (wrapped < 0.5 * PI) 0.82 else -0.28
                    }

                    SynthInstrument.NES_SQUARE_50 -> {
                        // Authentic 50% square wave + quantized 8-bit triangle sub-octave
                        val wrapped = phase % (2.0 * PI)
                        val sq = if (wrapped < PI) 0.65 else -0.65
                        val triRaw = (2.0 / PI) * kotlin.math.asin(sin(phase * 0.5))
                        val tri8Bit = kotlin.math.round(triRaw * 8.0) / 8.0
                        sq * 0.68 + tri8Bit * 0.42
                    }

                    SynthInstrument.KALIMBA_TINE -> {
                        // Physical Kalimba thumb-piano: warm fundamental + fast metallic 2.92x tine overtone + 0.5x gourd resonance
                        val tineMetal = exp(-16.0 * progress) * 0.45 * sin(phase * 2.92)
                        val secondHarm = exp(-8.0 * progress) * 0.24 * sin(phase * 2.0)
                        val woodBox = exp(-5.0 * progress) * 0.26 * sin(phase * 0.5)
                        sin(phase) * 0.76 + secondHarm + tineMetal + woodBox
                    }

                    SynthInstrument.PLASMA_SYNTH -> {
                        // Sci-Fi HUD: dual chorus-detuned FM plasma synth (+7 / -7 cents unison)
                        detunePhaseA += step * 1.0042
                        detunePhaseB += step * 0.9958
                        val fmMod = sin(phase * 2.0) * (1.25 * exp(-5.5 * progress) + 0.35)
                        val core = sin(phase + fmMod)
                        val chorusA = sin(detunePhaseA + fmMod * 0.7)
                        val chorusB = sin(detunePhaseB + fmMod * 0.7)
                        (core * 0.52 + chorusA * 0.34 + chorusB * 0.34)
                    }

                    SynthInstrument.RHODES_CHORD -> {
                        // Warm Neo-Soul Fender Rhodes electric piano with gentle 5.5 Hz stereo-style tremolo
                        val tine = exp(-11.0 * progress) * 0.22 * sin(phase * 3.0)
                        val warm2nd = exp(-4.5 * progress) * 0.28 * sin(phase * 2.0)
                        val tremolo = 1.0 - 0.12 * (0.5 + 0.5 * sin(2.0 * PI * 5.5 * tSec))
                        (sin(phase) * 0.82 + warm2nd + tine) * tremolo
                    }

                    SynthInstrument.OCARINA_WOOD -> {
                        sin(phase) * 0.85 + 0.18 * sin(phase * 3.0) * exp(-4.0 * progress)
                    }

                    SynthInstrument.LIQUID_HARP -> {
                        val mod = sin(phase * 3.0) * 0.45 * exp(-7.0 * progress)
                        sin(phase + mod) * 0.78 + 0.28 * sin(phase * 2.0) * exp(-5.0 * progress)
                    }
                }

                // Optional physical wood/metal mallet strike transient in the first 4.5ms
                var malletSample = 0.0
                if (ev.malletClick > 0.01 && tSec < 0.0048) {
                    clickNoiseState = clickNoiseState xor (clickNoiseState shl 13)
                    clickNoiseState = clickNoiseState xor (clickNoiseState ushr 17)
                    clickNoiseState = clickNoiseState xor (clickNoiseState shl 5)
                    val white = (clickNoiseState and 0x7FFF).toDouble() / 16384.0 - 1.0
                    val clickEnv = exp(-tSec * 920.0)
                    val woodStrike = sin(2.0 * PI * (curHz * 3.4) * tSec) * 0.65 + white * 0.35
                    malletSample = woodStrike * clickEnv * ev.malletClick
                }

                buf[i] += (wave * env + malletSample) * ev.gain
            }
        }
    }

    /**
     * Tactile Suction-Cup Bubble Pop / Water-Drop Plop (Candy Crush / Two Dots / Lumi Axolotl style).
     * Downward pitch sweep (`780 Hz -> 140 Hz` in 26ms) produces a crisp suction-cup pop;
     * upward pitch whip (`280 Hz -> 940 Hz` in 38ms) produces a juicy water-drop plop!
     */
    private fun mixBubblePop(
        buf: DoubleArray,
        startMs: Int,
        durationMs: Int,
        startHz: Double,
        endHz: Double,
        gain: Double
    ) {
        val startIdx = ((SAMPLE_RATE.toLong() * startMs) / 1000L).toInt().coerceAtLeast(0)
        val durSamples = ((SAMPLE_RATE.toLong() * durationMs) / 1000L).toInt().coerceAtLeast(16)
        if (startIdx >= buf.size) return
        val endIdx = (startIdx + durSamples).coerceAtMost(buf.size)

        var phase = 0.0
        for (i in startIdx until endIdx) {
            val local = i - startIdx
            val progress = local.toDouble() / durSamples.toDouble()
            // Fast exponential pitch curve gives the authentic liquid cavity snap
            val shaped = if (endHz > startHz) progress.pow(1.65) else 1.0 - (1.0 - progress).pow(2.2)
            val hz = startHz + (endHz - startHz) * shaped
            phase += (2.0 * PI * hz) / SAMPLE_RATE.toDouble()

            val env = sin(PI * progress).pow(0.75) * exp(-1.6 * progress)
            val lipSnap = if (progress > 0.72) sin(phase * 2.4) * 0.28 * (1.0 - progress) * 3.5 else 0.0
            buf[i] += (sin(phase) * 0.88 + lipSnap) * env * gain
        }
    }

    /**
     * Zen ASMR Lubed Custom Mechanical Keycap "Thock" (16ms PBT switch bottom-out + cushioned air).
     */
    private fun mixKeycapThock(
        buf: DoubleArray,
        startMs: Int,
        pitchScale: Double,
        gain: Double
    ) {
        val startIdx = ((SAMPLE_RATE.toLong() * startMs) / 1000L).toInt().coerceAtLeast(0)
        val durSamples = ((SAMPLE_RATE.toLong() * 22) / 1000L).toInt()
        if (startIdx >= buf.size) return
        val endIdx = (startIdx + durSamples).coerceAtMost(buf.size)

        var phaseA = 0.0
        var phaseB = 0.0
        var rng = 0x1F3D5B79
        var lpNoise = 0.0

        for (i in startIdx until endIdx) {
            val local = i - startIdx
            val progress = local.toDouble() / durSamples.toDouble()
            val tSec = local.toDouble() / SAMPLE_RATE.toDouble()

            // Deep PBT housing resonance (330 Hz -> 92 Hz) + stem bottom-out knock (680 Hz -> 190 Hz)
            val hzA = (330.0 - 238.0 * progress.pow(0.55)) * pitchScale
            val hzB = (680.0 - 490.0 * progress.pow(0.45)) * pitchScale
            phaseA += (2.0 * PI * hzA) / SAMPLE_RATE.toDouble()
            phaseB += (2.0 * PI * hzB) / SAMPLE_RATE.toDouble()

            rng = rng xor (rng shl 13)
            rng = rng xor (rng ushr 17)
            rng = rng xor (rng shl 5)
            val white = (rng and 0x7FFF).toDouble() / 16384.0 - 1.0
            lpNoise = lpNoise * 0.78 + white * 0.22 // Low-passed warm switch cushion

            val envA = exp(-tSec * 195.0)
            val envB = exp(-tSec * 360.0)
            val sample = (sin(phaseA) * 0.72 * envA) + (sin(phaseB) * 0.38 * envB) + (lpNoise * 0.26 * envB)
            buf[i] += sample * gain
        }
    }

    /**
     * Authentic 8-Bit NES LFSR Noise Channel for retro block blasts & power-downs.
     */
    private fun mixNesNoise(
        buf: DoubleArray,
        startMs: Int,
        durationMs: Int,
        crunch: Int,
        gain: Double
    ) {
        val startIdx = ((SAMPLE_RATE.toLong() * startMs) / 1000L).toInt().coerceAtLeast(0)
        val durSamples = ((SAMPLE_RATE.toLong() * durationMs) / 1000L).toInt().coerceAtLeast(16)
        if (startIdx >= buf.size) return
        val endIdx = (startIdx + durSamples).coerceAtMost(buf.size)

        var lfsr = 0x4321
        var heldSample = 0.5
        val holdStep = crunch.coerceAtLeast(1)

        for (i in startIdx until endIdx) {
            val local = i - startIdx
            val progress = local.toDouble() / durSamples.toDouble()
            if (local % holdStep == 0) {
                val bit = ((lfsr shr 0) xor (lfsr shr 1)) and 1
                lfsr = (lfsr shr 1) or (bit shl 14)
                heldSample = if ((lfsr and 1) == 1) 0.75 else -0.75
            }
            val env = (1.0 - progress).pow(1.4)
            buf[i] += heldSample * env * gain
        }
    }

    /**
     * 2-Formant Vocal Tract Synthesizer (`F1` mouth opening + `F2` tongue vowel position)
     * that turns harmonic glottal pulses into lifelike, expressive character vowel voices!
     */
    private fun mixFormantVoiceInto(buf: DoubleArray, syllables: List<FormantSyllable>) {
        for (syl in syllables) {
            val startIdx = ((SAMPLE_RATE.toLong() * syl.startMs) / 1000L).toInt().coerceAtLeast(0)
            val durSamples = ((SAMPLE_RATE.toLong() * syl.durationMs) / 1000L).toInt().coerceAtLeast(24)
            if (startIdx >= buf.size) continue
            val endIdx = (startIdx + durSamples).coerceAtMost(buf.size)

            var phase = 0.0
            var rng = 0x7A2B9C4D

            // 2-pole resonant bandpass filter states for Formant 1 (F1) and Formant 2 (F2)
            var f1Y1 = 0.0
            var f1Y2 = 0.0
            var f2Y1 = 0.0
            var f2Y2 = 0.0

            val attackSamples = (SAMPLE_RATE * 0.008).coerceAtLeast(12.0)
            val releaseSamples = (SAMPLE_RATE * 0.016).coerceAtLeast(24.0)

            for (i in startIdx until endIdx) {
                val local = i - startIdx
                val progress = local.toDouble() / durSamples.toDouble()
                val tSec = local.toDouble() / SAMPLE_RATE.toDouble()

                val shaped = progress.pow(syl.curveExp)
                val baseHz = syl.startHz + (syl.endHz - syl.startHz) * shaped
                val vib = if (syl.vibratoHz > 0.0) {
                    1.0 + syl.vibratoDepth * sin(2.0 * PI * syl.vibratoHz * tSec)
                } else {
                    1.0
                }
                val curHz = (baseHz * vib).coerceIn(120.0, 2800.0)
                phase += (2.0 * PI * curHz) / SAMPLE_RATE.toDouble()

                // Harmonic-rich glottal vocal cord source (fundamental + 5 overtones + breath)
                val glottal = sin(phase) * 0.58 +
                    sin(phase * 2.0) * 0.42 +
                    sin(phase * 3.0) * 0.28 +
                    sin(phase * 4.0) * 0.18 +
                    sin(phase * 5.0) * 0.11

                rng = rng xor (rng shl 13)
                rng = rng xor (rng ushr 17)
                rng = rng xor (rng shl 5)
                val breath = ((rng and 0x7FFF).toDouble() / 16384.0 - 1.0) * syl.breathiness
                val source = glottal + breath

                // Dynamic Formant 1 & Formant 2 resonators
                val f1Hz = (syl.f1StartHz + (syl.f1EndHz - syl.f1StartHz) * progress).coerceIn(250.0, 1600.0)
                val f2Hz = (syl.f2StartHz + (syl.f2EndHz - syl.f2StartHz) * progress).coerceIn(750.0, 3200.0)

                val r1 = exp(-PI * 110.0 / SAMPLE_RATE.toDouble())
                val a1F1 = 2.0 * r1 * cos(2.0 * PI * f1Hz / SAMPLE_RATE.toDouble())
                val b1F1 = -(r1 * r1)
                val f1Out = (1.0 - r1) * source + a1F1 * f1Y1 + b1F1 * f1Y2
                f1Y2 = f1Y1
                f1Y1 = f1Out

                val r2 = exp(-PI * 165.0 / SAMPLE_RATE.toDouble())
                val a1F2 = 2.0 * r2 * cos(2.0 * PI * f2Hz / SAMPLE_RATE.toDouble())
                val b1F2 = -(r2 * r2)
                val f2Out = (1.0 - r2) * source + a1F2 * f2Y1 + b1F2 * f2Y2
                f2Y2 = f2Y1
                f2Y1 = f2Out

                val vocalSample = f1Out * 0.65 + f2Out * 0.52 + sin(phase) * 0.30

                val attack = (local / attackSamples).coerceIn(0.0, 1.0)
                val release = ((endIdx - i) / releaseSamples).coerceIn(0.0, 1.0)
                val flutter = if (syl.flutterHz > 0.0) {
                    1.0 - syl.flutterDepth * (0.5 + 0.5 * sin(2.0 * PI * syl.flutterHz * tSec))
                } else {
                    1.0
                }
                val env = attack * release * sin(PI * progress.pow(0.72)).coerceAtLeast(0.18) * flutter

                buf[i] += vocalSample * env * syl.gain
            }
        }
    }

    /**
     * Studio 3-Tap Plate Reverb (31ms, 57ms, and 89ms reflections) that gives Duolingo bells,
     * Kalimba chords, Sci-Fi synths, and Mascot Voices lush, professional depth.
     */
    private fun applyStudioReverb(buf: DoubleArray, wet: Double) {
        val d1 = (SAMPLE_RATE * 0.031).toInt()
        val d2 = (SAMPLE_RATE * 0.057).toInt()
        val d3 = (SAMPLE_RATE * 0.089).toInt()
        val copy = buf.copyOf()
        for (i in buf.indices) {
            var refl = 0.0
            if (i >= d1) refl += copy[i - d1] * 0.52
            if (i >= d2) refl += copy[i - d2] * 0.32
            if (i >= d3) refl += copy[i - d3] * 0.18
            buf[i] = copy[i] * (1.0 - wet * 0.35) + refl * wet
        }
    }

    private fun finalizePcm(buf: DoubleArray): ShortArray {
        val out = ShortArray(buf.size)
        var peak = 0.01
        for (v in buf) {
            val a = abs(v)
            if (a > peak) peak = a
        }
        val norm = if (peak > 0.95) 0.95 / peak else 1.0
        for (i in buf.indices) {
            val limited = tanh(buf[i] * norm * 1.18)
            out[i] = (limited * 30500.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun writeWavFile(file: File, pcm: ShortArray) {
        val dataBytes = pcm.size * 2
        val totalBytes = 36 + dataBytes
        val header = ByteArray(44)

        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        writeIntLE(header, 4, totalBytes)
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        writeIntLE(header, 16, 16)
        writeShortLE(header, 20, 1)
        writeShortLE(header, 22, 1)
        writeIntLE(header, 24, SAMPLE_RATE)
        writeIntLE(header, 28, SAMPLE_RATE * 2)
        writeShortLE(header, 32, 2)
        writeShortLE(header, 34, 16)
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        writeIntLE(header, 40, dataBytes)

        val pcmBytes = ByteArray(dataBytes)
        var j = 0
        for (s in pcm) {
            val v = s.toInt()
            pcmBytes[j++] = (v and 0xFF).toByte()
            pcmBytes[j++] = ((v ushr 8) and 0xFF).toByte()
        }

        FileOutputStream(file).use { fos ->
            fos.write(header)
            fos.write(pcmBytes)
        }
    }

    private fun writeIntLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xFF).toByte()
        buf[offset + 2] = ((value ushr 16) and 0xFF).toByte()
        buf[offset + 3] = ((value ushr 24) and 0xFF).toByte()
    }

    private fun writeShortLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xFF).toByte()
    }
}
