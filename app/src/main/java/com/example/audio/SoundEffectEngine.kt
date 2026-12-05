package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * 100% Offline studio-grade procedural sound synthesizer for NavyMaths.
 * - Warm multi-harmonic marimba/kalimba timbres (zero harsh square-wave buzz).
 * - Respects system silent/vibrate ringer mode when bound to application context.
 * - Includes combo pentatonic climbs, final-5s countdown pulses, treasure chest shimmers,
 *   streak milestone chords, split-duel point chimes, and celebratory fanfares.
 */
object SoundEffectEngine {
    private const val SAMPLE_RATE = 22050
    private const val MAX_ACTIVE_VOICES = 4
    private val executor = Executors.newFixedThreadPool(MAX_ACTIVE_VOICES)
    private val activeVoices = AtomicInteger(0)
    private val lastTapAtMs = AtomicLong(0L)

    @Volatile
    var enabled: Boolean = true

    @Volatile
    private var audioManager: AudioManager? = null

    fun bindContext(context: Context) {
        audioManager = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    private fun canPlayNow(): Boolean {
        if (!enabled) return false
        val am = audioManager ?: return true
        return am.ringerMode == AudioManager.RINGER_MODE_NORMAL
    }

    fun playTap() {
        if (!canPlayNow()) return
        val now = System.currentTimeMillis()
        val prev = lastTapAtMs.get()
        if (now - prev < 20L || !lastTapAtMs.compareAndSet(prev, now)) return
        playAsync(droppable = true) {
            synthesizeSweep(startHz = 860.0, endHz = 540.0, durationMs = 22, gain = 0.15)
        }
    }

    fun playLessonStep() {
        if (!canPlayNow()) return
        playAsync(droppable = true) {
            synthesizeNotes(
                notes = listOf(659.25 to 36, 880.0 to 52),
                gain = 0.18
            )
        }
    }

    fun playCorrect(combo: Int = 1) {
        if (!canPlayNow()) return
        // Pentatonic scale climbing smoothly with combo + crisp upper harmonic sparkle
        val scale = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.5, 1174.66, 1318.5)
        val note = scale[(combo - 1).coerceIn(0, scale.lastIndex)]
        playAsync {
            synthesizeNotes(
                notes = listOf(note to 62, (note * 1.25) to 92),
                gain = 0.24
            )
        }
    }

    fun playDuelPoint(playerOne: Boolean) {
        if (!canPlayNow()) return
        val notes = if (playerOne) {
            listOf(587.33 to 55, 880.0 to 85)
        } else {
            listOf(523.25 to 55, 783.99 to 85)
        }
        playAsync { synthesizeNotes(notes = notes, gain = 0.25) }
    }

    fun playCountdownTick(urgent: Boolean = false) {
        if (!canPlayNow()) return
        playAsync(droppable = true) {
            if (urgent) {
                synthesizeSweep(startHz = 1046.5, endHz = 784.0, durationMs = 46, gain = 0.20)
            } else {
                synthesizeSweep(startHz = 680.0, endHz = 520.0, durationMs = 34, gain = 0.14)
            }
        }
    }

    fun playFever() {
        if (!canPlayNow()) return
        playAsync {
            synthesizeChordArpeggio(
                freqs = listOf(659.25, 783.99, 1046.5, 1318.5),
                stepMs = 48,
                tailMs = 150,
                gain = 0.26
            )
        }
    }

    fun playWrong() {
        if (!canPlayNow()) return
        playAsync {
            synthesizeSweep(startHz = 250.0, endHz = 138.0, durationMs = 128, gain = 0.23)
        }
    }

    fun playPause() {
        if (!canPlayNow()) return
        playAsync {
            synthesizeNotes(listOf(520.0 to 42, 390.0 to 62), gain = 0.17)
        }
    }

    fun playResume() {
        if (!canPlayNow()) return
        playAsync {
            synthesizeNotes(listOf(390.0 to 42, 587.33 to 68), gain = 0.18)
        }
    }

    fun playMascotJoy(variant: Int = 0) {
        if (!canPlayNow()) return
        val melodies = listOf(
            listOf(660.0 to 52, 880.0 to 82),
            listOf(587.33 to 44, 783.99 to 44, 1046.5 to 90),
            listOf(740.0 to 48, 987.77 to 75),
            listOf(523.25 to 44, 659.25 to 44, 783.99 to 80)
        )
        val chosen = melodies[Math.floorMod(variant, melodies.size)]
        playAsync { synthesizeNotes(chosen, gain = 0.22) }
    }

    fun playChestOpen() {
        if (!canPlayNow()) return
        playAsync {
            synthesizeChordArpeggio(
                freqs = listOf(523.25, 659.25, 783.99, 1046.5, 1318.5, 1567.98),
                stepMs = 52,
                tailMs = 210,
                gain = 0.28
            )
        }
    }

    fun playStreakMilestone() {
        if (!canPlayNow()) return
        playAsync {
            synthesizeChordArpeggio(
                freqs = listOf(587.33, 739.99, 880.0, 1174.66, 1479.98),
                stepMs = 55,
                tailMs = 200,
                gain = 0.27
            )
        }
    }

    fun playVictory() {
        if (!canPlayNow()) return
        playAsync {
            synthesizeChordArpeggio(
                freqs = listOf(523.25, 659.25, 783.99, 1046.5),
                stepMs = 68,
                tailMs = 210,
                gain = 0.28
            )
        }
    }

    fun playUnlockFanfare() {
        if (!canPlayNow()) return
        playAsync {
            synthesizeChordArpeggio(
                freqs = listOf(523.25, 659.25, 783.99, 987.77, 1046.5, 1318.51),
                stepMs = 58,
                tailMs = 260,
                gain = 0.30
            )
        }
    }

    private fun playAsync(droppable: Boolean = false, block: () -> ShortArray) {
        if (droppable && activeVoices.get() >= MAX_ACTIVE_VOICES - 1) return
        if (activeVoices.get() >= MAX_ACTIVE_VOICES) return
        try {
            activeVoices.incrementAndGet()
            executor.execute {
                try {
                    if (!canPlayNow()) return@execute
                    val pcm = block()
                    writePcm(pcm)
                } catch (_: Throwable) {
                    // Fail silently on headless/no-audio environments
                } finally {
                    activeVoices.decrementAndGet()
                }
            }
        } catch (_: Throwable) {
            activeVoices.decrementAndGet()
        }
    }

    private fun synthesizeSweep(startHz: Double, endHz: Double, durationMs: Int, gain: Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count.coerceAtLeast(1)
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-4.8 * t) * (1.0 - exp(-45.0 * t))
            val wave = 0.85 * sin(phase) + 0.15 * sin(phase * 2.0)
            val sample = (wave * env * gain * Short.MAX_VALUE).toInt()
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
            for (i in 0 until count) {
                val t = i.toDouble() / count.coerceAtLeast(1)
                val attack = (i.toDouble() / 75.0).coerceAtMost(1.0)
                val decay = exp(-4.0 * t)
                // Warm marimba-bell harmonic blend (1st + 2nd + soft 3rd harmonic)
                val baseAngle = 2.0 * PI * freq * i / SAMPLE_RATE
                val wave = 0.74 * sin(baseAngle) +
                    0.20 * sin(baseAngle * 2.0) +
                    0.06 * sin(baseAngle * 3.0)
                val sample = (wave * attack * decay * gain * Short.MAX_VALUE).toInt()
                if (cursor < out.size) {
                    out[cursor++] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
        }
        return out
    }

    /**
     * Overlapping shimmer arpeggio where earlier notes ring out cleanly underneath later notes!
     */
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
        val perVoiceGain = gain / 1.45

        freqs.forEachIndexed { idx, freq ->
            val start = idx * stepSamples
            val len = noteLenSamples.coerceAtMost(totalSamples - start)
            for (i in 0 until len) {
                val t = i.toDouble() / len.coerceAtLeast(1)
                val attack = (i.toDouble() / 70.0).coerceAtMost(1.0)
                val decay = exp(-3.4 * t)
                val baseAngle = 2.0 * PI * freq * i / SAMPLE_RATE
                val wave = 0.72 * sin(baseAngle) +
                    0.20 * sin(baseAngle * 2.0) +
                    0.08 * sin(baseAngle * 3.0)
                mix[start + i] += wave * attack * decay * perVoiceGain
            }
        }

        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val clamped = mix[i].coerceIn(-0.96, 0.96)
            out[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun writePcm(pcm: ShortArray) {
        if (pcm.isEmpty()) return
        val byteLen = pcm.size * 2
        val minBufRaw = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBufRaw <= 0) return
        val bufSize = minBufRaw.coerceAtLeast(byteLen)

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
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            try {
                track.release()
            } catch (_: Throwable) {
            }
            return
        }

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = ((pcm.size * 1000L) / SAMPLE_RATE) + 20L
            Thread.sleep(sleepMs)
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
