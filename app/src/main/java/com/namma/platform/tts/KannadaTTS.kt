package com.namma.platform.tts

import android.content.Context
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class KannadaTTS(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech = TextToSpeech(context, this)
    private var isReady = false
    private var pendingText: String? = null

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val kannadaLocale = Locale("kn", "IN")
            val result = tts.setLanguage(kannadaLocale)

            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Fallback to English if Kannada is not installed
                Log.w("KannadaTTS", "Kannada TTS not available, using default")
                tts.setLanguage(Locale.ENGLISH)
            }

            // Set volume to device maximum
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume, 0)

            tts.setSpeechRate(0.85f)   // Slightly slower for clarity
            tts.setPitch(1.0f)

            isReady = true
            pendingText?.let { speak(it) }
            pendingText = null
        }
    }

    fun speak(text: String) {
        if (isReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "NammaPlatform")
        } else {
            pendingText = text  // Queue it until TTS is ready
        }
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
