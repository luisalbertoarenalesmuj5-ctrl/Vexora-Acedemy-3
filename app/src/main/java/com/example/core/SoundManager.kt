package com.example.core

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Lightweight synthesized game SFX player (zero external audio files needed).
 */
class SoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    var soundEnabled: Boolean = true
    var musicEnabled: Boolean = false

    private fun playTone(tone: Int, durationMs: Int, volume: Int = 45) {
        if (!soundEnabled) return
        scope.launch {
            try {
                val gen = ToneGenerator(AudioManager.STREAM_MUSIC, volume)
                gen.startTone(tone, durationMs)
                delay(durationMs.toLong() + 40L)
                gen.release()
            } catch (e: Exception) {
                Log.w("SoundManager", "Tone playback skipped: ${e.message}")
            }
        }
    }

    fun playClick() = playTone(ToneGenerator.TONE_PROP_BEEP, 45, 25)
    fun playCoin() = playTone(ToneGenerator.TONE_PROP_ACK, 120, 50)
    fun playSuccess() = playTone(ToneGenerator.TONE_CDMA_CONFIRM, 220, 55)
    fun playError() = playTone(ToneGenerator.TONE_SUP_ERROR, 180, 45)

    fun playLevelUp() {
        if (!soundEnabled) return
        scope.launch {
            try {
                val gen = ToneGenerator(AudioManager.STREAM_MUSIC, 60)
                gen.startTone(ToneGenerator.TONE_DTMF_1, 100)
                delay(110)
                gen.startTone(ToneGenerator.TONE_DTMF_5, 100)
                delay(110)
                gen.startTone(ToneGenerator.TONE_DTMF_9, 200)
                delay(240)
                gen.release()
            } catch (e: Exception) {
                Log.w("SoundManager", "Level-up playback skipped: ${e.message}")
            }
        }
    }
}
