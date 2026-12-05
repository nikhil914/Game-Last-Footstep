package com.lastfootstep.data

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.File
import java.util.Calendar

private var prefs: SharedPreferences? = null
private var cacheDir: File? = null
private var pool: SoundPool? = null
private val soundIds = HashMap<String, Int>()

/** Call from the Activity before showing the UI. */
fun initPlatform(context: Context) {
    val app = context.applicationContext
    prefs = app.getSharedPreferences("last_footstep", Context.MODE_PRIVATE)
    cacheDir = app.cacheDir
    if (pool == null) {
        pool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .build()
    }
}

actual fun storeGet(key: String): String? = prefs?.getString(key, null)

actual fun storePut(key: String, value: String) {
    prefs?.edit()?.putString(key, value)?.apply()
}

actual fun soundLoad(id: String, wav: ByteArray) {
    val p = pool ?: return
    val dir = cacheDir ?: return
    if (id in soundIds) return
    try {
        val f = File(dir, "sfx_$id.wav")
        f.writeBytes(wav)
        soundIds[id] = p.load(f.absolutePath, 1)
    } catch (_: Exception) {
    }
}

actual fun soundPlay(id: String, volume: Float) {
    val p = pool ?: return
    val s = soundIds[id] ?: return
    p.play(s, volume, volume, 1, 0, 1f)
}

actual fun today(): Triple<Int, Int, Int> {
    val c = Calendar.getInstance()
    return Triple(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
}
