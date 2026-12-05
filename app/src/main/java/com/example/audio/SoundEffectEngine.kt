package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * 100% Offline procedural arcade sound synthesizer for NavyMaths.
 * Generates warm, zero-latency marimba pops, combo chimes, mascot chirps,
 * pause clicks, and victory arpeggios without external audio files.
 */
object SoundEffectEngine {
    private const val SAMPLE_RATE = 22050
    private val executor = Executors.newSingleThreadExecutor()

    @Volatile
    var enabled: Boolean = true

    fun playTap() {
        if (!enabled) return
        playAsync {
            synthesizeSweep(startHz = 820.0, endHz = 520.0, durationMs = 24, gain = 0.16)
        }
    }

    fun playCorrect(combo: Int = 1) {
        if (!enabled) return
        // Pentatonic scale climbing smoothly with combo!
        val scale = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.5, 1174.66, 1318.5)
        val note = scale[(combo - 1).coerceIn(0, scale.lastIndex)]
        playAsync {
            synthesizeNotes(
                notes = listOf(note to 72, (note * 1.25) to 95),
                gain = 0.24
            )
        }
    }

    fun playFever() {
        if (!enabled) return
        playAsync {
            synthesizeNotes(
                notes = listOf(659.25 to 60, 783.99 to 60, 1046.5 to 120),
                gain = 0.26
            )
        }
    }

    fun playWrong() {
        if (!enabled) return
        playAsync {
            synthesizeSweep(startHz = 240.0, endHz = 140.0, durationMs = 130, gain = 0.24)
        }
    }

    fun playPause() {
        if (!enabled) return
        playAsync {
            synthesizeNotes(listOf(520.0 to 45, 390.0 to 65), gain = 0.18)
        }
    }

    fun playResume() {
        if (!enabled) return
        playAsync {
            synthesizeNotes(listOf(390.0 to 45, 580.0 to 70), gain = 0.18)
        }
    }

    fun playMascotJoy(variant: Int = 0) {
        if (!enabled) return
        val melodies = listOf(
            listOf(660.0 to 55, 880.0 to 85),
            listOf(587.33 to 45, 783.99 to 45, 1046.5 to 90),
            listOf(740.0 to 50, 987.77 to 75),
            listOf(523.25 to 45, 659.25 to 45, 783.99 to 80)
        )
        val chosen = melodies[Math.floorMod(variant, melodies.size)]
        playAsync { synthesizeNotes(chosen, gain = 0.22) }
    }

    fun playVictory() {
        if (!enabled) return
        playAsync {
            synthesizeNotes(
                notes = listOf(523.25 to 75, 659.25 to 75, 783.99 to 75, 1046.5 to 190),
                gain = 0.28
            )
        }
    }

    fun playUnlockFanfare() {
        if (!enabled) return
        playAsync {
            synthesizeNotes(
                notes = listOf(
                    523.25 to 65,
                    659.25 to 65,
                    783.99 to 65,
                    987.77 to 75,
                    1046.50 to 110,
                    1318.51 to 240
                ),
                gain = 0.30
            )
        }
    }

    private fun playAsync(block: () -> ShortArray) {
        try {
            executor.execute {
                try {
                    val pcm = block()
                    writePcm(pcm)
                } catch (_: Throwable) {
                    // Fail silently on headless/no-audio environments
                }
            }
        } catch (_: Throwable) {
            // Ignore executor rejection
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
            val env = exp(-5.0 * t) * (1.0 - exp(-40.0 * t))
            val sample = (sin(phase) * env * gain * Short.MAX_VALUE).toInt()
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
                val attack = (i.toDouble() / 90.0).coerceAtMost(1.0)
                val decay = exp(-4.2 * t)
                val wave = 0.80 * sin(2.0 * PI * freq * i / SAMPLE_RATE) +
                    0.20 * sin(2.0 * PI * freq * 2.0 * i / SAMPLE_RATE)
                val sample = (wave * attack * decay * gain * Short.MAX_VALUE).toInt()
                if (cursor < out.size) {
                    out[cursor++] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
        }
        return out
    }

    private fun writePcm(pcm: ShortArray) {
        if (pcm.isEmpty()) return
        val byteLen = pcm.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteLen)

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
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = ((pcm.size * 1000L) / SAMPLE_RATE) + 25L
            Thread.sleep(sleepMs)
        } finally {
            try {
                track.stop()
                track.release()
            } catch (_: Throwable) {
            }
        }
    }
}
