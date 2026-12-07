package com.example.feedback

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
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class GardenAudioAndHaptics(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var vibrationEnabled: Boolean = true

    private val pentatonicHz = doubleArrayOf(
        523.25, // C5
        587.33, // D5
        659.25, // E5
        783.99, // G5
        880.00, // A5
        1046.50 // C6
    )

    fun onTileRotated() {
        if (vibrationEnabled) vibrateShort(12L, 70)
        if (soundEnabled) playChime(freqHz = 523.25, durationMs = 85, volume = 0.25)
    }

    fun onFireflyStep(stepIndex: Int) {
        if (soundEnabled) {
            val freq = pentatonicHz[stepIndex % pentatonicHz.size]
            playChime(freqHz = freq, durationMs = 110, volume = 0.22)
        }
    }

    fun onPathBlockedOrStopped() {
        if (vibrationEnabled) vibrateShort(26L, 120)
        if (soundEnabled) playChime(freqHz = 233.08, durationMs = 150, volume = 0.24)
    }

    fun onLanternLit() {
        if (vibrationEnabled) vibrateWinPattern()
        if (soundEnabled) playArpeggio(listOf(523.25, 659.25, 783.99, 1046.50))
    }

    fun onHintUsed() {
        if (vibrationEnabled) vibrateShort(15L, 90)
        if (soundEnabled) playChime(freqHz = 783.99, durationMs = 140, volume = 0.24)
    }

    private fun playChime(freqHz: Double, durationMs: Int, volume: Double) {
        scope.launch {
            try {
                val sampleRate = 22050
                val count = (sampleRate * durationMs) / 1000
                val samples = ShortArray(count)
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val attack = minOf(1.0, i / (sampleRate * 0.006))
                    val decay = exp(-t * 14.0)
                    val wave = sin(2.0 * PI * freqHz * t) * 0.78 +
                        sin(2.0 * PI * freqHz * 2.0 * t) * 0.22
                    val value = (wave * attack * decay * volume * Short.MAX_VALUE).toInt()
                    samples[i] = value.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                playPcmBuffer(samples, sampleRate, durationMs + 40L)
            } catch (_: Throwable) {
                // Safely ignore audio unavailability on headless/test devices
            }
        }
    }

    private fun playArpeggio(notesHz: List<Double>) {
        scope.launch {
            try {
                val sampleRate = 22050
                val noteGapMs = 75
                val totalMs = notesHz.size * noteGapMs + 280
                val count = (sampleRate * totalMs) / 1000
                val mix = DoubleArray(count)

                notesHz.forEachIndexed { idx, freq ->
                    val startSample = (idx * noteGapMs * sampleRate) / 1000
                    for (i in startSample until count) {
                        val t = (i - startSample).toDouble() / sampleRate
                        val attack = minOf(1.0, (i - startSample) / (sampleRate * 0.008))
                        val decay = exp(-t * 7.5)
                        val wave = sin(2.0 * PI * freq * t) * 0.8 +
                            sin(2.0 * PI * freq * 2.0 * t) * 0.2
                        mix[i] += wave * attack * decay * 0.22
                    }
                }

                val samples = ShortArray(count) { i ->
                    (mix[i] * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }
                playPcmBuffer(samples, sampleRate, totalMs + 60L)
            } catch (_: Throwable) {
                // Safely ignore audio unavailability
            }
        }
    }

    private fun playPcmBuffer(samples: ShortArray, sampleRate: Int, sleepMs: Long) {
        val byteSize = samples.size * 2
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
            .setBufferSizeInBytes(byteSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        Thread.sleep(sleepMs)
        track.stop()
        track.release()
    }

    private fun vibrateShort(millis: Long, amplitude: Int) {
        try {
            val vibrator = obtainVibrator() ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(millis, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(millis)
            }
        } catch (_: Throwable) {
            // Ignore in test environments
        }
    }

    private fun vibrateWinPattern() {
        try {
            val vibrator = obtainVibrator() ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0, 22, 65, 36)
                val amps = intArrayOf(0, 90, 0, 140)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(longArrayOf(0, 22, 65, 36), -1)
            }
        } catch (_: Throwable) {
            // Ignore in test environments
        }
    }

    private fun obtainVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}
