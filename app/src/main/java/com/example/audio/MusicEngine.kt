package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Distinct musical atmospheres across NavyMaths.
 * Every scene performs a 16-bar (4-section A/B/C/D) evolving composition with subtle pass
 * variations so background audio stays musical, fresh, and non-repetitive.
 */
enum class MusicScene {
    NONE,
    AMBIENT_LOBBY,
    QUEST_ADVENTURE,
    SPEED_SPRINT,
    ARCADE_PLAY,
    BOSS_DUEL,
    DOJO_FOCUS
}

/**
 * User-selectable music vibe preset persisted in Room.
 */
enum class MusicStylePreset(
    val id: String,
    val label: String,
    val subtitle: String,
    val forcedScene: MusicScene?
) {
    AUTO("auto", "Adaptive", "Matches each screen & mode", null),
    LOFI("lofi", "Warm Lo-Fi", "Soft Rhodes & chill chords", MusicScene.AMBIENT_LOBBY),
    FOCUS("focus", "Focus Pulse", "Crisp rhythmic sprint flow", MusicScene.SPEED_SPRINT),
    ARCADE("arcade", "Arcade Groove", "Upbeat synth energy", MusicScene.ARCADE_PLAY),
    ADVENTURE("adventure", "Quest Bright", "Uplifting acoustic bells", MusicScene.QUEST_ADVENTURE),
    ZEN("zen", "Zen Study", "Calm pentatonic chimes", MusicScene.DOJO_FOCUS);

    companion object {
        fun fromId(id: String?): MusicStylePreset =
            entries.firstOrNull { it.id == id } ?: AUTO
    }
}

/**
 * 100% Offline, zero-dependency, studio-grade stereo procedural music engine.
 * - Streams 44.1 kHz stereo 16-bit PCM using a single dedicated background audio thread.
 * - Uses fast interpolated sine LUTs & pooled voice slots (zero per-frame heap allocations).
 * - Smoothly crossfades between scenes, ducks during victory/unlock fanfares, and suspends
 *   completely (0% CPU) when muted or when the app moves to the background.
 */
object MusicEngine {
    private const val SAMPLE_RATE = 44100
    private const val CHUNK_FRAMES = 1024 // ~23ms latency per chunk
    private const val MAX_VOICES = 20
    private const val LUT_SIZE = 2048
    private const val LUT_MASK = LUT_SIZE - 1

    private val sinLut = FloatArray(LUT_SIZE) { i ->
        sin(2.0 * PI * i.toDouble() / LUT_SIZE.toDouble()).toFloat()
    }

    private val wakeLock = Object()

    @Volatile
    private var enabled: Boolean = true

    @Volatile
    private var appForeground: Boolean = false

    @Volatile
    private var userVolume: Float = 0.55f

    @Volatile
    private var requestedScene: MusicScene = MusicScene.AMBIENT_LOBBY

    @Volatile
    private var stylePreset: MusicStylePreset = MusicStylePreset.AUTO

    @Volatile
    private var dynamicIntensity: Float = 0f // 0f..1f (raises energy on Fever/Final 15s)

    @Volatile
    private var duckUntilMs: Long = 0L

    @Volatile
    private var startedThread: Boolean = false

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
        ensureThreadRunning()
        synchronized(wakeLock) { wakeLock.notifyAll() }
    }

    fun setVolume(volume: Float) {
        userVolume = volume.coerceIn(0f, 1f)
    }

    fun setStylePreset(presetId: String) {
        stylePreset = MusicStylePreset.fromId(presetId)
        synchronized(wakeLock) { wakeLock.notifyAll() }
    }

    fun setScene(scene: MusicScene) {
        requestedScene = scene
        if (scene == MusicScene.AMBIENT_LOBBY || scene == MusicScene.DOJO_FOCUS) {
            dynamicIntensity = 0f
        }
        ensureThreadRunning()
        synchronized(wakeLock) { wakeLock.notifyAll() }
    }

    fun setIntensity(intensity: Float) {
        dynamicIntensity = intensity.coerceIn(0f, 1f)
    }

    fun setAppForeground(inForeground: Boolean) {
        appForeground = inForeground
        if (inForeground) {
            ensureThreadRunning()
        }
        synchronized(wakeLock) { wakeLock.notifyAll() }
    }

    /**
     * Smoothly ducks background music while a celebratory unlock or victory fanfare plays.
     */
    fun duckBriefly(durationMs: Long = 1050L) {
        val target = System.currentTimeMillis() + durationMs.coerceIn(300L, 2500L)
        if (target > duckUntilMs) {
            duckUntilMs = target
        }
    }

    private fun resolveEffectiveScene(): MusicScene {
        val req = requestedScene
        if (req == MusicScene.NONE) return MusicScene.NONE
        return stylePreset.forcedScene ?: req
    }

    @Synchronized
    private fun ensureThreadRunning() {
        if (startedThread) return
        startedThread = true
        val worker = Thread({ runAudioLoop() }, "NavyMaths-MusicEngine").apply {
            isDaemon = true
            priority = Thread.NORM_PRIORITY + 1
        }
        worker.start()
    }

    // ---- Pre-allocated Voice Pool (zero GC in render loop) ----

    private enum class VoiceKind {
        RHODES,
        PLUCK,
        PAD,
        BASS,
        CHIP_SOFT,
        KICK,
        SHAKER
    }

    private class SynthVoice {
        var active = false
        var kind = VoiceKind.RHODES
        var freq = 440f
        var endFreq = 440f
        var phase = 0f
        var phase2 = 0f
        var ageSamples = 0
        var totalSamples = 1
        var attackSamples = 100
        var decayRate = 4f
        var gain = 0.2f
        var panL = 0.707f
        var panR = 0.707f
        var noiseSeed = 1337
    }

    private val voices = Array(MAX_VOICES) { SynthVoice() }
    private var voiceCursor = 0

    private fun triggerVoice(
        kind: VoiceKind,
        midiNote: Int,
        durationSec: Float,
        gain: Float,
        pan: Float = 0f // -1f left .. +1f right
    ) {
        val freq = midiToHz(midiNote)
        triggerVoiceFreq(kind, freq, freq, durationSec, gain, pan)
    }

    private fun triggerVoiceFreq(
        kind: VoiceKind,
        startHz: Float,
        endHz: Float,
        durationSec: Float,
        gain: Float,
        pan: Float = 0f
    ) {
        var slot: SynthVoice? = null
        for (i in 0 until MAX_VOICES) {
            val idx = (voiceCursor + i) % MAX_VOICES
            if (!voices[idx].active) {
                slot = voices[idx]
                voiceCursor = (idx + 1) % MAX_VOICES
                break
            }
        }
        if (slot == null) {
            slot = voices[voiceCursor]
            voiceCursor = (voiceCursor + 1) % MAX_VOICES
        }

        val clampedPan = pan.coerceIn(-0.85f, 0.85f)
        val angle = (clampedPan + 1f) * 0.25f * PI.toFloat()

        slot.active = true
        slot.kind = kind
        slot.freq = startHz
        slot.endFreq = endHz
        slot.phase = 0f
        slot.phase2 = 0f
        slot.ageSamples = 0
        slot.totalSamples = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(64)
        slot.attackSamples = when (kind) {
            VoiceKind.PAD -> (0.20f * SAMPLE_RATE).toInt()
            VoiceKind.RHODES -> (0.010f * SAMPLE_RATE).toInt()
            VoiceKind.PLUCK -> (0.0035f * SAMPLE_RATE).toInt()
            VoiceKind.BASS -> (0.006f * SAMPLE_RATE).toInt()
            VoiceKind.CHIP_SOFT -> (0.004f * SAMPLE_RATE).toInt()
            VoiceKind.KICK -> (0.002f * SAMPLE_RATE).toInt()
            VoiceKind.SHAKER -> (0.002f * SAMPLE_RATE).toInt()
        }
        slot.decayRate = when (kind) {
            VoiceKind.PAD -> 1.8f
            VoiceKind.RHODES -> 2.8f
            VoiceKind.PLUCK -> 4.6f
            VoiceKind.BASS -> 3.4f
            VoiceKind.CHIP_SOFT -> 4.2f
            VoiceKind.KICK -> 7.5f
            VoiceKind.SHAKER -> 12.0f
        }
        slot.gain = gain
        slot.panL = kotlin.math.cos(angle)
        slot.panR = kotlin.math.sin(angle)
        slot.noiseSeed = (slot.noiseSeed * 1103515245 + 12345) xor voiceCursor
    }

    private fun clearAllVoices() {
        for (v in voices) v.active = false
    }

    private fun midiToHz(midi: Int): Float =
        (440.0 * 2.0.pow((midi - 69) / 12.0)).toFloat()

    private fun fastSin(phase01: Float): Float {
        val scaled = phase01 * LUT_SIZE
        val i0 = scaled.toInt() and LUT_MASK
        val i1 = (i0 + 1) and LUT_MASK
        val frac = scaled - scaled.toInt().toFloat()
        val s0 = sinLut[i0]
        return s0 + (sinLut[i1] - s0) * frac
    }

    // ---- 16-Bar Evolving Scene Arrangements (4 Harmonic Sections A/B/C/D per Scene) ----

    private data class ChordSpec(
        val bassMidi: Int,
        val chordMidi: IntArray,
        val melodyPool: IntArray
    )

    private data class SceneArrangement(
        val bpm: Float,
        val bars: List<ChordSpec>, // 16 bars = 4 evolving sections (A, B, C, D)
        val hasPercussion: Boolean,
        val hasKick: Boolean,
        val leadKind: VoiceKind,
        val chordKind: VoiceKind,
        val melodyDensity: Float,
        val sceneGain: Float
    )

    private val arrangements: Map<MusicScene, SceneArrangement> = mapOf(
        // 1. AMBIENT LOBBY — Warm Lo-Fi Felt Rhodes (F Major / D Minor, 84 BPM)
        MusicScene.AMBIENT_LOBBY to SceneArrangement(
            bpm = 84f,
            bars = listOf(
                // Section A (Cozy Home Warmth)
                ChordSpec(53, intArrayOf(65, 69, 72, 76), intArrayOf(77, 79, 81, 84, 86)), // Fmaj7
                ChordSpec(50, intArrayOf(62, 65, 69, 72), intArrayOf(74, 77, 79, 81, 84)), // Dm7
                ChordSpec(46, intArrayOf(62, 65, 69, 70), intArrayOf(74, 77, 79, 81, 86)), // Bbmaj7
                ChordSpec(48, intArrayOf(64, 67, 70, 74), intArrayOf(76, 79, 81, 84, 86)), // C9
                // Section B (Lifted Reflection)
                ChordSpec(57, intArrayOf(64, 67, 72, 76), intArrayOf(79, 81, 84, 86, 88)), // Am7
                ChordSpec(50, intArrayOf(62, 65, 69, 76), intArrayOf(77, 79, 81, 84, 86)), // Dm9
                ChordSpec(55, intArrayOf(62, 65, 70, 74), intArrayOf(77, 79, 82, 84, 86)), // Gm7
                ChordSpec(48, intArrayOf(65, 67, 70, 74), intArrayOf(77, 79, 81, 84, 86)), // C13sus4
                // Section C (Airy Sunbeam)
                ChordSpec(46, intArrayOf(62, 65, 69, 74), intArrayOf(77, 81, 84, 86, 89)), // Bbmaj9
                ChordSpec(57, intArrayOf(64, 67, 72, 74), intArrayOf(79, 81, 84, 86, 88)), // Am11
                ChordSpec(55, intArrayOf(62, 65, 70, 72), intArrayOf(77, 79, 81, 84, 86)), // Gm11
                ChordSpec(53, intArrayOf(65, 69, 72, 74), intArrayOf(77, 79, 81, 84, 89)), // F6/9
                // Section D (Gentle Turnaround)
                ChordSpec(50, intArrayOf(62, 65, 69, 72), intArrayOf(76, 77, 81, 84, 86)), // Dm7
                ChordSpec(55, intArrayOf(62, 65, 70, 74), intArrayOf(77, 79, 81, 84, 86)), // Gm7
                ChordSpec(46, intArrayOf(62, 65, 69, 70), intArrayOf(74, 77, 81, 84, 86)), // Bbmaj7
                ChordSpec(48, intArrayOf(64, 67, 72, 74), intArrayOf(76, 79, 81, 84, 86))  // Cadd9
            ),
            hasPercussion = false,
            hasKick = false,
            leadKind = VoiceKind.PLUCK,
            chordKind = VoiceKind.RHODES,
            melodyDensity = 0.50f,
            sceneGain = 0.85f
        ),

        // 2. QUEST ADVENTURE — Bright Acoustic Pluck & Marimba (C Major, 106 BPM)
        MusicScene.QUEST_ADVENTURE to SceneArrangement(
            bpm = 106f,
            bars = listOf(
                // Section A (Setting Out)
                ChordSpec(48, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 81, 84, 86)), // Cmaj9
                ChordSpec(47, intArrayOf(62, 67, 71, 74), intArrayOf(76, 79, 83, 86, 88)), // G/B
                ChordSpec(45, intArrayOf(64, 67, 72, 76), intArrayOf(79, 81, 84, 86, 88)), // Am9
                ChordSpec(53, intArrayOf(65, 69, 72, 76), intArrayOf(79, 81, 84, 88, 91)), // Fmaj7
                // Section B (Horizon Climb)
                ChordSpec(53, intArrayOf(65, 69, 72, 74), intArrayOf(76, 79, 81, 84, 86)), // F6
                ChordSpec(55, intArrayOf(62, 67, 71, 76), intArrayOf(79, 81, 83, 86, 88)), // G6
                ChordSpec(52, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 83, 86, 88)), // Em7
                ChordSpec(45, intArrayOf(64, 67, 72, 74), intArrayOf(76, 79, 81, 84, 88)), // Am11
                // Section C (Heroic Discovery)
                ChordSpec(50, intArrayOf(62, 65, 69, 72), intArrayOf(76, 77, 81, 84, 86)), // Dm7
                ChordSpec(55, intArrayOf(65, 67, 71, 74), intArrayOf(79, 81, 83, 86, 88)), // G7
                ChordSpec(48, intArrayOf(64, 67, 72, 76), intArrayOf(79, 83, 84, 86, 88)), // Cmaj7
                ChordSpec(53, intArrayOf(65, 69, 72, 76), intArrayOf(79, 81, 84, 86, 89)), // Fmaj7
                // Section D (Summit Fanfare Resolve)
                ChordSpec(50, intArrayOf(62, 65, 69, 74), intArrayOf(76, 79, 81, 84, 86)), // Dm9
                ChordSpec(52, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 83, 86, 88)), // Em7
                ChordSpec(53, intArrayOf(65, 69, 72, 74), intArrayOf(77, 79, 81, 84, 88)), // Fadd9
                ChordSpec(55, intArrayOf(62, 67, 72, 74), intArrayOf(76, 79, 83, 86, 88))  // Gsus4
            ),
            hasPercussion = true,
            hasKick = false,
            leadKind = VoiceKind.PLUCK,
            chordKind = VoiceKind.RHODES,
            melodyDensity = 0.68f,
            sceneGain = 0.88f
        ),

        // 3. SPEED SPRINT — Crisp Driving Rhythmic Focus Flow (D Minor / F Major, 122 BPM)
        MusicScene.SPEED_SPRINT to SceneArrangement(
            bpm = 122f,
            bars = listOf(
                // Section A (Focused Ignition)
                ChordSpec(50, intArrayOf(62, 65, 69, 76), intArrayOf(74, 77, 81, 84, 86)), // Dm9
                ChordSpec(46, intArrayOf(62, 65, 69, 70), intArrayOf(74, 77, 81, 84, 86)), // Bbmaj7
                ChordSpec(53, intArrayOf(65, 69, 72, 74), intArrayOf(77, 79, 81, 84, 86)), // Fadd9
                ChordSpec(48, intArrayOf(64, 67, 72, 74), intArrayOf(76, 79, 81, 84, 88)), // Cadd9
                // Section B (Momentum Lock)
                ChordSpec(55, intArrayOf(62, 65, 70, 74), intArrayOf(77, 79, 82, 84, 86)), // Gm9
                ChordSpec(50, intArrayOf(62, 65, 69, 72), intArrayOf(76, 77, 81, 84, 86)), // Dm7
                ChordSpec(46, intArrayOf(62, 65, 69, 74), intArrayOf(77, 81, 84, 86, 89)), // Bbmaj9
                ChordSpec(45, intArrayOf(62, 67, 69, 72), intArrayOf(76, 79, 81, 84, 86)), // A7sus4
                // Section C (Flow-State Lift)
                ChordSpec(53, intArrayOf(65, 69, 72, 76), intArrayOf(79, 81, 84, 86, 89)), // Fmaj7
                ChordSpec(52, intArrayOf(64, 67, 72, 76), intArrayOf(79, 81, 84, 86, 88)), // C/E
                ChordSpec(50, intArrayOf(62, 65, 69, 76), intArrayOf(77, 81, 84, 86, 88)), // Dm9
                ChordSpec(48, intArrayOf(64, 67, 72, 74), intArrayOf(79, 81, 84, 86, 88)), // Cadd9
                // Section D (Overdrive Push)
                ChordSpec(46, intArrayOf(62, 65, 69, 70), intArrayOf(74, 77, 81, 84, 86)), // Bbmaj7
                ChordSpec(48, intArrayOf(64, 67, 70, 74), intArrayOf(76, 79, 81, 84, 88)), // C9
                ChordSpec(50, intArrayOf(62, 65, 69, 72), intArrayOf(77, 81, 84, 86, 88)), // Dm7
                ChordSpec(45, intArrayOf(64, 67, 69, 73), intArrayOf(76, 79, 81, 85, 88))  // A7
            ),
            hasPercussion = true,
            hasKick = true,
            leadKind = VoiceKind.PLUCK,
            chordKind = VoiceKind.RHODES,
            melodyDensity = 0.78f,
            sceneGain = 0.90f
        ),

        // 4. ARCADE PLAY — Playful Modern Indie-Arcade Groove (G Major, 118 BPM)
        MusicScene.ARCADE_PLAY to SceneArrangement(
            bpm = 118f,
            bars = listOf(
                // Section A (Bouncy Arcade Bounce)
                ChordSpec(55, intArrayOf(67, 71, 74, 78), intArrayOf(79, 83, 86, 88, 91)), // Gmaj7
                ChordSpec(54, intArrayOf(66, 69, 74, 76), intArrayOf(78, 81, 86, 88, 90)), // D/F#
                ChordSpec(52, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 83, 86, 88)), // Em7
                ChordSpec(48, intArrayOf(64, 67, 72, 74), intArrayOf(76, 79, 81, 86, 88)), // Cadd9
                // Section B (Pixel Spark)
                ChordSpec(48, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 83, 86, 88)), // Cmaj9
                ChordSpec(50, intArrayOf(66, 69, 74, 76), intArrayOf(78, 81, 83, 86, 90)), // Dadd9
                ChordSpec(47, intArrayOf(66, 71, 74, 76), intArrayOf(78, 81, 83, 86, 90)), // Bm11
                ChordSpec(52, intArrayOf(64, 67, 71, 78), intArrayOf(79, 83, 86, 88, 91)), // Em9
                // Section C (Combo Playground)
                ChordSpec(45, intArrayOf(64, 67, 72, 76), intArrayOf(79, 81, 84, 86, 88)), // Am9
                ChordSpec(50, intArrayOf(66, 69, 72, 76), intArrayOf(78, 81, 84, 86, 90)), // D9
                ChordSpec(55, intArrayOf(67, 71, 74, 76), intArrayOf(79, 83, 86, 88, 91)), // G6
                ChordSpec(52, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 83, 86, 88)), // Em7
                // Section D (Arcade Turnaround)
                ChordSpec(48, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 83, 86, 91)), // Cmaj9
                ChordSpec(45, intArrayOf(64, 67, 72, 74), intArrayOf(76, 79, 81, 84, 88)), // Am11
                ChordSpec(50, intArrayOf(66, 69, 74, 76), intArrayOf(78, 81, 86, 88, 90)), // Dadd9
                ChordSpec(50, intArrayOf(67, 69, 72, 76), intArrayOf(79, 81, 84, 86, 90))  // D11
            ),
            hasPercussion = true,
            hasKick = true,
            leadKind = VoiceKind.CHIP_SOFT,
            chordKind = VoiceKind.PLUCK,
            melodyDensity = 0.80f,
            sceneGain = 0.86f
        ),

        // 5. BOSS DUEL — High-Stakes Energetic Pulse (E Minor, 128 BPM)
        MusicScene.BOSS_DUEL to SceneArrangement(
            bpm = 128f,
            bars = listOf(
                // Section A (Arena Showdown)
                ChordSpec(52, intArrayOf(64, 67, 71, 78), intArrayOf(76, 79, 83, 86, 88)), // Em9
                ChordSpec(48, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 83, 86, 88)), // Cmaj9
                ChordSpec(55, intArrayOf(67, 71, 74, 78), intArrayOf(79, 83, 86, 88, 91)), // Gmaj7
                ChordSpec(54, intArrayOf(66, 69, 74, 76), intArrayOf(78, 81, 86, 88, 90)), // D/F#
                // Section B (Rival Surge)
                ChordSpec(45, intArrayOf(64, 67, 72, 76), intArrayOf(79, 81, 84, 88, 91)), // Am9
                ChordSpec(52, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 83, 86, 88)), // Em7
                ChordSpec(48, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 83, 86, 91)), // Cmaj9
                ChordSpec(47, intArrayOf(64, 66, 69, 71), intArrayOf(76, 78, 81, 83, 87)), // B7sus4
                // Section C (Clutch Counterattack)
                ChordSpec(48, intArrayOf(64, 67, 72, 74), intArrayOf(76, 79, 84, 86, 88)), // Cadd9
                ChordSpec(50, intArrayOf(66, 69, 74, 76), intArrayOf(78, 81, 86, 88, 90)), // Dadd9
                ChordSpec(52, intArrayOf(64, 67, 71, 78), intArrayOf(79, 83, 86, 88, 91)), // Em9
                ChordSpec(47, intArrayOf(62, 67, 71, 74), intArrayOf(76, 79, 83, 86, 88)), // G/B
                // Section D (Final Sprint Resolution)
                ChordSpec(45, intArrayOf(64, 67, 72, 74), intArrayOf(76, 79, 81, 84, 88)), // Am11
                ChordSpec(48, intArrayOf(64, 67, 71, 76), intArrayOf(79, 83, 86, 88, 91)), // Cmaj7
                ChordSpec(50, intArrayOf(66, 69, 74, 76), intArrayOf(78, 81, 86, 88, 90)), // D6/9
                ChordSpec(47, intArrayOf(63, 66, 69, 71), intArrayOf(75, 78, 81, 83, 87))  // B7
            ),
            hasPercussion = true,
            hasKick = true,
            leadKind = VoiceKind.PLUCK,
            chordKind = VoiceKind.RHODES,
            melodyDensity = 0.85f,
            sceneGain = 0.90f
        ),

        // 6. DOJO FOCUS — Serene Zen Pentatonic Chimes & Airy Pad (76 BPM)
        MusicScene.DOJO_FOCUS to SceneArrangement(
            bpm = 76f,
            bars = listOf(
                // Section A (Calm Breath)
                ChordSpec(52, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 81, 83, 86)), // Em7
                ChordSpec(48, intArrayOf(64, 67, 72, 74), intArrayOf(76, 79, 81, 86, 88)), // Cadd9
                ChordSpec(55, intArrayOf(67, 71, 74, 76), intArrayOf(79, 81, 83, 86, 91)), // G6
                ChordSpec(50, intArrayOf(62, 67, 69, 74), intArrayOf(76, 79, 81, 86, 88)), // Dsus4
                // Section B (Clarity)
                ChordSpec(45, intArrayOf(64, 67, 72, 76), intArrayOf(79, 81, 83, 86, 88)), // Am9
                ChordSpec(52, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 81, 83, 86)), // Em7
                ChordSpec(48, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 83, 86, 88)), // Cmaj9
                ChordSpec(55, intArrayOf(67, 71, 74, 76), intArrayOf(79, 81, 83, 86, 88)), // G6
                // Section C (Still Water)
                ChordSpec(48, intArrayOf(64, 67, 72, 74), intArrayOf(76, 79, 83, 86, 91)), // Cadd9
                ChordSpec(50, intArrayOf(62, 69, 74, 76), intArrayOf(79, 81, 83, 86, 88)), // Dsus2
                ChordSpec(52, intArrayOf(64, 67, 71, 78), intArrayOf(79, 81, 83, 86, 91)), // Em9
                ChordSpec(55, intArrayOf(67, 71, 74, 76), intArrayOf(79, 81, 83, 86, 88)), // G6
                // Section D (Return)
                ChordSpec(45, intArrayOf(64, 67, 72, 74), intArrayOf(76, 79, 81, 86, 88)), // Am11
                ChordSpec(48, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 83, 86, 88)), // Cmaj9
                ChordSpec(50, intArrayOf(62, 67, 69, 74), intArrayOf(76, 79, 81, 83, 86)), // Dsus4
                ChordSpec(52, intArrayOf(64, 67, 71, 74), intArrayOf(76, 79, 81, 83, 86))  // Em7
            ),
            hasPercussion = false,
            hasKick = false,
            leadKind = VoiceKind.PLUCK,
            chordKind = VoiceKind.PAD,
            melodyDensity = 0.38f,
            sceneGain = 0.80f
        )
    )

    // Melodic motif patterns (indices into melodyPool, -1 = rest) for evolving 16-step bars
    private val motifPatterns = arrayOf(
        intArrayOf(0, -1, 2, -1, 3, -1, 1, 2, 4, -1, 2, -1, 1, -1, 0, -1),
        intArrayOf(-1, 1, 2, -1, 4, -1, 3, -1, 2, 1, 0, -1, 2, -1, 3, -1),
        intArrayOf(2, -1, 3, 4, -1, 2, -1, 1, 0, -1, 1, 2, -1, 3, 2, -1),
        intArrayOf(4, -1, 2, -1, 3, 1, -1, 2, -1, 0, 2, -1, 3, -1, 4, -1)
    )

    private fun runAudioLoop() {
        val pcmBuffer = ShortArray(CHUNK_FRAMES * 2) // Interleaved Stereo L/R
        var track: AudioTrack? = null

        var activeScene = resolveEffectiveScene()
        var stepIndex = 0 // 16th-note step counter
        var passCounter = 0 // Increments every 16 bars so phrasing evolves continuously
        var samplesUntilNextStep = 0.0

        var masterGain = 0f
        var sceneGainEnv = 1f
        var duckGainEnv = 1f
        var switchingToScene: MusicScene? = null

        try {
            while (true) {
                val shouldRun = enabled && appForeground && resolveEffectiveScene() != MusicScene.NONE && userVolume > 0.005f

                if (!shouldRun && masterGain < 0.002f) {
                    // Cleanly pause AudioTrack and sleep with 0% CPU until resumed
                    track?.let { t ->
                        try {
                            if (t.playState == AudioTrack.PLAYSTATE_PLAYING) {
                                t.pause()
                                t.flush()
                            }
                        } catch (_: Throwable) {
                        }
                    }
                    clearAllVoices()
                    synchronized(wakeLock) {
                        while (!(enabled && appForeground && resolveEffectiveScene() != MusicScene.NONE && userVolume > 0.005f)) {
                            try {
                                wakeLock.wait(2000L)
                            } catch (_: InterruptedException) {
                                return
                            }
                        }
                    }
                    activeScene = resolveEffectiveScene()
                    switchingToScene = null
                    sceneGainEnv = 1f
                    samplesUntilNextStep = 0.0
                    continue
                }

                // Lazily initialize AudioTrack on first real playback
                if (track == null) {
                    track = createMusicTrack()
                    if (track == null) {
                        Thread.sleep(500L)
                        continue
                    }
                }
                if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
                    try {
                        track.play()
                    } catch (_: Throwable) {
                        Thread.sleep(200L)
                        continue
                    }
                }

                // Detect scene changes for silky crossfade
                val desiredScene = resolveEffectiveScene()
                if (desiredScene != activeScene && desiredScene != MusicScene.NONE && switchingToScene != desiredScene) {
                    switchingToScene = desiredScene
                }

                val arrangement = arrangements[activeScene] ?: arrangements[MusicScene.AMBIENT_LOBBY]!!
                val intensity = dynamicIntensity
                // Subtle BPM lift only at peak intensity (never jarring)
                val effectiveBpm = arrangement.bpm + if (arrangement.hasKick) intensity * 4f else 0f
                val samplesPer16th = (SAMPLE_RATE * 60.0) / (effectiveBpm * 4.0)

                val targetMaster = if (shouldRun) userVolume * arrangement.sceneGain else 0f
                val isDucked = System.currentTimeMillis() < duckUntilMs
                val targetDuck = if (isDucked) 0.24f else 1.0f

                for (frame in 0 until CHUNK_FRAMES) {
                    // Step sequencer tick
                    if (samplesUntilNextStep <= 0.0) {
                        scheduleStep(arrangement, stepIndex, passCounter, intensity)
                        stepIndex++
                        if (stepIndex >= arrangement.bars.size * 16) {
                            stepIndex = 0
                            passCounter++
                        }
                        samplesUntilNextStep += samplesPer16th
                    }
                    samplesUntilNextStep -= 1.0

                    // Smooth gain ramps (zero zipper noise / zero clicks)
                    masterGain += (targetMaster - masterGain) * 0.00028f
                    duckGainEnv += (targetDuck - duckGainEnv) * if (isDucked) 0.0018f else 0.00018f

                    if (switchingToScene != null) {
                        sceneGainEnv -= 0.00014f // ~160ms fade-out
                        if (sceneGainEnv <= 0.001f) {
                            activeScene = switchingToScene!!
                            switchingToScene = null
                            clearAllVoices()
                            stepIndex = 0
                            samplesUntilNextStep = 0.0
                            sceneGainEnv = 0.001f
                        }
                    } else if (sceneGainEnv < 1f) {
                        sceneGainEnv = (sceneGainEnv + 0.00010f).coerceAtMost(1f) // ~220ms fade-in
                    }

                    // Mix all active voices
                    var sumL = 0f
                    var sumR = 0f
                    for (i in 0 until MAX_VOICES) {
                        val v = voices[i]
                        if (!v.active) continue
                        val sample = renderVoiceSample(v)
                        sumL += sample * v.panL
                        sumR += sample * v.panR
                    }

                    val totalGain = masterGain * sceneGainEnv * duckGainEnv * 0.42f
                    val outL = tanh((sumL * totalGain).toDouble()).toFloat()
                    val outR = tanh((sumR * totalGain).toDouble()).toFloat()

                    val sL = (outL * 32000f).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    val sR = (outR * 32000f).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    val idx = frame * 2
                    pcmBuffer[idx] = sL
                    pcmBuffer[idx + 1] = sR
                }

                val written = track.write(pcmBuffer, 0, pcmBuffer.size, AudioTrack.WRITE_BLOCKING)
                if (written < 0) {
                    try {
                        track.release()
                    } catch (_: Throwable) {
                    }
                    track = null
                    Thread.sleep(150L)
                }
            }
        } catch (_: Throwable) {
            // Gracefully stop if audio subsystem is unavailable
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun scheduleStep(
        arr: SceneArrangement,
        globalStep: Int,
        pass: Int,
        intensity: Float
    ) {
        val barIdx = (globalStep / 16) % arr.bars.size
        val stepInBar = globalStep % 16
        val sectionIdx = barIdx / 4 // 0=A, 1=B, 2=C, 3=D
        val chord = arr.bars[barIdx]
        val beatSec = 60f / arr.bpm

        // 1. Chord Pad / Rhodes voicing on bar downbeat (plus gentle syncopated re-voicing on beat 3.5 for lively modes)
        if (stepInBar == 0) {
            val chordDur = if (arr.chordKind == VoiceKind.PAD) beatSec * 4.4f else beatSec * 3.6f
            val baseGain = if (arr.chordKind == VoiceKind.PAD) 0.14f else 0.16f
            chord.chordMidi.forEachIndexed { idx, midi ->
                val pan = -0.38f + (idx.toFloat() / (chord.chordMidi.size - 1).coerceAtLeast(1)) * 0.76f
                triggerVoice(
                    kind = arr.chordKind,
                    midiNote = midi,
                    durationSec = chordDur,
                    gain = baseGain,
                    pan = pan
                )
            }
        } else if (stepInBar == 10 && arr.hasKick && (barIdx % 2 == 1)) {
            // Subtle rhythmic chord stab in Sprint/Arcade/Boss
            for (idx in 0 until minOf(3, chord.chordMidi.size)) {
                triggerVoice(
                    kind = VoiceKind.RHODES,
                    midiNote = chord.chordMidi[idx],
                    durationSec = beatSec * 0.9f,
                    gain = 0.09f,
                    pan = if (idx % 2 == 0) -0.25f else 0.25f
                )
            }
        }

        // 2. Warm Sub-Bass foundation (syncopates gently in energetic modes)
        val playBass = when {
            stepInBar == 0 -> true
            arr.hasKick && (stepInBar == 6 || stepInBar == 10 || (stepInBar == 14 && intensity > 0.35f)) -> true
            !arr.hasKick && stepInBar == 8 && (barIdx % 2 == 1) -> true
            else -> false
        }
        if (playBass) {
            val bassNote = if (stepInBar == 14) chord.bassMidi + 7 else chord.bassMidi
            val bassDur = if (arr.hasKick) beatSec * 0.85f else beatSec * 2.2f
            triggerVoice(
                kind = VoiceKind.BASS,
                midiNote = bassNote,
                durationSec = bassDur,
                gain = if (stepInBar == 0) 0.30f else 0.21f,
                pan = 0f
            )
        }

        // 3. Evolving Melodic Arpeggio / Motif (rotates pattern by section & pass so it never repeats!)
        val pattern = motifPatterns[(sectionIdx + pass) % motifPatterns.size]
        val noteSlot = pattern[stepInBar]
        if (noteSlot >= 0) {
            val hash = ((barIdx * 17 + stepInBar * 31 + pass * 13) and 0xFF) / 255f
            val densityBoost = arr.melodyDensity + intensity * 0.18f
            if (hash < densityBoost) {
                val baseMidi = chord.melodyPool[noteSlot % chord.melodyPool.size]
                // Gentle octave lift on Section C or pass 2+ for freshness
                val octaveShift = if ((sectionIdx == 2 && stepInBar == 8) || (pass % 2 == 1 && stepInBar == 0 && sectionIdx >= 2)) 12 else 0
                val pan = if (stepInBar % 4 < 2) -0.28f else 0.28f
                val leadDur = if (arr.leadKind == VoiceKind.CHIP_SOFT) beatSec * 0.52f else beatSec * 0.92f
                triggerVoice(
                    kind = arr.leadKind,
                    midiNote = baseMidi + octaveShift,
                    durationSec = leadDur,
                    gain = if (arr.leadKind == VoiceKind.CHIP_SOFT) 0.14f else 0.19f,
                    pan = pan
                )
            }
        }

        // Extra high sparkle counter-arp when player is in Fever Mode / high intensity
        if (intensity > 0.45f && (stepInBar == 3 || stepInBar == 7 || stepInBar == 11 || stepInBar == 15)) {
            val sparkleMidi = chord.melodyPool[(stepInBar / 4 + pass) % chord.melodyPool.size] + 12
            triggerVoice(
                kind = VoiceKind.PLUCK,
                midiNote = sparkleMidi,
                durationSec = beatSec * 0.36f,
                gain = 0.08f * intensity,
                pan = if (stepInBar % 8 == 3) -0.45f else 0.45f
            )
        }

        // 4. Clean, warm percussion (only on driving scenes)
        if (arr.hasKick && (stepInBar == 0 || stepInBar == 8 || (stepInBar == 12 && intensity > 0.5f))) {
            triggerVoiceFreq(
                kind = VoiceKind.KICK,
                startHz = 114f,
                endHz = 44f,
                durationSec = 0.11f,
                gain = if (stepInBar == 0) 0.34f else 0.26f,
                pan = 0f
            )
        }
        if (arr.hasPercussion && (stepInBar % 2 == 0 || (intensity > 0.4f && stepInBar % 2 == 1))) {
            val accent = stepInBar == 4 || stepInBar == 12
            triggerVoiceFreq(
                kind = VoiceKind.SHAKER,
                startHz = if (accent) 4200f else 5600f,
                endHz = 3600f,
                durationSec = if (accent) 0.042f else 0.024f,
                gain = if (accent) 0.085f else 0.038f,
                pan = if (stepInBar % 4 == 0) -0.18f else 0.18f
            )
        }
    }

    private fun renderVoiceSample(v: SynthVoice): Float {
        val age = v.ageSamples
        if (age >= v.totalSamples) {
            v.active = false
            return 0f
        }
        v.ageSamples = age + 1

        val progress = age.toFloat() / v.totalSamples.toFloat()
        val attack = if (age < v.attackSamples) {
            age.toFloat() / v.attackSamples.coerceAtLeast(1).toFloat()
        } else 1f
        val releaseFade = if (progress > 0.85f) ((1f - progress) / 0.15f).coerceIn(0f, 1f) else 1f
        val decay = exp((-v.decayRate * progress).toDouble()).toFloat()
        val env = attack * decay * releaseFade

        val sample = when (v.kind) {
            VoiceKind.RHODES -> {
                v.phase = (v.phase + v.freq / SAMPLE_RATE) % 1f
                val tineEnv = exp((-18.0 * progress)).toFloat()
                0.76f * fastSin(v.phase) +
                    0.18f * fastSin((v.phase * 2f) % 1f) +
                    0.12f * tineEnv * fastSin((v.phase * 3f) % 1f)
            }
            VoiceKind.PLUCK -> {
                v.phase = (v.phase + v.freq / SAMPLE_RATE) % 1f
                val bright = exp((-12.0 * progress)).toFloat()
                0.72f * fastSin(v.phase) +
                    0.22f * bright * fastSin((v.phase * 2f) % 1f) +
                    0.08f * bright * fastSin((v.phase * 4f) % 1f)
            }
            VoiceKind.PAD -> {
                v.phase = (v.phase + v.freq / SAMPLE_RATE) % 1f
                v.phase2 = (v.phase2 + (v.freq * 1.0035f) / SAMPLE_RATE) % 1f
                0.55f * fastSin(v.phase) +
                    0.35f * fastSin(v.phase2) +
                    0.10f * fastSin((v.phase * 2f) % 1f)
            }
            VoiceKind.BASS -> {
                v.phase = (v.phase + v.freq / SAMPLE_RATE) % 1f
                0.86f * fastSin(v.phase) + 0.14f * fastSin((v.phase * 2f) % 1f)
            }
            VoiceKind.CHIP_SOFT -> {
                // Band-limited warm retro pulse (fundamental + soft odd harmonics — zero harsh aliasing)
                v.phase = (v.phase + v.freq / SAMPLE_RATE) % 1f
                0.72f * fastSin(v.phase) +
                    0.22f * fastSin((v.phase * 3f) % 1f) +
                    0.08f * fastSin((v.phase * 5f) % 1f)
            }
            VoiceKind.KICK -> {
                val currHz = v.endFreq + (v.freq - v.endFreq) * exp((-14.0 * progress)).toFloat()
                v.phase = (v.phase + currHz / SAMPLE_RATE) % 1f
                fastSin(v.phase)
            }
            VoiceKind.SHAKER -> {
                // Soft, warm high-passed metallic tick
                v.noiseSeed = v.noiseSeed * 1664525 + 1013904223
                val raw = ((v.noiseSeed ushr 16) and 0xFFFF) / 32768f - 1f
                v.phase = (v.phase + v.freq / SAMPLE_RATE) % 1f
                raw * 0.55f * fastSin(v.phase)
            }
        }

        return sample * env * v.gain
    }

    private fun createMusicTrack(): AudioTrack? {
        return try {
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuf <= 0) return null
            val bufSize = maxOf(minBuf * 2, CHUNK_FRAMES * 8)
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(bufSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
            if (track.state == AudioTrack.STATE_INITIALIZED) track else {
                track.release()
                null
            }
        } catch (_: Throwable) {
            null
        }
    }
}
