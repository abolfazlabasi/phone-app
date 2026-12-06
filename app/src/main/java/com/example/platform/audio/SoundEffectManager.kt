package com.example.platform.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffectManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var isEnabled: Boolean = true

    fun playDigitTap() {
        if (!isEnabled) return
        playNotes(listOf(ToneNote(freqHz = 740.0, durationMs = 45, volume = 0.25f)))
    }

    fun playDeleteTap() {
        if (!isEnabled) return
        playNotes(listOf(ToneNote(freqHz = 420.0, durationMs = 45, volume = 0.22f)))
    }

    fun playSubmitGuess() {
        if (!isEnabled) return
        playNotes(
            listOf(
                ToneNote(freqHz = 523.25, durationMs = 55, volume = 0.28f),
                ToneNote(freqHz = 659.25, durationMs = 75, volume = 0.30f)
            )
        )
    }

    fun playHintUsed() {
        if (!isEnabled) return
        playNotes(
            listOf(
                ToneNote(freqHz = 587.33, durationMs = 65, volume = 0.28f),
                ToneNote(freqHz = 880.00, durationMs = 70, volume = 0.28f),
                ToneNote(freqHz = 1174.66, durationMs = 110, volume = 0.30f)
            )
        )
    }

    fun playVictory() {
        if (!isEnabled) return
        playNotes(
            listOf(
                ToneNote(freqHz = 523.25, durationMs = 95, volume = 0.32f),
                ToneNote(freqHz = 659.25, durationMs = 95, volume = 0.32f),
                ToneNote(freqHz = 783.99, durationMs = 95, volume = 0.34f),
                ToneNote(freqHz = 1046.50, durationMs = 240, volume = 0.38f)
            )
        )
    }

    fun playDefeat() {
        if (!isEnabled) return
        playNotes(
            listOf(
                ToneNote(freqHz = 392.00, durationMs = 140, volume = 0.30f),
                ToneNote(freqHz = 349.23, durationMs = 140, volume = 0.28f),
                ToneNote(freqHz = 293.66, durationMs = 260, volume = 0.28f)
            )
        )
    }

    fun playError() {
        if (!isEnabled) return
        playNotes(
            listOf(
                ToneNote(freqHz = 220.0, durationMs = 80, volume = 0.26f),
                ToneNote(freqHz = 185.0, durationMs = 110, volume = 0.26f)
            )
        )
    }

    private fun playNotes(notes: List<ToneNote>) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for (note in notes) {
                    val count = (sampleRate * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val progress = i.toDouble() / count.coerceAtLeast(1)
                        val attack = (i / (sampleRate * 0.008)).coerceAtMost(1.0)
                        val decay = exp(-3.5 * progress)
                        val sample = sin(2.0 * PI * note.freqHz * t) * attack * decay * note.volume
                        pcm[offset + i] = (sample * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                    offset += count
                }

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
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * 2)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val totalDuration = notes.sumOf { it.durationMs }.toLong() + 80L
                kotlinx.coroutines.delay(totalDuration)
                track.stop()
                track.release()
            }
        }
    }

    private data class ToneNote(
        val freqHz: Double,
        val durationMs: Int,
        val volume: Float
    )
}
