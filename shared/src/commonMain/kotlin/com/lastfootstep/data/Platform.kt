package com.lastfootstep.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Small key-value store: SharedPreferences, NSUserDefaults, java.util.prefs or localStorage. */
expect fun storeGet(key: String): String?

expect fun storePut(key: String, value: String)

/** Registers a sound under [id]. [wav] is a mono 16-bit PCM WAV file. */
expect fun soundLoad(id: String, wav: ByteArray)

/** Plays a sound registered with [soundLoad]. Unknown ids are ignored. */
expect fun soundPlay(id: String, volume: Float)

/** Local calendar date as (year, month 1-12, day 1-31). */
expect fun today(): Triple<Int, Int, Int>

/**
 * Optional actions the app shell provides (Play In-App Review and Updates, the system share sheet).
 * Left null where the platform has none; callers fall back or do nothing.
 */
object PlatformHooks {
    var requestReview: (() -> Unit)? = null

    /** Opens a share sheet for [text]. Returns false if nothing could be shown. */
    var shareText: ((String) -> Boolean)? = null

    /** True when a Play update has finished downloading and only needs a restart to install. */
    var updateReady by mutableStateOf(false)

    /** Called after progress is saved, so a home screen widget can redraw. */
    var progressSaved: (() -> Unit)? = null

    /** Asks the launcher to add the daily widget. Null where the launcher can't. */
    var pinWidget: (() -> Unit)? = null

    /** Restarts the app into the downloaded update. */
    var installUpdate: (() -> Unit)? = null
}
