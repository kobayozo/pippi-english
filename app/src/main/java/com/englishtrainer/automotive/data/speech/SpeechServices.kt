package com.englishtrainer.automotive.data.speech

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class TtsSpeaker(app: Application) : TextToSpeech.OnInitListener {
    private val tts = TextToSpeech(app, this)
    private var ready = false
    private var pending: Pair<String, Float>? = null
    private val _speaking = MutableStateFlow(false)
    val speaking: StateFlow<Boolean> = _speaking.asStateFlow()

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        if (ready) {
            tts.language = Locale.US
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _speaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _speaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _speaking.value = false
                }
            })
            pending?.let { (text, rate) -> speak(text, rate) }
            pending = null
        }
    }

    fun speak(text: String, rate: Float = 1.0f) {
        if (!ready) {
            pending = text to rate
            return
        }
        tts.setSpeechRate(rate)
        tts.speak(forSpeech(text), TextToSpeech.QUEUE_FLUSH, null, "utt-${System.nanoTime()}")
    }

    private fun forSpeech(text: String): String =
        text.replace(Regex("AUTOSAR", RegexOption.IGNORE_CASE), "auto sar")

    fun stop() {
        _speaking.value = false
        tts.stop()
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}

class SpeechListener(app: Application) {
    val onDevice: Boolean = SpeechRecognizer.isOnDeviceRecognitionAvailable(app)
    private val recognizer = if (onDevice) {
        SpeechRecognizer.createOnDeviceSpeechRecognizer(app)
    } else {
        SpeechRecognizer.createSpeechRecognizer(app)
    }
    private val _partial = MutableStateFlow("")
    private val _final = MutableStateFlow<String?>(null)
    private val _listening = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _level = MutableStateFlow(0f)
    private val _epoch = MutableStateFlow(0)
    private var session = 0

    val partial: StateFlow<String> = _partial.asStateFlow()
    val finalText: StateFlow<String?> = _final.asStateFlow()
    val epoch: StateFlow<Int> = _epoch.asStateFlow()
    val listening: StateFlow<Boolean> = _listening.asStateFlow()
    val error: StateFlow<String?> = _error.asStateFlow()
    val level: StateFlow<Float> = _level.asStateFlow()

    fun start() {
        val mine = ++session
        _final.value = null
        _partial.value = ""
        _error.value = null
        _listening.value = true
        recognizer.setRecognitionListener(listener(mine))
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 4_000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 12_000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 8_000L)
        }
        recognizer.startListening(intent)
    }

    private fun listener(mine: Int) = object : RecognitionListener {
        private fun live() = mine == session

        override fun onReadyForSpeech(params: Bundle?) {
            if (!live()) return
            _listening.value = true
            _error.value = null
        }

        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) {
            if (!live()) return
            _level.value = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
        }

        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() {
            if (!live()) return
            _level.value = 0f
        }

        override fun onError(error: Int) {
            if (!live()) return
            _listening.value = false
            _level.value = 0f
            if (error != SpeechRecognizer.ERROR_NO_MATCH && error != SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                _error.value = "音声を聞き取れませんでした"
            }
        }

        override fun onResults(results: Bundle?) {
            if (!live()) return
            _listening.value = false
            _level.value = 0f
            val text = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                .orEmpty()
            _final.value = text
            _partial.value = text
            _epoch.value = _epoch.value + 1
        }

        override fun onPartialResults(partialResults: Bundle?) {
            if (!live()) return
            val text = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                .orEmpty()
            if (text.isNotBlank()) _partial.value = text
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    fun stop() {
        recognizer.stopListening()
        _listening.value = false
    }

    fun destroy() {
        recognizer.destroy()
    }
}
