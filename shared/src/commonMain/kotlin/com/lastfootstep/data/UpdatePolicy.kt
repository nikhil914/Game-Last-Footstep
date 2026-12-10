package com.lastfootstep.data

/**
 * Decides how to offer a Play update. Kept free of Play classes so it can be unit tested.
 *
 * Normal updates download in the background (flexible) and the game asks for a restart once they are ready.
 * Only a release published with in-app update priority [CRITICAL_PRIORITY] or higher blocks the game (immediate).
 * If the player says "not now" to a version, it is offered again after [ASK_AGAIN_DAYS] days or when a newer version appears.
 */
object UpdatePolicy {
    enum class Flow { None, Flexible, Immediate }

    const val CRITICAL_PRIORITY = 4
    const val ASK_AGAIN_DAYS = 3

    private const val DECLINED_KEY = "lf.update.declined"

    data class Declined(val versionCode: Int, val day: Int)

    fun choose(
        available: Boolean,
        versionCode: Int,
        priority: Int,
        flexibleAllowed: Boolean,
        immediateAllowed: Boolean,
        declined: Declined?,
        today: Int,
    ): Flow {
        if (!available) return Flow.None
        if (immediateAllowed && priority >= CRITICAL_PRIORITY) return Flow.Immediate
        if (!flexibleAllowed) return Flow.None
        if (declined != null && declined.versionCode >= versionCode && today - declined.day < ASK_AGAIN_DAYS) return Flow.None
        return Flow.Flexible
    }

    fun encode(d: Declined): String = "${d.versionCode}:${d.day}"

    fun decode(s: String?): Declined? {
        val parts = s?.split(':') ?: return null
        if (parts.size != 2) return null
        val code = parts[0].toIntOrNull() ?: return null
        val day = parts[1].toIntOrNull() ?: return null
        return Declined(code, day)
    }

    fun loadDeclined(): Declined? = decode(storeGet(DECLINED_KEY))

    fun saveDeclined(d: Declined) = storePut(DECLINED_KEY, encode(d))
}
