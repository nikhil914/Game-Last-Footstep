package com.lastfootstep.data

/** Small key-value store: SharedPreferences, NSUserDefaults, java.util.prefs or localStorage. */
expect fun storeGet(key: String): String?

expect fun storePut(key: String, value: String)

/** Registers a sound under [id]. [wav] is a mono 16-bit PCM WAV file. */
expect fun soundLoad(id: String, wav: ByteArray)

/** Plays a sound registered with [soundLoad]. Unknown ids are ignored. */
expect fun soundPlay(id: String, volume: Float)

/** Local calendar date as (year, month 1-12, day 1-31). */
expect fun today(): Triple<Int, Int, Int>
