package com.lastfootstep.data

import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

private fun lsGet(key: String): String? = js("{ try { return window.localStorage.getItem(key); } catch (e) { return null; } }")

private fun lsSet(key: String, value: String): Unit = js("{ try { window.localStorage.setItem(key, value); } catch (e) {} }")

private fun playUrl(url: String, volume: Double): Unit =
    js("{ try { const a = new Audio(url); a.volume = volume; a.play().catch(() => {}); } catch (e) {} }")

private fun jsYear(): Int = js("new Date().getFullYear()")

private fun jsMonth(): Int = js("new Date().getMonth() + 1")

private fun jsDay(): Int = js("new Date().getDate()")

actual fun storeGet(key: String): String? = lsGet(key)

actual fun storePut(key: String, value: String) = lsSet(key, value)

private val urls = HashMap<String, String>()

@OptIn(ExperimentalEncodingApi::class)
actual fun soundLoad(id: String, wav: ByteArray) {
    if (id in urls) return
    urls[id] = "data:audio/wav;base64," + Base64.encode(wav)
}

actual fun soundPlay(id: String, volume: Float) {
    val url = urls[id] ?: return
    playUrl(url, volume.toDouble())
}

actual fun today(): Triple<Int, Int, Int> = Triple(jsYear(), jsMonth(), jsDay())
