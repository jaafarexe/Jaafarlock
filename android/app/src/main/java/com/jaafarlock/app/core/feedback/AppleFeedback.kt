package com.jaafarlock.app.core.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Apple-inspired multimodal feedback engine:
 * Synthesizes ultra-short, warm glass audio waveforms purely in memory (zero network / zero asset bloat)
 * and fires calibrated tactile haptics on the exact same event frame.
 */
class AppleFeedback(context: Context) {
    private val appContext = context.applicationContext
    private val audioExec = Executors.newSingleThreadExecutor()
    private val sampleRate = 44100

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    var soundEnabled: Boolean = true
    var hapticsEnabled: Boolean = true

    fun tap(pitchStep: Int = 0) {
        vibrateLight(8)
        if (!soundEnabled) return
        val baseFreq = 1120.0 + pitchStep * 36.0
        playPcm(synthTone(baseFreq, 640.0, 0.036, 0.14, decay = 95.0))
    }

    fun toggle(on: Boolean) {
        vibrateLight(10)
        if (!soundEnabled) return
        val start = if (on) 680.0 else 520.0
        val end = if (on) 980.0 else 390.0
        playPcm(synthTone(start, end, 0.055, 0.15, decay = 55.0))
    }

    fun tick() {
        if (!soundEnabled) return
        playPcm(synthTone(1440.0, 980.0, 0.024, 0.08, decay = 130.0))
    }

    fun error() {
        vibrateError()
        if (!soundEnabled) return
        val first = synthTone(185.0, 118.0, 0.14, 0.28, decay = 22.0)
        val second = synthTone(150.0, 96.0, 0.16, 0.24, decay = 20.0)
        playPcm(concatWithSilence(first, second, 0.025))
    }

    fun success() {
        vibrateSuccess()
        if (!soundEnabled) return
        val c1 = synthTone(587.33, 587.33, 0.16, 0.18, decay = 14.0)
        val c2 = synthTone(880.0, 880.0, 0.20, 0.17, decay = 12.0)
        val c3 = synthTone(1174.66, 1174.66, 0.28, 0.15, decay = 9.0)
        playPcm(mixStaggered(listOf(c1, c2, c3), stepSamples = (sampleRate * 0.06).toInt()))
    }

    private fun vibrateLight(durationMs: Long) {
        if (!hapticsEnabled || vibrator == null || !vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
        } else {
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    private fun vibrateError() {
        if (!hapticsEnabled || vibrator == null || !vibrator.hasVibrator()) return
        val pattern = longArrayOf(0, 18, 36, 22)
        val amps = intArrayOf(0, 170, 0, 150)
        vibrator.vibrate(VibrationEffect.createWaveform(pattern, amps, -1))
    }

    private fun vibrateSuccess() {
        if (!hapticsEnabled || vibrator == null || !vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        } else {
            vibrator.vibrate(VibrationEffect.createOneShot(20, 160))
        }
    }

    private fun synthTone(
        startFreq: Double,
        endFreq: Double,
        durationSec: Double,
        volume: Double,
        decay: Double
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val pcm = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val frac = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * frac
            phase += 2.0 * PI * freq / sampleRate
            val attack = (i / 140.0).coerceAtMost(1.0)
            val env = attack * exp(-decay * t)
            val sample = (sin(phase) * env * volume * Short.MAX_VALUE)
            pcm[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return pcm
    }

    private fun concatWithSilence(a: ShortArray, b: ShortArray, gapSec: Double): ShortArray {
        val gap = (sampleRate * gapSec).toInt()
        val out = ShortArray(a.size + gap + b.size)
        System.arraycopy(a, 0, out, 0, a.size)
        System.arraycopy(b, 0, out, a.size + gap, b.size)
        return out
    }

    private fun mixStaggered(parts: List<ShortArray>, stepSamples: Int): ShortArray {
        val total = parts.indices.maxOf { it * stepSamples + parts[it].size }
        val mix = IntArray(total)
        parts.forEachIndexed { idx, arr ->
            val offset = idx * stepSamples
            for (i in arr.indices) mix[offset + i] += arr[i].toInt()
        }
        return ShortArray(total) { i -> mix[i].coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort() }
    }

    private fun playPcm(pcm: ShortArray) {
        audioExec.execute {
            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep((pcm.size * 1000L / sampleRate) + 40L)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Gracefully ignore audio errors on muted/constrained devices
            }
        }
    }
}
