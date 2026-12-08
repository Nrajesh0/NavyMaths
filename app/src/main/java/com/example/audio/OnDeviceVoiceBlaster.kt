package com.example.audio

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import java.util.Locale

enum class VoiceBlasterStatus {
    IDLE,
    LISTENING,
    SPEAKING,
    RESTARTING,
    UNAVAILABLE
}

/**
 * Strictly on-device, privacy-first SpeechRecognizer controller for Math Drop Voice Mode.
 *
 * Crash-safety & privacy guarantees:
 * - Uses ONLY [SpeechRecognizer.createOnDeviceSpeechRecognizer] (Android 12+ / API 31+).
 * - NEVER falls back to cloud [SpeechRecognizer.createSpeechRecognizer].
 * - Verifies RECORD_AUDIO permission & on-device availability before binding.
 * - Serializes all recognizer lifecycle calls and listener callbacks safely onto Main Looper.
 * - Guards against NaN/Infinite RMS values, post-destroy callbacks, rapid mode toggles,
 *   and transient Android 12–16 SODA binding/busy errors.
 */
class OnDeviceVoiceBlaster(
    private val hostContext: Context,
    private val onTranscript: (primary: String, alternatives: List<String>, isFinal: Boolean) -> Unit,
    private val onStatusChanged: (VoiceBlasterStatus) -> Unit,
    private val onRmsChanged: (Float) -> Unit,
    private val onSessionReset: () -> Unit,
    private val onInfoMessage: (String) -> Unit
) {
    private val appContext = hostContext.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null

    @Volatile
    private var isRunning = false

    @Volatile
    private var isDestroyed = false

    private var consecutiveErrors = 0
    private var sessionToken = 0

    private val startRunnable = Runnable {
        if (isDestroyed || !isRunning) return@Runnable
        val createdNow = ensureRecognizer()
        if (recognizer == null) return@Runnable
        if (createdNow) {
            // Brief settle delay prevents Android 13–16 ERROR_CLIENT / premature bind races
            mainHandler.removeCallbacks(restartRunnable)
            mainHandler.postDelayed(restartRunnable, 120L)
        } else {
            beginListeningSession()
        }
    }

    private val restartRunnable = Runnable {
        if (!isDestroyed && isRunning) {
            beginListeningSession()
        }
    }

    fun start(): Boolean {
        if (isDestroyed) return false
        if (!hasMicPermission(appContext)) {
            postUiSafe {
                onStatusChanged(VoiceBlasterStatus.IDLE)
                onInfoMessage("Microphone permission required for Voice Mode")
            }
            return false
        }
        if (!isOnDeviceAvailable(appContext)) {
            postUiSafe {
                onStatusChanged(VoiceBlasterStatus.UNAVAILABLE)
                onInfoMessage("On-device speech model unavailable on this phone")
            }
            return false
        }
        if (isRunning) return true
        isRunning = true
        consecutiveErrors = 0
        sessionToken++
        mainHandler.removeCallbacks(startRunnable)
        mainHandler.removeCallbacks(restartRunnable)
        mainHandler.post(startRunnable)
        return true
    }

    fun stop() {
        isRunning = false
        sessionToken++
        mainHandler.removeCallbacks(startRunnable)
        mainHandler.removeCallbacks(restartRunnable)
        mainHandler.post {
            teardownRecognizer()
            if (!isDestroyed) {
                runCatching { onRmsChanged(0f) }
                runCatching { onStatusChanged(VoiceBlasterStatus.IDLE) }
            }
        }
    }

    fun destroy() {
        isDestroyed = true
        isRunning = false
        sessionToken++
        mainHandler.removeCallbacksAndMessages(null)
        if (Looper.myLooper() == Looper.getMainLooper()) {
            teardownRecognizer()
        } else {
            mainHandler.post { teardownRecognizer() }
        }
    }

    fun restartNow() {
        if (isDestroyed) return
        if (!isRunning) {
            start()
            return
        }
        consecutiveErrors = 0
        mainHandler.removeCallbacks(startRunnable)
        mainHandler.removeCallbacks(restartRunnable)
        mainHandler.post {
            if (isDestroyed || !isRunning) return@post
            try {
                recognizer?.cancel()
            } catch (_: Throwable) {
            }
            beginListeningSession()
        }
    }

    private fun postUiSafe(block: () -> Unit) {
        if (isDestroyed) return
        if (Looper.myLooper() == Looper.getMainLooper()) {
            if (!isDestroyed) runCatching(block)
        } else {
            mainHandler.post {
                if (!isDestroyed) runCatching(block)
            }
        }
    }

    /** Returns true if a brand-new recognizer instance was created on this call. */
    private fun ensureRecognizer(): Boolean {
        if (recognizer != null) return false
        if (isDestroyed || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        if (!isOnDeviceAvailable(appContext)) {
            isRunning = false
            postUiSafe {
                onStatusChanged(VoiceBlasterStatus.UNAVAILABLE)
                onInfoMessage("On-device speech model unavailable on this phone")
            }
            return false
        }

        val sr = try {
            // Prefer Activity context when available; fall back to applicationContext if needed
            try {
                SpeechRecognizer.createOnDeviceSpeechRecognizer(hostContext)
            } catch (_: Throwable) {
                SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
            }
        } catch (_: Throwable) {
            isRunning = false
            postUiSafe {
                onStatusChanged(VoiceBlasterStatus.UNAVAILABLE)
                onInfoMessage("Could not initialize on-device speech engine")
            }
            return false
        }

        val myToken = sessionToken
        try {
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    postUiSafe {
                        if (!isRunning || myToken != sessionToken) return@postUiSafe
                        consecutiveErrors = 0
                        onSessionReset()
                        onStatusChanged(VoiceBlasterStatus.LISTENING)
                    }
                }

                override fun onBeginningOfSpeech() {
                    postUiSafe {
                        if (!isRunning || myToken != sessionToken) return@postUiSafe
                        onStatusChanged(VoiceBlasterStatus.SPEAKING)
                    }
                }

                override fun onRmsChanged(rmsdB: Float) {
                    if (!rmsdB.isFinite()) return
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    if (!normalized.isFinite()) return
                    postUiSafe {
                        if (!isRunning || myToken != sessionToken) return@postUiSafe
                        onRmsChanged(normalized)
                    }
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    postUiSafe {
                        if (myToken != sessionToken) return@postUiSafe
                        onRmsChanged(0f)
                    }
                }

                override fun onError(error: Int) {
                    postUiSafe {
                        onRmsChanged(0f)
                        if (!isRunning || myToken != sessionToken) return@postUiSafe
                        when (error) {
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                                onInfoMessage("Microphone permission required for Voice Mode")
                                stop()
                            }
                            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                            SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE,
                            14 /* ERROR_CANNOT_CHECK_SUPPORT */ -> {
                                onInfoMessage("Offline English voice pack not installed on device")
                                onStatusChanged(VoiceBlasterStatus.UNAVAILABLE)
                                isRunning = false
                                teardownRecognizer()
                            }
                            SpeechRecognizer.ERROR_NO_MATCH,
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                                scheduleRestart(delayMs = 280L)
                            }
                            SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
                            15 /* ERROR_TOO_MANY_REQUESTS */ -> {
                                scheduleRestart(delayMs = 550L)
                            }
                            else -> {
                                consecutiveErrors++
                                if (consecutiveErrors >= 4) {
                                    // Recreate recognizer cleanly after repeated transient/bind errors
                                    teardownRecognizer()
                                    consecutiveErrors = 0
                                    scheduleFullRestart(delayMs = 700L)
                                } else {
                                    val backoffMs = (380L * consecutiveErrors).coerceAtMost(1500L)
                                    scheduleRestart(delayMs = backoffMs)
                                }
                            }
                        }
                    }
                }

                override fun onResults(results: Bundle?) {
                    postUiSafe {
                        if (!isRunning || myToken != sessionToken) return@postUiSafe
                        dispatchMatches(results, isFinal = true)
                        onRmsChanged(0f)
                        if (isRunning) {
                            scheduleRestart(delayMs = 220L)
                        }
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    postUiSafe {
                        if (!isRunning || myToken != sessionToken) return@postUiSafe
                        dispatchMatches(partialResults, isFinal = false)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
            recognizer = sr
            return true
        } catch (_: Throwable) {
            runCatching { sr.destroy() }
            isRunning = false
            postUiSafe {
                onStatusChanged(VoiceBlasterStatus.UNAVAILABLE)
                onInfoMessage("Could not attach on-device speech listener")
            }
            return false
        }
    }

    private fun dispatchMatches(bundle: Bundle?, isFinal: Boolean) {
        val matches = try {
            bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        } catch (_: Throwable) {
            null
        } ?: return
        val cleaned = matches.map { it.trim() }.filter { it.isNotEmpty() }.take(3)
        if (cleaned.isEmpty()) return
        val primary = cleaned.first()
        val alternatives = if (cleaned.size > 1) cleaned.drop(1) else emptyList()
        runCatching { onTranscript(primary, alternatives, isFinal) }
    }

    private fun beginListeningSession() {
        if (isDestroyed || !isRunning) return
        if (!hasMicPermission(appContext)) {
            postUiSafe { onInfoMessage("Microphone permission required for Voice Mode") }
            stop()
            return
        }
        if (recognizer == null) {
            val created = ensureRecognizer()
            if (created) {
                mainHandler.removeCallbacks(restartRunnable)
                mainHandler.postDelayed(restartRunnable, 120L)
                return
            }
        }
        val sr = recognizer ?: return
        runCatching { onSessionReset() }
        val activeLocale = Locale.getDefault().let { locale ->
            if (locale.language.equals("en", ignoreCase = true)) locale.toLanguageTag()
            else Locale.US.toLanguageTag()
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, activeLocale)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        try {
            sr.startListening(intent)
            runCatching { onStatusChanged(VoiceBlasterStatus.LISTENING) }
        } catch (_: SecurityException) {
            postUiSafe { onInfoMessage("Microphone permission required for Voice Mode") }
            stop()
        } catch (_: Throwable) {
            consecutiveErrors++
            if (consecutiveErrors >= 4) {
                teardownRecognizer()
                consecutiveErrors = 0
                scheduleFullRestart(delayMs = 700L)
            } else {
                scheduleRestart(delayMs = 500L)
            }
        }
    }

    private fun scheduleRestart(delayMs: Long) {
        if (isDestroyed || !isRunning) return
        runCatching { onStatusChanged(VoiceBlasterStatus.RESTARTING) }
        mainHandler.removeCallbacks(restartRunnable)
        mainHandler.postDelayed(restartRunnable, delayMs)
    }

    private fun scheduleFullRestart(delayMs: Long) {
        if (isDestroyed || !isRunning) return
        runCatching { onStatusChanged(VoiceBlasterStatus.RESTARTING) }
        mainHandler.removeCallbacks(startRunnable)
        mainHandler.removeCallbacks(restartRunnable)
        mainHandler.postDelayed(startRunnable, delayMs)
    }

    private fun teardownRecognizer() {
        val sr = recognizer ?: return
        recognizer = null
        try {
            sr.cancel()
        } catch (_: Throwable) {
        }
        try {
            sr.destroy()
        } catch (_: Throwable) {
        }
    }

    companion object {
        fun hasMicPermission(context: Context): Boolean {
            return try {
                ContextCompat.checkSelfPermission(
                    context.applicationContext,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
            } catch (_: Throwable) {
                false
            }
        }

        fun isOnDeviceAvailable(context: Context): Boolean {
            return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                try {
                    SpeechRecognizer.isOnDeviceRecognitionAvailable(context.applicationContext)
                } catch (_: Throwable) {
                    false
                }
        }
    }
}
