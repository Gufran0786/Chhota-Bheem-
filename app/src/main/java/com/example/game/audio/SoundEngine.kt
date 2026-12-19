package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural PCM martial-arts sound synthesizer.
 * Pre-generates crisp sound buffers in memory so playback has ultra-low latency
 * and requires zero external audio files.
 */
class SoundEngine {

    enum class Sfx {
        WHOOSH_LIGHT,
        WHOOSH_HEAVY,
        HIT_LIGHT,
        HIT_HEAVY,
        HIT_HEAD,
        BLADE_CLASH,
        BLOCK,
        ROLL,
        SHADOW_DASH,
        ROUND_GONG,
        KO_BOOM,
        VICTORY_CHIME,
        DEFEAT_CHORD,
        COIN_PICKUP,
        LADDOO_EAT,
        JUMP,
        LEVEL_CLEAR
    }

    @Volatile
    var enabled: Boolean = true

    private val sampleRate = 22050
    private val buffers = HashMap<Sfx, ShortArray>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val activeTracks = mutableListOf<AudioTrack>()

    init {
        scope.launch {
            runCatching {
                buffers[Sfx.WHOOSH_LIGHT] = synthWhoosh(durationMs = 150, startHz = 280f, endHz = 950f, gain = 0.28f)
                buffers[Sfx.WHOOSH_HEAVY] = synthWhoosh(durationMs = 240, startHz = 180f, endHz = 620f, gain = 0.42f)
                buffers[Sfx.HIT_LIGHT] = synthImpact(durationMs = 130, baseHz = 165f, crackGain = 0.35f, bodyGain = 0.65f)
                buffers[Sfx.HIT_HEAVY] = synthImpact(durationMs = 210, baseHz = 98f, crackGain = 0.50f, bodyGain = 0.85f)
                buffers[Sfx.HIT_HEAD] = synthHeadHit()
                buffers[Sfx.BLADE_CLASH] = synthBladeClash()
                buffers[Sfx.BLOCK] = synthBlock()
                buffers[Sfx.ROLL] = synthWhoosh(durationMs = 190, startHz = 140f, endHz = 360f, gain = 0.22f)
                buffers[Sfx.SHADOW_DASH] = synthShadowDash()
                buffers[Sfx.ROUND_GONG] = synthGong(durationMs = 1100, rootHz = 118f, gain = 0.55f)
                buffers[Sfx.KO_BOOM] = synthKoBoom()
                buffers[Sfx.VICTORY_CHIME] = synthChord(freqs = floatArrayOf(293.66f, 440f, 587.33f), durationMs = 1100)
                buffers[Sfx.DEFEAT_CHORD] = synthChord(freqs = floatArrayOf(196f, 233.08f, 293.66f), durationMs = 1100)
                buffers[Sfx.COIN_PICKUP] = synthChord(freqs = floatArrayOf(987.77f, 1318.51f), durationMs = 160)
                buffers[Sfx.LADDOO_EAT] = synthChord(freqs = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f), durationMs = 340)
                buffers[Sfx.JUMP] = synthWhoosh(durationMs = 120, startHz = 320f, endHz = 780f, gain = 0.22f)
                buffers[Sfx.LEVEL_CLEAR] = synthChord(freqs = floatArrayOf(392.0f, 493.88f, 587.33f, 783.99f), durationMs = 1250)
            }
        }
    }

    fun play(sfx: Sfx, volume: Float = 1f) {
        if (!enabled) return
        val pcm = buffers[sfx] ?: return
        scope.launch {
            runCatching {
                val byteCount = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteCount)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                val clamped = volume.coerceIn(0.05f, 1f)
                track.setVolume(clamped)
                synchronized(activeTracks) {
                    if (activeTracks.size >= 8) {
                        val oldest = activeTracks.removeAt(0)
                        runCatching { oldest.release() }
                    }
                    activeTracks.add(track)
                }
                track.play()
                val durationMs = (pcm.size * 1000L) / sampleRate + 60L
                kotlinx.coroutines.delay(durationMs)
                synchronized(activeTracks) {
                    activeTracks.remove(track)
                }
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }
    }

    fun release() {
        synchronized(activeTracks) {
            activeTracks.forEach { runCatching { it.release() } }
            activeTracks.clear()
        }
        scope.cancel()
    }

    private fun synthWhoosh(durationMs: Int, startHz: Float, endHz: Float, gain: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var lp = 0f
        var hp = 0f
        var prev = 0f
        val rng = Random(42)
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val env = sin(t * PI).toFloat() * (1f - t * 0.25f)
            val noise = rng.nextFloat() * 2f - 1f
            val cutoff = startHz + (endHz - startHz) * t
            val alpha = (2.0 * PI * cutoff / sampleRate).toFloat().coerceIn(0.02f, 0.7f)
            lp += alpha * (noise - lp)
            hp = 0.85f * (hp + lp - prev)
            prev = lp
            val sample = (hp * env * gain * 1.8f).coerceIn(-1f, 1f)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthImpact(durationMs: Int, baseHz: Float, crackGain: Float, bodyGain: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        val rng = Random(99)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val progress = i.toFloat() / count
            val freq = baseHz * (1f + 1.8f * exp(-t * 42f))
            phase += 2.0 * PI * freq / sampleRate
            val body = sin(phase).toFloat() * exp(-t * 24f) * bodyGain
            val crack = (rng.nextFloat() * 2f - 1f) * exp(-t * 75f) * crackGain
            val fadeOut = min(1f, (1f - progress) * 8f)
            val sample = ((body + crack) * fadeOut).coerceIn(-1f, 1f)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthHeadHit(): ShortArray {
        val count = (sampleRate * 240) / 1000
        val out = ShortArray(count)
        var p1 = 0.0
        val rng = Random(7)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val freq = 140f + 320f * exp(-t * 36f)
            p1 += 2.0 * PI * freq / sampleRate
            val thump = sin(p1).toFloat() * exp(-t * 18f) * 0.7f
            val ring = sin(2.0 * PI * 1420.0 * t).toFloat() * exp(-t * 20f) * 0.35f
            val snap = (rng.nextFloat() * 2f - 1f) * exp(-t * 65f) * 0.48f
            val sample = (thump + ring + snap).coerceIn(-1f, 1f)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthBladeClash(): ShortArray {
        val count = (sampleRate * 320) / 1000
        val out = ShortArray(count)
        val rng = Random(13)
        val partials = floatArrayOf(1480f, 2290f, 3410f, 4780f)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            var ring = 0f
            for (idx in partials.indices) {
                val f = partials[idx]
                ring += sin(2.0 * PI * f * t).toFloat() * exp(-t * (10f + idx * 5f)) * 0.22f
            }
            val spark = (rng.nextFloat() * 2f - 1f) * exp(-t * 85f) * 0.45f
            val sample = (ring + spark).coerceIn(-1f, 1f)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthBlock(): ShortArray {
        val count = (sampleRate * 140) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val tone = sin(2.0 * PI * 280.0 * t).toFloat() * exp(-t * 28f) * 0.5f +
                sin(2.0 * PI * 710.0 * t).toFloat() * exp(-t * 36f) * 0.28f
            val sample = tone.coerceIn(-1f, 1f)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthShadowDash(): ShortArray {
        val count = (sampleRate * 360) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        val rng = Random(101)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val p = i.toFloat() / count
            val f = 110f + 520f * p * (1f - p * 0.4f)
            phase += 2.0 * PI * f / sampleRate
            val sub = sin(phase).toFloat() * sin(p * PI).toFloat() * 0.55f
            val wind = (rng.nextFloat() * 2f - 1f) * sin(p * PI).toFloat() * 0.28f
            val sample = (sub + wind).coerceIn(-1f, 1f)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthGong(durationMs: Int, rootHz: Float, gain: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val ratios = floatArrayOf(1f, 1.51f, 2.09f, 2.94f, 4.12f)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val attack = min(1f, t / 0.015f)
            var sum = 0f
            for (idx in ratios.indices) {
                val wobble = 1f + 0.008f * sin(2.0 * PI * (3.5 + idx) * t).toFloat()
                val amp = exp(-t * (2.2f + idx * 0.9f)) / (idx + 1f)
                sum += sin(2.0 * PI * rootHz * ratios[idx] * wobble * t).toFloat() * amp
            }
            val sample = (sum * attack * gain * 1.15f).coerceIn(-1f, 1f)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthKoBoom(): ShortArray {
        val count = (sampleRate * 850) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        val rng = Random(2026)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val f = 46f + 130f * exp(-t * 14f)
            phase += 2.0 * PI * f / sampleRate
            val bass = sin(phase).toFloat() * exp(-t * 3.8f) * 0.85f
            val rumble = (rng.nextFloat() * 2f - 1f) * exp(-t * 7f) * 0.25f
            val gong = sin(2.0 * PI * 148.0 * t).toFloat() * exp(-t * 3.2f) * 0.22f
            val raw = bass + rumble + gong
            val soft = raw / (1f + abs(raw) * 0.35f)
            out[i] = (soft.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthChord(freqs: FloatArray, durationMs: Int): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = min(1f, t / 0.02f) * exp(-t * 2.6f)
            var sum = 0f
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t).toFloat() / freqs.size
            }
            val sample = (sum * env * 0.65f).coerceIn(-1f, 1f)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
}
