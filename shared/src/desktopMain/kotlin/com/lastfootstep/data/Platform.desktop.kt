package com.lastfootstep.data

import java.time.LocalDate
import java.util.prefs.Preferences
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

private val prefs: Preferences? = try {
    Preferences.userRoot().node("lastfootstep")
} catch (_: Throwable) {
    null
}

actual fun storeGet(key: String): String? = try {
    prefs?.get(key, null)
} catch (_: Throwable) {
    null
}

actual fun storePut(key: String, value: String) {
    try {
        prefs?.put(key, value)
        prefs?.flush()
    } catch (_: Throwable) {
    }
}

private val clips = HashMap<String, Clip>()
private val pending = HashMap<String, ByteArray>()

actual fun soundLoad(id: String, wav: ByteArray) {
    pending[id] = wav
}

private fun clip(id: String): Clip? {
    clips[id]?.let { return it }
    val wav = pending[id] ?: return null
    return try {
        val format = AudioFormat(22050f, 16, 1, true, false)
        val c = AudioSystem.getClip()
        c.open(format, wav, 44, wav.size - 44)
        clips[id] = c
        c
    } catch (_: Throwable) {
        pending.remove(id)
        null
    }
}

actual fun soundPlay(id: String, volume: Float) {
    val c = clip(id) ?: return
    try {
        c.stop()
        c.framePosition = 0
        c.start()
    } catch (_: Throwable) {
    }
}

actual fun today(): Triple<Int, Int, Int> {
    val d = LocalDate.now()
    return Triple(d.year, d.monthValue, d.dayOfMonth)
}
