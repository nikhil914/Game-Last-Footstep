package com.lastfootstep.data

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSUserDefaults
import platform.Foundation.create

actual fun storeGet(key: String): String? = NSUserDefaults.standardUserDefaults.stringForKey(key)

actual fun storePut(key: String, value: String) {
    NSUserDefaults.standardUserDefaults.setObject(value, forKey = key)
}

private val players = HashMap<String, AVAudioPlayer>()
private var sessionReady = false

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun ByteArray.toNSData(): NSData = usePinned {
    NSData.create(bytes = it.addressOf(0), length = size.toULong())
}

@OptIn(ExperimentalForeignApi::class)
actual fun soundLoad(id: String, wav: ByteArray) {
    if (id in players) return
    if (!sessionReady) {
        sessionReady = true
        try {
            AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryAmbient, null)
            AVAudioSession.sharedInstance().setActive(true, null)
        } catch (_: Throwable) {
        }
    }
    val player = AVAudioPlayer(data = wav.toNSData(), error = null)
    player.prepareToPlay()
    players[id] = player
}

actual fun soundPlay(id: String, volume: Float) {
    val p = players[id] ?: return
    p.volume = volume
    p.currentTime = 0.0
    p.play()
}

actual fun today(): Triple<Int, Int, Int> {
    val c = NSCalendar.currentCalendar.components(
        NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay,
        fromDate = NSDate(),
    )
    return Triple(c.year.toInt(), c.month.toInt(), c.day.toInt())
}
