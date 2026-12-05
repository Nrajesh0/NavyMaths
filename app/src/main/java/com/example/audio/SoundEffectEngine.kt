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
 * 100% Offline studio-grade procedural sound engine for NavyMaths.
 * - Uses Android's low-latency [SoundPool] backed by procedurally generated 44.1 kHz WAV clips
 *   cached in app cacheDir for instant, polyphonic, zero-cutoff playback across all devices
 *   (including Xiaomi/Poco HyperOS/MIUI, Samsung, Pixel, and emulators).
 * - Automatically falls back to properly drained [AudioTrack.MODE_STREAM] playback while
 *   SoundPool is warming up or when context is unbound.
 * - Uses [AudioAttributes.USAGE_GAME] (Media stream) so SFX work reliably even when the phone's
 *   ringer switch is set to Vibrate/Silent, while respecting the in-app sound toggle & media volume.
 */
object SoundEffectEngine {
    private const val SAMPLE_RATE = 44100
    private const val CACHE_DIR_NAME = "numspark_sfx_v2"
    private const val MAX_FALLBACK_VOICES = 4

    private val initExecutor = Executors.newSingleThreadExecutor()
    private val fallbackExecutor = Executors.newFixedThreadPool(MAX_FALLBACK_VOICES)
    private val activeFallbackVoices = AtomicInteger(0)
    private val lastTapAtMs = AtomicLong(0L)
    private val initialized = AtomicBoolean(false)

    @Volatile
    var enabled: Boolean = true

    @Volatile
    private var soundPool: SoundPool? = null

    private val clipIds = ConcurrentHashMap<String, Int>()
    private val loadedSampleIds = ConcurrentHashMap.newKeySet<Int>()

    private val comboScale = doubleArrayOf(
        523.25, 587.33, 659.25, 783.99, 880.0, 1046.5, 1174.66, 1318.5
    )

    private val mascotMelodies = listOf(
        listOf(660.0 to 56, 880.0 to 92),
        listOf(587.33 to 48, 783.99 to 48, 1046.5 to 96),
        listOf(740.0 to 52, 987.77 to 86),
        listOf(523.25 to 48, 659.25 to 48, 783.99 to 90)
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
                    .setMaxStreams(8)
                    .setAudioAttributes(attrs)
                    .build()

                pool.setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) {
                        loadedSampleIds.add(sampleId)
                    }
                }
                soundPool = pool

                val dir = File(appContext.cacheDir, CACHE_DIR_NAME).apply { mkdirs() }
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
                preloadClip(pool, dir, "wrong") { synthWrong() }
                preloadClip(pool, dir, "pause") { synthPause() }
                preloadClip(pool, dir, "resume") { synthResume() }
                mascotMelodies.indices.forEach { idx ->
                    preloadClip(pool, dir, "mascot_$idx") { synthMascotJoy(idx) }
                }
                preloadClip(pool, dir, "chest_open") { synthChestOpen() }
                preloadClip(pool, dir, "streak_milestone") { synthStreakMilestone() }
                preloadClip(pool, dir, "victory") { synthVictory() }
                preloadClip(pool, dir, "unlock_fanfare") { synthUnlockFanfare() }
            } catch (_: Throwable) {
                // Keep AudioTrack MODE_STREAM fallback active if SoundPool fails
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
            // Skip individual clip failure; fallback handles it
        }
    }

    fun playTap() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        val prev = lastTapAtMs.get()
        if (now - prev < 24L || !lastTapAtMs.compareAndSet(prev, now)) return
        playClip(key = "tap", priority = 1, droppable = true) { synthTap() }
    }

    fun playLessonStep() {
        if (!enabled) return
        playClip(key = "lesson_step", priority = 2, droppable = true) { synthLessonStep() }
    }

    fun playCorrect(combo: Int = 1) {
        if (!enabled) return
        val idx = (combo - 1).coerceIn(0, comboScale.lastIndex)
        playClip(key = "correct_$idx", priority = 3) { synthCorrect(idx) }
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

    fun playWrong() {
        if (!enabled) return
        playClip(key = "wrong", priority = 3) { synthWrong() }
    }

    fun playPause() {
        if (!enabled) return
        playClip(key = "pause", priority = 2) { synthPause() }
    }

    fun playResume() {
        if (!enabled) return
        playClip(key = "resume", priority = 2) { synthResume() }
    }

    fun playMascotJoy(variant: Int = 0) {
        if (!enabled) return
        val idx = Math.floorMod(variant, mascotMelodies.size)
        playClip(key = "mascot_$idx", priority = 3) { synthMascotJoy(idx) }
    }

    fun playChestOpen() {
        if (!enabled) return
        playClip(key = "chest_open", priority = 5) { synthChestOpen() }
    }

    fun playStreakMilestone() {
        if (!enabled) return
        playClip(key = "streak_milestone", priority = 5) { synthStreakMilestone() }
    }

    fun playVictory() {
        if (!enabled) return
        playClip(key = "victory", priority = 5) { synthVictory() }
    }

    fun playUnlockFanfare() {
        if (!enabled) return
        playClip(key = "unlock_fanfare", priority = 6) { synthUnlockFanfare() }
    }

    private fun playClip(
        key: String,
        priority: Int,
        droppable: Boolean = false,
        fallbackSynth: () -> ShortArray
    ) {
        if (!enabled) return
        val pool = soundPool
        val sampleId = clipIds[key]
        if (pool != null && sampleId != null && loadedSampleIds.contains(sampleId)) {
            try {
                val streamId = pool.play(sampleId, 1.0f, 1.0f, priority, 0, 1.0f)
                if (streamId != 0) return
            } catch (_: Throwable) {
                // Fall through to AudioTrack stream fallback
            }
        }
        playViaStreamFallback(droppable = droppable, synth = fallbackSynth)
    }

    private fun playViaStreamFallback(droppable: Boolean, synth: () -> ShortArray) {
        if (droppable && activeFallbackVoices.get() >= MAX_FALLBACK_VOICES - 1) return
        if (activeFallbackVoices.get() >= MAX_FALLBACK_VOICES) return
        try {
            activeFallbackVoices.incrementAndGet()
            fallbackExecutor.execute {
                try {
                    if (!enabled) return@execute
                    val pcm = synth()
                    writePcmStreaming(pcm)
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

    // ---- Studio Procedural Waveform Presets (44.1 kHz, clean punchy headroom) ----

    private fun synthTap(): ShortArray =
        synthesizeSweep(startHz = 880.0, endHz = 520.0, durationMs = 36, gain = 0.50)

    private fun synthLessonStep(): ShortArray =
        synthesizeNotes(notes = listOf(659.25 to 46, 880.0 to 68), gain = 0.54)

    private fun synthCorrect(idx: Int): ShortArray {
        val note = comboScale[idx.coerceIn(0, comboScale.lastIndex)]
        return synthesizeNotes(notes = listOf(note to 68, (note * 1.25) to 108), gain = 0.64)
    }

    private fun synthDuelPoint(playerOne: Boolean): ShortArray {
        val notes = if (playerOne) {
            listOf(587.33 to 60, 880.0 to 96)
        } else {
            listOf(523.25 to 60, 783.99 to 96)
        }
        return synthesizeNotes(notes = notes, gain = 0.64)
    }

    private fun synthCountdownTick(urgent: Boolean): ShortArray = if (urgent) {
        synthesizeSweep(startHz = 1046.5, endHz = 784.0, durationMs = 54, gain = 0.58)
    } else {
        synthesizeSweep(startHz = 700.0, endHz = 520.0, durationMs = 42, gain = 0.48)
    }

    private fun synthFever(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(659.25, 783.99, 1046.5, 1318.5),
            stepMs = 48,
            tailMs = 170,
            gain = 0.72
        )

    private fun synthWrong(): ShortArray =
        synthesizeSweep(startHz = 260.0, endHz = 136.0, durationMs = 148, gain = 0.60)

    private fun synthPause(): ShortArray =
        synthesizeNotes(listOf(520.0 to 50, 390.0 to 72), gain = 0.52)

    private fun synthResume(): ShortArray =
        synthesizeNotes(listOf(390.0 to 50, 587.33 to 78), gain = 0.54)

    private fun synthMascotJoy(idx: Int): ShortArray =
        synthesizeNotes(mascotMelodies[idx.coerceIn(0, mascotMelodies.lastIndex)], gain = 0.60)

    private fun synthChestOpen(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(523.25, 659.25, 783.99, 1046.5, 1318.5, 1567.98),
            stepMs = 52,
            tailMs = 230,
            gain = 0.74
        )

    private fun synthStreakMilestone(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(587.33, 739.99, 880.0, 1174.66, 1479.98),
            stepMs = 55,
            tailMs = 220,
            gain = 0.72
        )

    private fun synthVictory(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(523.25, 659.25, 783.99, 1046.5),
            stepMs = 68,
            tailMs = 230,
            gain = 0.74
        )

    private fun synthUnlockFanfare(): ShortArray =
        synthesizeChordArpeggio(
            freqs = listOf(523.25, 659.25, 783.99, 987.77, 1046.5, 1318.51),
            stepMs = 58,
            tailMs = 280,
            gain = 0.76
        )

    // ---- DSP Synthesizers (44.1 kHz, click-free attack/release) ----

    private fun synthesizeSweep(startHz: Double, endHz: Double, durationMs: Int, gain: Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count.coerceAtLeast(1)
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-4.5 * t) * (1.0 - exp(-50.0 * t)) * (1.0 - t * t * 0.15)
            val wave = 0.82 * sin(phase) + 0.18 * sin(phase * 2.0)
            val sample = (tanh(wave * env * gain * 1.15) * Short.MAX_VALUE * 0.94).toInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthesizeNotes(notes: List<Pair<Double, Int>>, gain: Double): ShortArray {
        val totalSamples = notes.sumOf { (SAMPLE_RATE * it.second) / 1000 }
        val out = ShortArray(totalSamples)
        var cursor = 0
        for ((freq, durMs) in notes) {
            val count = (SAMPLE_RATE * durMs) / 1000
            val attackSamples = (SAMPLE_RATE * 0.004).coerceAtLeast(1.0) // 4ms smooth attack
            for (i in 0 until count) {
                val t = i.toDouble() / count.coerceAtLeast(1)
                val attack = (i.toDouble() / attackSamples).coerceAtMost(1.0)
                val decay = exp(-3.8 * t)
                val baseAngle = 2.0 * PI * freq * i / SAMPLE_RATE
                val wave = 0.72 * sin(baseAngle) +
                    0.21 * sin(baseAngle * 2.0) +
                    0.07 * sin(baseAngle * 3.0)
                val sample = (tanh(wave * attack * decay * gain * 1.15) * Short.MAX_VALUE * 0.94).toInt()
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
        gain: Double
    ): ShortArray {
        if (freqs.isEmpty()) return ShortArray(0)
        val totalMs = stepMs * (freqs.size - 1) + tailMs
        val totalSamples = (SAMPLE_RATE * totalMs) / 1000
        val mix = DoubleArray(totalSamples)
        val stepSamples = (SAMPLE_RATE * stepMs) / 1000
        val noteLenSamples = (SAMPLE_RATE * tailMs) / 1000
        val attackSamples = (SAMPLE_RATE * 0.004).coerceAtLeast(1.0)
        val perVoiceGain = gain / 1.55

        freqs.forEachIndexed { idx, freq ->
            val start = idx * stepSamples
            val len = noteLenSamples.coerceAtMost(totalSamples - start)
            for (i in 0 until len) {
                val t = i.toDouble() / len.coerceAtLeast(1)
                val attack = (i.toDouble() / attackSamples).coerceAtMost(1.0)
                val decay = exp(-3.2 * t)
                val baseAngle = 2.0 * PI * freq * i / SAMPLE_RATE
                val wave = 0.70 * sin(baseAngle) +
                    0.22 * sin(baseAngle * 2.0) +
                    0.08 * sin(baseAngle * 3.0)
                mix[start + i] += wave * attack * decay * perVoiceGain
            }
        }

        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val softLimited = tanh(mix[i] * 1.12) * 0.95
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
        writeIntLE(16)              // PCM fmt chunk size
        writeShortLE(1)             // AudioFormat = 1 (PCM)
        writeShortLE(1)             // NumChannels = 1 (Mono)
        writeIntLE(SAMPLE_RATE)     // SampleRate = 44100
        writeIntLE(byteRate)        // ByteRate = SampleRate * Channels * BitsPerSample/8
        writeShortLE(2)             // BlockAlign = Channels * BitsPerSample/8
        writeShortLE(16)            // BitsPerSample = 16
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

        // Append 200ms of trailing silence so AudioFlinger completely drains the real audio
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
