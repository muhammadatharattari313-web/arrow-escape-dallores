package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile var soundEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true
    @Volatile var vibrationEnabled: Boolean = true

    fun updateSettings(sound: Boolean, music: Boolean, vibration: Boolean) {
        soundEnabled = sound
        vibrationEnabled = vibration
        if (musicEnabled != music) {
            musicEnabled = music
            if (music) startMusic() else stopMusic()
        }
    }

    fun startMusic() {
        if (!musicEnabled || musicJob?.isActive == true) return
        musicJob = scope.launch {
            // Soft neon synth arpeggio loop (Am - F - C - G)
            val notes = listOf(
                220.0, 261.63, 329.63, 440.0,
                174.61, 220.0, 261.63, 349.23,
                261.63, 329.63, 392.0, 523.25,
                196.0, 246.94, 293.66, 392.0
            )
            var idx = 0
            while (isActive && musicEnabled) {
                playTone(
                    freqStart = notes[idx % notes.size],
                    freqEnd = notes[idx % notes.size],
                    durationMs = 340,
                    volume = 0.045f,
                    waveform = Waveform.SINE
                )
                idx++
                delay(380)
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playExitSwoosh() {
        if (soundEnabled) {
            scope.launch {
                playTone(freqStart = 420.0, freqEnd = 920.0, durationMs = 140, volume = 0.18f, waveform = Waveform.TRIANGLE)
            }
        }
        vibrate(18L)
    }

    fun playBlockedBump() {
        if (soundEnabled) {
            scope.launch {
                playTone(freqStart = 170.0, freqEnd = 90.0, durationMs = 170, volume = 0.24f, waveform = Waveform.SQUARE)
            }
        }
        vibrate(55L)
    }

    fun playHintChime() {
        if (soundEnabled) {
            scope.launch {
                playTone(587.33, 587.33, 90, 0.16f, Waveform.SINE)
                delay(70)
                playTone(880.0, 880.0, 160, 0.18f, Waveform.SINE)
            }
        }
    }

    fun playVictoryFanfare() {
        if (soundEnabled) {
            scope.launch {
                val melody = listOf(523.25, 659.25, 783.99, 1046.50)
                for (note in melody) {
                    playTone(note, note, 130, 0.20f, Waveform.TRIANGLE)
                    delay(100)
                }
            }
        }
        vibrate(40L)
    }

    fun playGameOverTone() {
        if (soundEnabled) {
            scope.launch {
                val melody = listOf(349.23, 311.13, 261.63, 196.0)
                for (note in melody) {
                    playTone(note, note * 0.96, 160, 0.18f, Waveform.TRIANGLE)
                    delay(140)
                }
            }
        }
    }

    fun playButtonClick() {
        if (soundEnabled) {
            scope.launch {
                playTone(620.0, 740.0, 45, 0.11f, Waveform.SINE)
            }
        }
        vibrate(10L)
    }

    fun playCoinClaim() {
        if (soundEnabled) {
            scope.launch {
                playTone(987.77, 987.77, 70, 0.16f, Waveform.SINE)
                delay(65)
                playTone(1318.51, 1318.51, 170, 0.18f, Waveform.SINE)
            }
        }
    }

    private fun vibrate(ms: Long) {
        if (!vibrationEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(ms)
                }
            }
        } catch (_: Throwable) {
        }
    }

    private enum class Waveform { SINE, TRIANGLE, SQUARE }

    private fun playTone(
        freqStart: Double,
        freqEnd: Double,
        durationMs: Int,
        volume: Float,
        waveform: Waveform
    ) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs / 1000).coerceAtLeast(1)
        val buffer = ShortArray(count)
        var phase = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = freqStart + (freqEnd - freqStart) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = if (t < 0.08) t / 0.08 else exp(-3.5 * (t - 0.08))
            val raw = when (waveform) {
                Waveform.SINE -> sin(phase)
                Waveform.TRIANGLE -> (2.0 / PI) * kotlin.math.asin(sin(phase))
                Waveform.SQUARE -> if (sin(phase) >= 0) 0.6 else -0.6
            }
            buffer[i] = (raw * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }

        var track: AudioTrack? = null
        try {
            val minBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferBytes = maxOf(minBytes, count * 2)
            track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(bufferBytes)
                .build()

            track.write(buffer, 0, count)
            track.play()
            Thread.sleep(durationMs.toLong() + 20L)
        } catch (_: Throwable) {
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
