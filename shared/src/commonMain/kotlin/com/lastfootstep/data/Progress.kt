package com.lastfootstep.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lastfootstep.game.Attempt
import com.lastfootstep.game.Game
import com.lastfootstep.game.HintCodes
import com.lastfootstep.game.Level
import com.lastfootstep.game.Levels
import com.lastfootstep.game.Specials
import com.lastfootstep.game.Unlocks

/**
 * Everything the player keeps between sessions. Compose state, so screens update when it changes.
 * Stored as a few plain strings (no serialization library needed).
 */
class Progress private constructor() {
    /** Best stars per level, 0 = not cleared. */
    val stars = mutableStateListOf<Int>()

    /** Best stars per special plate (see [com.lastfootstep.game.Specials]). */
    val specialStars = mutableStateListOf<Int>()
    var wallet by mutableIntStateOf(START_HINTS)
    var lastLevel by mutableIntStateOf(0)
    val tips = mutableStateListOf<String>()

    // settings
    var sound by mutableStateOf(true)
    var haptics by mutableStateOf(true)
    var reduceMotion by mutableStateOf(false)
    var showMoves by mutableStateOf(false)
    var strandWarning by mutableStateOf(false)
    var highContrast by mutableStateOf(false)
    var leftHanded by mutableStateOf(false)

    // daily plate
    var dailyLastDay by mutableIntStateOf(-1)
    var dailyStreak by mutableIntStateOf(0)
    var dailyBest by mutableIntStateOf(0)
    var dailyFreezeWeek by mutableIntStateOf(-1)

    /** Best stars per daily plate played, by day number (today's and the archive). */
    val dailyStars = mutableStateMapOf<Int, Int>()

    /** Next "More plates" level (0-based); everything before it is cleared. */
    var endlessNext by mutableIntStateOf(0)

    /** Best stars per "More plates" level cleared, in order. */
    val endlessStars = mutableStateListOf<Int>()

    /** Levels cleared at least once without a hint, undo or restart. */
    val cleanRuns = mutableStateListOf<Int>()

    /** Walks left unfinished, oldest first, one per board. */
    private val walks = LinkedHashMap<String, SavedWalk>()

    // cosmetics
    var hat by mutableIntStateOf(0)
    var plates by mutableIntStateOf(0)

    val totalStars: Int get() = stars.sum()

    /** Stars from every mode; these unlock hats and plate sets. */
    val rewardStars: Int get() = totalStars + specialStars.sum() + endlessStars.sum()
    val unlocked: List<Boolean> get() = Unlocks.unlocked(stars)
    val firstLaunch: Boolean get() = stars.all { it == 0 } && "started" !in tips

    fun seen(tip: String) = tip in tips

    fun markSeen(tip: String) {
        if (tip !in tips) {
            tips += tip
            save()
        }
    }

    fun recordEndless(index: Int, earned: Int) {
        while (endlessStars.size <= index) endlessStars += 0
        if (earned > endlessStars[index]) endlessStars[index] = earned
        if (index + 1 > endlessNext) endlessNext = index + 1
        save()
    }

    fun recordClean(level: Int) {
        if (level !in cleanRuns) {
            cleanRuns += level
            save()
        }
    }

    /** Keeps an unfinished walk for [board], or forgets it when [walk] is null or has nothing [SavedWalk.worthKeeping]. */
    fun saveWalk(board: String, walk: SavedWalk?) {
        val had = walks.remove(board) != null
        if (walk != null && walk.worthKeeping) {
            walks[board] = walk
            if (walks.size > MAX_WALKS) walks.remove(walks.keys.first())
        } else if (!had) {
            return
        }
        storePut("lf.walks", walks.entries.joinToString(";") { "${it.key}=${it.value.encode()}" })
    }

    /** The walk left on [board], if it still fits [level] (an update may have changed the board). */
    fun walkOn(board: String, level: Level): SavedWalk? =
        walks[board]?.takeIf { it.boardHash == level.rows.hashCode() && Game.replay(level, it.path) != null }

    /** Records a clear; returns hints added (first 3-star clear of a level gives one, if the wallet has room). */
    fun recordClear(level: Int, earned: Int): Int {
        val before = stars[level]
        if (earned > before) stars[level] = earned
        return addHints(if (earned == 3 && before < 3) 1 else 0)
    }

    /**
     * Earned hints fill the wallet up to [MAX_HINTS]; a bigger wallet from a code is never cut. Spending is n < 0.
     * Returns the change to the wallet.
     */
    fun addHints(n: Int): Int {
        val before = wallet
        wallet = if (n >= 0) earned(n) else (wallet + n).coerceAtLeast(0)
        save()
        return wallet - before
    }

    /** Counts [day]'s plate towards the streak; returns false when that day already counted. */
    fun recordDaily(day: Int): Boolean {
        val next = Streak(dailyLastDay, dailyStreak, dailyBest, dailyFreezeWeek).cleared(day) ?: return false
        dailyLastDay = next.lastDay
        dailyStreak = next.count
        dailyBest = next.best
        dailyFreezeWeek = next.freezeWeek
        save()
        return true
    }

    private fun earned(n: Int) = maxOf(wallet, (wallet + n).coerceAtMost(MAX_HINTS))

    /** Codes redeemed on this install, by index in [HintCodes]. */
    val redeemedCodes = mutableStateListOf<Int>()

    enum class Redeem { Added, AlreadyUsed, Unknown }

    fun redeem(input: String): Redeem {
        val i = HintCodes.indexOf(input) ?: return Redeem.Unknown
        if (i in redeemedCodes) return Redeem.AlreadyUsed
        redeemedCodes += i
        wallet += HintCodes.HINTS
        save()
        return Redeem.Added
    }

    fun edit(block: Progress.() -> Unit) {
        block()
        save()
    }

    fun resetAll() {
        for (i in stars.indices) stars[i] = 0
        for (i in specialStars.indices) specialStars[i] = 0
        wallet = START_HINTS
        lastLevel = 0
        tips.clear()
        dailyLastDay = -1
        dailyStreak = 0
        dailyBest = 0
        dailyStars.clear()
        endlessNext = 0
        endlessStars.clear()
        cleanRuns.clear()
        walks.clear()
        storePut("lf.walks", "")
        hat = 0
        plates = 0
        save()
    }

    fun save() {
        storePut("lf.stars", stars.joinToString(","))
        storePut("lf.wallet", wallet.toString())
        storePut("lf.last", lastLevel.toString())
        storePut("lf.tips", tips.joinToString(","))
        storePut(
            "lf.settings",
            listOf(sound, haptics, reduceMotion, showMoves, strandWarning, highContrast, leftHanded)
                .joinToString("") { if (it) "1" else "0" },
        )
        storePut("lf.daily", "$dailyLastDay,$dailyStreak,$dailyBest,$dailyFreezeWeek")
        storePut("lf.hat", hat.toString())
        storePut("lf.specials", specialStars.joinToString(","))
        storePut("lf.dailies", dailyStars.entries.joinToString(",") { "${it.key}:${it.value}" })
        storePut("lf.endless", endlessNext.toString())
        storePut("lf.codes", redeemedCodes.joinToString(","))
        storePut("lf.endlessStars", endlessStars.joinToString(""))
        storePut("lf.clean", cleanRuns.joinToString(","))
        storePut("lf.plates", plates.toString())
        PlatformHooks.progressSaved?.invoke()
    }

    companion object {
        const val START_HINTS = 3
        const val MAX_HINTS = 9
        private const val MAX_WALKS = 8

        fun load(): Progress = Progress().apply {
            val saved = storeGet("lf.stars")?.split(",")?.map { it.toIntOrNull() ?: 0 } ?: emptyList()
            stars.addAll(List(Levels.all.size) { saved.getOrElse(it) { 0 }.coerceIn(0, 3) })
            val savedSpecials = storeGet("lf.specials")?.split(",")?.map { it.toIntOrNull() ?: 0 } ?: emptyList()
            specialStars.addAll(List(Specials.all.size) { savedSpecials.getOrElse(it) { 0 }.coerceIn(0, 3) })
            wallet = storeGet("lf.wallet")?.toIntOrNull() ?: START_HINTS
            lastLevel = (storeGet("lf.last")?.toIntOrNull() ?: 0).coerceIn(0, Levels.all.lastIndex)
            storeGet("lf.tips")?.split(",")?.filter { it.isNotBlank() }?.let { tips.addAll(it) }
            storeGet("lf.settings")?.let { s ->
                fun flag(i: Int, default: Boolean) = s.getOrNull(i)?.let { it == '1' } ?: default
                sound = flag(0, true)
                haptics = flag(1, true)
                reduceMotion = flag(2, false)
                showMoves = flag(3, false)
                strandWarning = flag(4, false)
                highContrast = flag(5, false)
                leftHanded = flag(6, false)
            }
            storeGet("lf.daily")?.split(",")?.map { it.toIntOrNull() }?.let { d ->
                dailyLastDay = d.getOrNull(0) ?: -1
                dailyStreak = d.getOrNull(1) ?: 0
                dailyBest = d.getOrNull(2) ?: 0
                dailyFreezeWeek = d.getOrNull(3) ?: -1
            }
            storeGet("lf.dailies")?.split(",")?.forEach { e ->
                val (day, s) = e.split(":").map { it.toIntOrNull() }.let { it.getOrNull(0) to it.getOrNull(1) }
                if (day != null && s != null) dailyStars[day] = s.coerceIn(1, 3)
            }
            endlessNext = (storeGet("lf.endless")?.toIntOrNull() ?: 0).coerceAtLeast(0)
            hat = storeGet("lf.hat")?.toIntOrNull() ?: 0
            storeGet("lf.codes")?.split(",")?.mapNotNull { it.toIntOrNull() }?.let { redeemedCodes.addAll(it.distinct()) }
            storeGet("lf.endlessStars")?.forEach { c -> endlessStars += (c - '0').coerceIn(0, 3) }
            storeGet("lf.clean")?.split(",")?.mapNotNull { it.toIntOrNull() }?.let { cleanRuns.addAll(it.distinct()) }
            plates = storeGet("lf.plates")?.toIntOrNull() ?: 0
            storeGet("lf.walks")?.split(";")?.forEach { e ->
                val walk = SavedWalk.decode(e.substringAfter('=', ""))
                if (walk != null) walks[e.substringBefore('=')] = walk
            }
            Sfx.enabled = sound
        }
    }
}

/**
 * An unfinished walk as stored between sessions. [boardHash] ties it to the exact board it was made on.
 * [hintRoute] and [hintGlow] are the hint last paid for.
 */
data class SavedWalk(
    val boardHash: Int,
    val path: List<Int>,
    val attempt: Attempt,
    val fails: Int,
    val hintRoute: List<Int> = emptyList(),
    val hintGlow: Set<Int> = emptySet(),
) {
    /** Back at the start there is nothing to carry on with, unless a hint was used: that still counts for the stars. */
    val worthKeeping: Boolean get() = path.size > 1 || attempt.hints > 0

    fun encode(): String = listOf(
        listOf(boardHash, attempt.hints, attempt.undos, attempt.restarts, attempt.full, fails),
        path,
        hintRoute,
        hintGlow,
    ).joinToString("|") { it.joinToString(",") }

    companion object {
        fun decode(text: String): SavedWalk? {
            // Walks saved before 0.9.1 have no hint parts.
            val parts = text.split("|").takeIf { it.size == 2 || it.size == 4 } ?: return null
            val lists = parts.map { part ->
                if (part.isEmpty()) emptyList() else part.split(",").map { it.toIntOrNull() ?: return null }
            }
            val n = lists[0]
            if (n.size != 6) return null
            return SavedWalk(
                n[0], lists[1], Attempt(hints = n[1], undos = n[2], restarts = n[3], full = n[4]), n[5],
                hintRoute = lists.getOrElse(2) { emptyList() },
                hintGlow = lists.getOrElse(3) { emptyList() }.toSet(),
            )
        }
    }
}
