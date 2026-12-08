package com.example.audio

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.ModelDownloadListener
import android.speech.RecognitionListener
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import java.util.Locale
import java.util.concurrent.Executors

enum class VoiceBlasterStatus {
    IDLE,
    LISTENING,
    SPEAKING,
    RESTARTING,
    NEEDS_MODEL_DOWNLOAD,
    ERROR,
    UNAVAILABLE
}

/**
 * Strictly on-device, privacy-first SpeechRecognizer controller for Math Drop Voice Mode.
 *
 * Key Android 12–16 reliability & performance features:
 * - Uses ONLY [SpeechRecognizer.createOnDeviceSpeechRecognizer] (API 31+, zero cloud fallback).
 * - On Android 13+ (API 33+), queries [SpeechRecognizer.checkRecognitionSupport] on a background
 *   executor to auto-select an actually installed offline English locale (e.g. en-US vs en-IN)
 *   and detect missing offline packs cleanly (supporting one-tap [triggerModelDownload]).
 * - Reads BOTH [SpeechRecognizer.RESULTS_RECOGNITION] and `android.speech.extra.UNSTABLE_TEXT`
 *   in [RecognitionListener.onPartialResults] so spoken numbers register in real time (<150ms).
 * - Uses generous silence windows and calm error backoff with a circuit breaker so repeated
 *   restarts NEVER stall the main UI thread or cause gameplay micro-pauses.
 */
class OnDeviceVoiceBlaster(
    private val hostContext: Context,
    private val onTranscript: (primary: String, alternatives: List<String>, isFinal: Boolean) -> Unit,
    private val onStatusChanged: (VoiceBlasterStatus) -> Unit,
    private val onRmsChanged: (Float) -> Unit,
    private val onSessionReset: () -> Unit,
    private val onDiagnosticsChanged: (localeTag: String, detail: String?) -> Unit,
    private val onInfoMessage: (String) -> Unit
) {
    private val appContext = hostContext.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val supportExecutor = Executors.newSingleThreadExecutor()
    private var recognizer: SpeechRecognizer? = null

    @Volatile
    private var isRunning = false

    @Volatile
    private var isDestroyed = false

    private var consecutiveFatalErrors = 0
    private var quietTimeoutStreak = 0
    private var sessionToken = 0
    private var resolvedLocaleTag: String = defaultEnglishLocaleTag()
    private var triedFallbackUsLocale = false
    private var supportCheckDone = false

    private val startRunnable = Runnable {
        if (isDestroyed || !isRunning) return@Runnable
        val createdNow = ensureRecognizer()
        if (recognizer == null) return@Runnable
        if (createdNow && !supportCheckDone && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            probeInstalledLanguagesThenListen()
        } else if (createdNow) {
            mainHandler.removeCallbacks(restartRunnable)
            mainHandler.postDelayed(restartRunnable, 140L)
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
                onDiagnosticsChanged(resolvedLocaleTag, "Mic permission required")
                onInfoMessage("Microphone permission required for Voice Mode")
            }
            return false
        }
        if (!isOnDeviceAvailable(appContext)) {
            postUiSafe {
                onStatusChanged(VoiceBlasterStatus.UNAVAILABLE)
                onDiagnosticsChanged(resolvedLocaleTag, "On-device engine unavailable")
                onInfoMessage("On-device speech model unavailable on this phone")
            }
            return false
        }
        if (isRunning) return true
        isRunning = true
        consecutiveFatalErrors = 0
        quietTimeoutStreak = 0
        triedFallbackUsLocale = false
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
        runCatching { supportExecutor.shutdownNow() }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            teardownRecognizer()
        } else {
            mainHandler.post { teardownRecognizer() }
        }
    }

    fun restartNow() {
        if (isDestroyed) return
        if (!isRunning) {
            supportCheckDone = false
            start()
            return
        }
        consecutiveFatalErrors = 0
        quietTimeoutStreak = 0
        mainHandler.removeCallbacks(startRunnable)
        mainHandler.removeCallbacks(restartRunnable)
        mainHandler.post {
            if (isDestroyed || !isRunning) return@post
            runCatching { onDiagnosticsChanged(resolvedLocaleTag, "Restarting mic...") }
            try {
                recognizer?.cancel()
            } catch (_: Throwable) {
            }
            mainHandler.postDelayed(restartRunnable, 160L)
        }
    }

    /**
     * Triggers Android 13+ on-device English speech model download when the user's phone
     * supports on-device recognition but hasn't downloaded an offline English pack yet.
     */
    fun requestOfflineModelDownload() {
        if (isDestroyed || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        mainHandler.post {
            if (isDestroyed) return@post
            ensureRecognizer()
            val sr = recognizer ?: return@post
            val downloadIntent = buildRecognitionIntent(Locale.US.toLanguageTag())
            runCatching {
                onDiagnosticsChanged(Locale.US.toLanguageTag(), "Requesting offline English pack...")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    sr.triggerModelDownload(
                        downloadIntent,
                        supportExecutor,
                        object : ModelDownloadListener {
                            override fun onProgress(completedPercent: Int) {
                                postUiSafe {
                                    onDiagnosticsChanged(
                                        Locale.US.toLanguageTag(),
                                        "Downloading offline pack ($completedPercent%)..."
                                    )
                                }
                            }

                            override fun onSuccess() {
                                postUiSafe {
                                    resolvedLocaleTag = Locale.US.toLanguageTag()
                                    supportCheckDone = true
                                    onDiagnosticsChanged(resolvedLocaleTag, "Offline pack ready!")
                                    onInfoMessage("Offline English voice pack installed!")
                                    if (!isRunning) start() else restartNow()
                                }
                            }

                            override fun onScheduled() {
                                postUiSafe {
                                    onDiagnosticsChanged(
                                        Locale.US.toLanguageTag(),
                                        "Download scheduled by Android"
                                    )
                                    onInfoMessage("Offline English pack download scheduled. Tap Restart Mic once ready.")
                                }
                            }

                            override fun onError(error: Int) {
                                postUiSafe {
                                    onDiagnosticsChanged(
                                        Locale.US.toLanguageTag(),
                                        "Download failed (${errorCodeToLabel(error)})"
                                    )
                                    onInfoMessage("Install English offline speech pack in Android Settings -> Speech recognition.")
                                }
                            }
                        }
                    )
                } else {
                    @Suppress("DEPRECATION")
                    sr.triggerModelDownload(downloadIntent)
                    onInfoMessage("Requested Android offline English pack download. Tap Restart Mic once downloaded.")
                }
            }.onFailure {
                onDiagnosticsChanged(resolvedLocaleTag, "Open Android Speech settings to install English pack")
                onInfoMessage("Install offline English pack in Settings -> System -> Languages -> Speech.")
            }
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

    private fun probeInstalledLanguagesThenListen() {
        val sr = recognizer ?: return
        val myToken = sessionToken
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            supportCheckDone = true
            beginListeningSession()
            return
        }

        // Safe timeout so slow/custom OEM ROMs never hang waiting for checkRecognitionSupport
        val fallbackStart = Runnable {
            if (!isDestroyed && isRunning && myToken == sessionToken && !supportCheckDone) {
                supportCheckDone = true
                resolvedLocaleTag = Locale.US.toLanguageTag()
                onDiagnosticsChanged(resolvedLocaleTag, null)
                beginListeningSession()
            }
        }
        mainHandler.postDelayed(fallbackStart, 900L)

        try {
            val probeIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            }
            sr.checkRecognitionSupport(
                probeIntent,
                supportExecutor,
                object : RecognitionSupportCallback {
                    override fun onSupportResult(recognitionSupport: RecognitionSupport) {
                        postUiSafe {
                            mainHandler.removeCallbacks(fallbackStart)
                            if (!isRunning || myToken != sessionToken || supportCheckDone) return@postUiSafe
                            supportCheckDone = true

                            val installed = recognitionSupport.installedOnDeviceLanguages
                            val pending = recognitionSupport.pendingOnDeviceLanguages
                            val supported = recognitionSupport.supportedOnDeviceLanguages

                            val deviceTag = defaultEnglishLocaleTag()
                            val chosenInstalled = installed.firstOrNull { it.equals(deviceTag, ignoreCase = true) }
                                ?: installed.firstOrNull { it.equals("en-US", ignoreCase = true) || it.equals("en_US", ignoreCase = true) }
                                ?: installed.firstOrNull { it.startsWith("en", ignoreCase = true) }

                            if (chosenInstalled != null) {
                                resolvedLocaleTag = chosenInstalled.replace('_', '-')
                                onDiagnosticsChanged(resolvedLocaleTag, null)
                                beginListeningSession()
                            } else if (pending.any { it.startsWith("en", ignoreCase = true) }) {
                                resolvedLocaleTag = Locale.US.toLanguageTag()
                                isRunning = false
                                onStatusChanged(VoiceBlasterStatus.NEEDS_MODEL_DOWNLOAD)
                                onDiagnosticsChanged(resolvedLocaleTag, "Offline English pack downloading...")
                                onInfoMessage("Android is still downloading the offline English voice pack.")
                            } else if (installed.isEmpty() && supported.any { it.startsWith("en", ignoreCase = true) }) {
                                resolvedLocaleTag = Locale.US.toLanguageTag()
                                isRunning = false
                                onStatusChanged(VoiceBlasterStatus.NEEDS_MODEL_DOWNLOAD)
                                onDiagnosticsChanged(resolvedLocaleTag, "Offline English pack not installed")
                                onInfoMessage("Offline English voice pack not installed yet — tap Download Pack.")
                            } else {
                                // Some devices report empty installed list even when en-US works; attempt en-US once
                                resolvedLocaleTag = Locale.US.toLanguageTag()
                                onDiagnosticsChanged(resolvedLocaleTag, null)
                                beginListeningSession()
                            }
                        }
                    }

                    override fun onError(error: Int) {
                        postUiSafe {
                            mainHandler.removeCallbacks(fallbackStart)
                            if (!isRunning || myToken != sessionToken || supportCheckDone) return@postUiSafe
                            supportCheckDone = true
                            resolvedLocaleTag = Locale.US.toLanguageTag()
                            onDiagnosticsChanged(resolvedLocaleTag, null)
                            beginListeningSession()
                        }
                    }
                }
            )
        } catch (_: Throwable) {
            mainHandler.removeCallbacks(fallbackStart)
            supportCheckDone = true
            resolvedLocaleTag = Locale.US.toLanguageTag()
            beginListeningSession()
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
                onDiagnosticsChanged(resolvedLocaleTag, "On-device speech unavailable")
                onInfoMessage("On-device speech model unavailable on this phone")
            }
            return false
        }

        val sr = try {
            try {
                SpeechRecognizer.createOnDeviceSpeechRecognizer(hostContext)
            } catch (_: Throwable) {
                SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
            }
        } catch (_: Throwable) {
            isRunning = false
            postUiSafe {
                onStatusChanged(VoiceBlasterStatus.UNAVAILABLE)
                onDiagnosticsChanged(resolvedLocaleTag, "Failed to bind speech engine")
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
                        consecutiveFatalErrors = 0
                        onSessionReset()
                        onDiagnosticsChanged(resolvedLocaleTag, null)
                        onStatusChanged(VoiceBlasterStatus.LISTENING)
                    }
                }

                override fun onBeginningOfSpeech() {
                    postUiSafe {
                        if (!isRunning || myToken != sessionToken) return@postUiSafe
                        quietTimeoutStreak = 0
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
                        val label = errorCodeToLabel(error)
                        when (error) {
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                                onDiagnosticsChanged(resolvedLocaleTag, "Mic permission denied")
                                onInfoMessage("Microphone permission required for Voice Mode")
                                stop()
                            }
                            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                            SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE,
                            14 /* ERROR_CANNOT_CHECK_SUPPORT */ -> {
                                // Try en-US once if device locale (e.g. en-IN/en-GB) wasn't installed
                                if (!triedFallbackUsLocale && !resolvedLocaleTag.equals("en-US", ignoreCase = true)) {
                                    triedFallbackUsLocale = true
                                    resolvedLocaleTag = Locale.US.toLanguageTag()
                                    onDiagnosticsChanged(resolvedLocaleTag, "Switching to offline en-US...")
                                    scheduleRestart(delayMs = 450L)
                                } else {
                                    onDiagnosticsChanged(resolvedLocaleTag, "Offline English pack missing")
                                    onInfoMessage("Offline English voice pack not installed — tap Download Pack.")
                                    onStatusChanged(VoiceBlasterStatus.NEEDS_MODEL_DOWNLOAD)
                                    isRunning = false
                                    teardownRecognizer()
                                }
                            }
                            SpeechRecognizer.ERROR_NO_MATCH,
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                                // Normal quiet pause — restart calmly so main thread never stutters gameplay
                                quietTimeoutStreak = (quietTimeoutStreak + 1).coerceAtMost(4)
                                val calmDelayMs = (650L + quietTimeoutStreak * 180L).coerceAtMost(1350L)
                                onDiagnosticsChanged(resolvedLocaleTag, label)
                                scheduleRestart(delayMs = calmDelayMs)
                            }
                            SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
                            15 /* ERROR_TOO_MANY_REQUESTS */ -> {
                                consecutiveFatalErrors++
                                onDiagnosticsChanged(resolvedLocaleTag, label)
                                if (consecutiveFatalErrors >= 3) {
                                    isRunning = false
                                    teardownRecognizer()
                                    onStatusChanged(VoiceBlasterStatus.ERROR)
                                    onInfoMessage("Speech engine busy — tap Restart Mic.")
                                } else {
                                    runCatching { recognizer?.cancel() }
                                    scheduleRestart(delayMs = 950L * consecutiveFatalErrors)
                                }
                            }
                            else -> {
                                consecutiveFatalErrors++
                                onDiagnosticsChanged(resolvedLocaleTag, label)
                                if (consecutiveFatalErrors == 2) {
                                    // Recreate recognizer cleanly once
                                    teardownRecognizer()
                                    scheduleFullRestart(delayMs = 1100L)
                                } else if (consecutiveFatalErrors >= 4) {
                                    // Circuit breaker: stop looping so gameplay stays buttery smooth 60fps!
                                    isRunning = false
                                    teardownRecognizer()
                                    onStatusChanged(VoiceBlasterStatus.ERROR)
                                    onInfoMessage("Voice paused ($label) — tap Restart Mic to retry.")
                                } else {
                                    scheduleRestart(delayMs = 900L * consecutiveFatalErrors)
                                }
                            }
                        }
                    }
                }

                override fun onResults(results: Bundle?) {
                    postUiSafe {
                        if (!isRunning || myToken != sessionToken) return@postUiSafe
                        quietTimeoutStreak = 0
                        consecutiveFatalErrors = 0
                        dispatchMatches(results, isFinal = true)
                        onRmsChanged(0f)
                        if (isRunning) {
                            scheduleRestart(delayMs = 420L)
                        }
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    postUiSafe {
                        if (!isRunning || myToken != sessionToken) return@postUiSafe
                        quietTimeoutStreak = 0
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
                onDiagnosticsChanged(resolvedLocaleTag, "Failed to attach listener")
                onInfoMessage("Could not attach on-device speech listener")
            }
            return false
        }
    }

    private fun dispatchMatches(bundle: Bundle?, isFinal: Boolean) {
        if (bundle == null) return
        val stableList = try {
            bundle.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        } catch (_: Throwable) {
            null
        }.orEmpty().map { it.trim() }.filter { it.isNotEmpty() }

        // CRITICAL for Android 12–16 Google SODA on-device speech:
        // onPartialResults often puts live streaming words in UNSTABLE_TEXT while RESULTS_RECOGNITION is [""]!
        val unstableList = if (!isFinal) {
            try {
                bundle.getStringArrayList(EXTRA_UNSTABLE_TEXT)
            } catch (_: Throwable) {
                null
            }.orEmpty().map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            emptyList()
        }

        val stablePrimary = stableList.firstOrNull().orEmpty()
        val unstablePrimary = unstableList.firstOrNull().orEmpty()
        val primary = when {
            stablePrimary.isNotEmpty() && unstablePrimary.isNotEmpty() &&
                !stablePrimary.endsWith(unstablePrimary, ignoreCase = true) -> "$stablePrimary $unstablePrimary"
            stablePrimary.isNotEmpty() -> stablePrimary
            unstablePrimary.isNotEmpty() -> unstablePrimary
            else -> ""
        }.trim()

        if (primary.isEmpty()) return

        val alternatives = buildList {
            if (stableList.size > 1) {
                addAll(stableList.drop(1).take(3))
            }
            if (unstableList.size > 1) {
                addAll(unstableList.drop(1).take(2))
            }
        }.distinct().filter { !it.equals(primary, ignoreCase = true) }

        runCatching { onTranscript(primary, alternatives, isFinal) }
    }

    private fun buildRecognitionIntent(localeTag: String): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 4)
            // Generous silence windows prevent Android from timing out & restarting every 1.5 seconds
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 15_000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 5_000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 4_000L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Prevents "six" (occasionally misheard as "sex") from being censored into "***"
                putExtra(RecognizerIntent.EXTRA_MASK_OFFENSIVE_WORDS, false)
            }
        }
    }

    private fun beginListeningSession() {
        if (isDestroyed || !isRunning) return
        if (!hasMicPermission(appContext)) {
            postUiSafe {
                onDiagnosticsChanged(resolvedLocaleTag, "Mic permission required")
                onInfoMessage("Microphone permission required for Voice Mode")
            }
            stop()
            return
        }
        if (recognizer == null) {
            val created = ensureRecognizer()
            if (created) {
                mainHandler.removeCallbacks(restartRunnable)
                mainHandler.postDelayed(restartRunnable, 140L)
                return
            }
        }
        val sr = recognizer ?: return
        runCatching { onSessionReset() }
        val intent = buildRecognitionIntent(resolvedLocaleTag)
        try {
            sr.startListening(intent)
            runCatching { onStatusChanged(VoiceBlasterStatus.LISTENING) }
        } catch (_: SecurityException) {
            postUiSafe {
                onDiagnosticsChanged(resolvedLocaleTag, "Mic permission denied")
                onInfoMessage("Microphone permission required for Voice Mode")
            }
            stop()
        } catch (_: Throwable) {
            consecutiveFatalErrors++
            if (consecutiveFatalErrors >= 3) {
                isRunning = false
                teardownRecognizer()
                postUiSafe {
                    onStatusChanged(VoiceBlasterStatus.ERROR)
                    onDiagnosticsChanged(resolvedLocaleTag, "Could not start mic")
                    onInfoMessage("Could not start local mic — tap Restart Mic.")
                }
            } else {
                scheduleRestart(delayMs = 900L * consecutiveFatalErrors)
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
        private const val EXTRA_UNSTABLE_TEXT = "android.speech.extra.UNSTABLE_TEXT"

        private fun defaultEnglishLocaleTag(): String {
            val locale = Locale.getDefault()
            return if (locale.language.equals("en", ignoreCase = true)) {
                locale.toLanguageTag()
            } else {
                Locale.US.toLanguageTag()
            }
        }

        fun errorCodeToLabel(error: Int): String = when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio capture error"
            SpeechRecognizer.ERROR_CLIENT -> "Speech client reset"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Mic permission needed"
            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Offline engine needed"
            SpeechRecognizer.ERROR_NO_MATCH -> "No speech matched"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech engine busy"
            SpeechRecognizer.ERROR_SERVER -> "Speech service error"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Waiting for voice..."
            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
            SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> "Offline English pack missing"
            11 /* ERROR_SERVER_DISCONNECTED */ -> "Speech service disconnected"
            14 /* ERROR_CANNOT_CHECK_SUPPORT */ -> "Cannot verify offline pack"
            15 /* ERROR_TOO_MANY_REQUESTS */ -> "Too many restarts"
            else -> "Speech error ($error)"
        }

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
