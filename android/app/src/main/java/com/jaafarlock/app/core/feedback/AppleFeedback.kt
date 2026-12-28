package com.jaafarlock.app.core.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Zero-latency polyphonic Apple-grade Audio-Haptic Engine.
 * Pre-synthesizes crystalline glass .wav micro-samples once into cacheDir and loads them into SoundPool
 * so keypad taps, toggles, cooldown ticks, errors, and unlock chimes fire in <5ms with zero blocking.
 */
class AppleFeedback(context: Context) {
    private val appContext = context.applicationContext
    private val sampleRate = 44100

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    private val soundPool: SoundPool? = runCatching {
        SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    }.getOrNull()

    private var tapId = 0
    private var toggleOnId = 0
    private var toggleOffId = 0
    private var tickId = 0
    private var errorId = 0
    private var successId = 0

    var soundEnabled: Boolean = true
    var hapticsEnabled: Boolean = true

    init {
        runCatching {
            val dir = File(appContext.cacheDir, "jaafar_sfx").apply { mkdirs() }
            tapId = loadWav(dir, "tap.wav", synthTone(1240.0, 620.0, 0.032, 0.16, 105.0))
            toggleOnId = loadWav(dir, "toggle_on.wav", synthTone(660.0, 1040.0, 0.055, 0.18, 52.0))
            toggleOffId = loadWav(dir, "toggle_off.wav", synthTone(560.0, 380.0, 0.050, 0.16, 58.0))
            tickId = loadWav(dir, "tick.wav", synthTone(1520.0, 1020.0, 0.020, 0.09, 140.0))
            errorId = loadWav(
                dir,
                "error.wav",
                concatWithSilence(
                    synthTone(190.0, 118.0, 0.12, 0.28, 26.0),
                    synthTone(148.0, 92.0, 0.15, 0.25, 22.0),
                    0.028
                )
            )
            successId = loadWav(
                dir,
                "success.wav",
                mixStaggered(
                    listOf(
                        synthTone(587.33, 587.33, 0.20, 0.20, 12.0),
                        synthTone(880.0, 880.0, 0.26, 0.18, 10.0),
                        synthTone(1174.66, 1174.66, 0.34, 0.15, 8.0)
                    ),
                    stepSamples = (sampleRate * 0.058).toInt()
                )
            )
        }
    }

    fun tap(pitchStep: Int = 0) {
        vibrateLight(7)
        if (!soundEnabled || tapId == 0) return
        val rate = (0.94f + (pitchStep.coerceIn(-4, 10) * 0.015f)).coerceIn(0.8f, 1.25f)
        runCatching { soundPool?.play(tapId, 0.85f, 0.85f, 1, 0, rate) }
    }

    fun toggle(on: Boolean) {
        vibrateLight(9)
        val id = if (on) toggleOnId else toggleOffId
        if (!soundEnabled || id == 0) return
        runCatching { soundPool?.play(id, 0.85f, 0.85f, 1, 0, 1f) }
    }

    fun tick() {
        if (!soundEnabled || tickId == 0) return
        runCatching { soundPool?.play(tickId, 0.65f, 0.65f, 0, 0, 1f) }
    }

    fun error() {
        vibrateError()
        if (!soundEnabled || errorId == 0) return
        runCatching { soundPool?.play(errorId, 0.95f, 0.95f, 2, 0, 1f) }
    }

    fun success() {
        vibrateSuccess()
        if (!soundEnabled || successId == 0) return
        runCatching { soundPool?.play(successId, 0.92f, 0.92f, 2, 0, 1f) }
    }

    private fun vibrateLight(durationMs: Long) {
        if (!hapticsEnabled || vibrator == null || !vibrator.hasVibrator()) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    private fun vibrateError() {
        if (!hapticsEnabled || vibrator == null || !vibrator.hasVibrator()) return
        runCatching {
            vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 18, 34, 24), intArrayOf(0, 185, 0, 155), -1))
        }
    }

    private fun vibrateSuccess() {
        if (!hapticsEnabled || vibrator == null || !vibrator.hasVibrator()) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(18, 170))
            }
        }
    }

    private fun loadWav(dir: File, name: String, pcm: ShortArray): Int {
        val file = File(dir, name)
        writeWav(file, pcm)
        return soundPool?.load(file.absolutePath, 1) ?: 0
    }

    private fun writeWav(file: File, pcm: ShortArray) {
        val dataSize = pcm.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1) // PCM
            putShort(1) // mono
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray())
            putInt(dataSize)
        }
        FileOutputStream(file).use { out ->
            out.write(header.array())
            val buf = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
            pcm.forEach { buf.putShort(it) }
            out.write(buf.array())
        }
    }

    private fun synthTone(startFreq: Double, endFreq: Double, durationSec: Double, volume: Double, decay: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val pcm = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val frac = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * frac
            phase += 2.0 * PI * freq / sampleRate
            val attack = (i / 110.0).coerceAtMost(1.0)
            val env = attack * exp(-decay * t)
            val harmonic = sin(phase) * 0.85 + sin(phase * 2.0) * 0.15
            pcm[i] = (harmonic * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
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
}
