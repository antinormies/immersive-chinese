package com.antinormies.immersivechinese.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import javax.inject.Inject
import javax.inject.Singleton

sealed interface VoiceResult {
    data class Success(val text: String) : VoiceResult
    data class Failure(val message: String) : VoiceResult
}

enum class ListeningState { IDLE, LISTENING, PROCESSING }

/**
 * Free speech recognition using the platform SpeechRecognizer (no API key, no service).
 * Falls back gracefully when the engine is unavailable.
 */
@Singleton
class SpeechValidator @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private var recognizer: SpeechRecognizer? = null
    private var pending: CompletableDeferred<VoiceResult>? = null
    private var onState: ((ListeningState) -> Unit)? = null

    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    fun startListening(onStateChange: (ListeningState) -> Unit = {}): Deferred<VoiceResult> {
        onState = onStateChange
        val deferred = CompletableDeferred<VoiceResult>()
        pending?.cancel()
        pending = deferred

        val sr = recognizer ?: SpeechRecognizer.createSpeechRecognizer(context).also { recognizer = it }
        sr.setRecognitionListener(listener)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        }
        try {
            sr.startListening(intent)
        } catch (e: Exception) {
            deferred.complete(VoiceResult.Failure("Speech recognition unavailable on this device"))
        }
        return deferred
    }

    fun stopListening() {
        try {
            recognizer?.stopListening()
        } catch (_: Exception) {
        }
    }

    fun shutdown() {
        try {
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
        pending?.cancel()
        pending = null
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            onState?.invoke(ListeningState.LISTENING)
        }

        override fun onBeginningOfSpeech() {}

        override fun onRmsChanged(rmsdB: Float) {}

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
            onState?.invoke(ListeningState.PROCESSING)
        }

        override fun onError(error: Int) {
            val pendingNow = pending ?: return
            when (error) {
                SpeechRecognizer.ERROR_NO_MATCH,
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT,
                -> pendingNow.complete(VoiceResult.Success(""))
                else -> pendingNow.complete(
                    VoiceResult.Failure(
                        when (error) {
                            SpeechRecognizer.ERROR_NETWORK -> "Network error"
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission needed"
                            else -> "Couldn't hear you"
                        }
                    )
                )
            }
            onState?.invoke(ListeningState.IDLE)
        }

        override fun onResults(results: Bundle?) {
            val texts = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val best = texts?.firstOrNull()?.trim().orEmpty()
            pending?.complete(VoiceResult.Success(best))
            onState?.invoke(ListeningState.IDLE)
        }

        override fun onPartialResults(partialResults: Bundle?) {}

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }
}
