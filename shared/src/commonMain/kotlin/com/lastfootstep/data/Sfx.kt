package com.lastfootstep.data

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Sound effects, synthesised at start-up (no audio files, nothing to license).
 * Bites climb a major pentatonic scale, so clearing a level plays a little tune.
 */
object Sfx {
    private const val RATE = 22050
    private var loaded = false
    var enabled = true
    var volume = 0.8f

    /** C major pentatonic over two octaves, from C5. */
    private val scale = floatArrayOf(523.25f, 587.33f, 659.25f, 783.99f, 880f, 1046.5f, 1174.66f, 1318.51f, 1567.98f, 1760f)

    fun load() {
        if (loaded) return
        loaded = true
        scale.forEachIndexed { i, f -> soundLoad("chomp$i", wav(chomp(f))) }
        soundLoad("drop", wav(glide(190f, 120f, 0.12f, 0.35f)))
        soundLoad("bonk", wav(square(150f, 0.11f, 0.35f)))
        soundLoad("undo", wav(glide(420f, 640f, 0.09f, 0.35f)))
        soundLoad("hint", wav(notes(listOf(880f, 1318.5f), 0.11f, 0.4f)))
        soundLoad("fail", wav(notes(listOf(392f, 329.6f), 0.14f, 0.4f)))
        soundLoad("win", wav(notes(listOf(523.25f, 659.25f, 783.99f, 1046.5f), 0.09f, 0.45f, tail = 0.35f)))
        soundLoad("star1", wav(bell(659.25f)))
        soundLoad("star2", wav(bell(783.99f)))
        soundLoad("star3", wav(bell(1046.5f)))
        soundLoad("unlock", wav(glide(600f, 980f, 0.07f, 0.4f)))
        soundLoad("tap", wav(glide(1100f, 900f, 0.02f, 0.25f)))
    }

    private fun play(id: String, gain: Float = 1f) {
        if (!enabled) return
        load()
        soundPlay(id, (volume * gain).coerceIn(0f, 1f))
    }

    fun chomp(step: Int) = play("chomp${step.mod(scale.size)}")
    fun drop() = play("drop", 0.5f)
    fun bonk() = play("bonk")
    fun undo() = play("undo", 0.7f)
    fun hint() = play("hint")
    fun fail() = play("fail")
    fun win() = play("win")
    fun star(n: Int) = play("star${n.coerceIn(1, 3)}")
    fun unlock() = play("unlock")
    fun tap() = play("tap", 0.5f)

    // --- synthesis -------------------------------------------------------------------------

    private fun samples(seconds: Float) = FloatArray((seconds * RATE).toInt())

    private fun chomp(f: Float): FloatArray {
        val out = samples(0.11f)
        val rnd = Random(f.toInt())
        var phase = 0.0
        for (i in out.indices) {
            val t = i.toFloat() / RATE
            val freq = f * (1f - 0.18f * t / 0.11f)
            phase += 2 * PI * freq / RATE
            val env = (t / 0.004f).coerceAtMost(1f) * exp(-t * 28f)
            val crunch = if (t < 0.012f) (rnd.nextFloat() * 2f - 1f) * (1f - t / 0.012f) * 0.35f else 0f
            out[i] = (sin(phase).toFloat() * 0.6f + sin(2 * phase).toFloat() * 0.15f) * env + crunch
        }
        return out
    }

    private fun glide(from: Float, to: Float, seconds: Float, amp: Float): FloatArray {
        val out = samples(seconds)
        var phase = 0.0
        for (i in out.indices) {
            val t = i.toFloat() / out.size
            phase += 2 * PI * (from + (to - from) * t) / RATE
            val env = (t * 30f).coerceAtMost(1f) * (1f - t)
            out[i] = sin(phase).toFloat() * env * amp
        }
        return out
    }

    private fun square(f: Float, seconds: Float, amp: Float): FloatArray {
        val out = samples(seconds)
        for (i in out.indices) {
            val t = i.toFloat() / RATE
            val s = if (sin(2 * PI * f * t) >= 0) 1f else -1f
            out[i] = s * amp * exp(-t * 30f) * 0.6f
        }
        return out
    }

    private fun bell(f: Float): FloatArray {
        val out = samples(0.45f)
        for (i in out.indices) {
            val t = i.toFloat() / RATE
            val env = (t / 0.003f).coerceAtMost(1f) * exp(-t * 7f)
            out[i] = (sin(2 * PI * f * t).toFloat() * 0.5f + sin(2 * PI * f * 2.01 * t).toFloat() * 0.15f) * env * 0.6f
        }
        return out
    }

    private fun notes(freqs: List<Float>, each: Float, amp: Float, tail: Float = 0.1f): FloatArray {
        val out = samples(each * freqs.size + tail)
        freqs.forEachIndexed { n, f ->
            val start = (n * each * RATE).toInt()
            for (i in start until out.size) {
                val t = (i - start).toFloat() / RATE
                val env = (t / 0.004f).coerceAtMost(1f) * exp(-t * 9f)
                out[i] += sin(2 * PI * f * t).toFloat() * env * amp
            }
        }
        return out
    }

    /** Mono 16-bit little-endian PCM WAV. */
    private fun wav(data: FloatArray): ByteArray {
        val bytes = ByteArray(44 + data.size * 2)
        fun put32(at: Int, v: Int) {
            for (k in 0 until 4) bytes[at + k] = (v shr (8 * k)).toByte()
        }
        fun put16(at: Int, v: Int) {
            bytes[at] = v.toByte()
            bytes[at + 1] = (v shr 8).toByte()
        }
        "RIFF".encodeToByteArray().copyInto(bytes, 0)
        put32(4, 36 + data.size * 2)
        "WAVEfmt ".encodeToByteArray().copyInto(bytes, 8)
        put32(16, 16)
        put16(20, 1)
        put16(22, 1)
        put32(24, RATE)
        put32(28, RATE * 2)
        put16(32, 2)
        put16(34, 16)
        "data".encodeToByteArray().copyInto(bytes, 36)
        put32(40, data.size * 2)
        data.forEachIndexed { i, s ->
            val v = (s.coerceIn(-1f, 1f) * 32000).toInt()
            put16(44 + i * 2, v)
        }
        return bytes
    }
}
