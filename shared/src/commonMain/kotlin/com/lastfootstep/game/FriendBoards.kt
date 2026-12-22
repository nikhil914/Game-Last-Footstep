package com.lastfootstep.game

import kotlin.random.Random

/** A board to pass to a friend, with the sender's result to beat. */
data class FriendBoard(val seed: Int, val undos: Int, val hints: Int)

/**
 * Friend boards work offline: a 7-character code holds the board's seed and the sender's result,
 * and both phones build the same board from the seed.
 */
object FriendBoards {
    const val SEEDS = 1 shl 20
    const val LENGTH = 7
    private const val MAX_UNDOS = 63
    private const val MAX_HINTS = 3

    // No I, L, O or U, so a code read out loud or typed by hand is hard to get wrong.
    private const val ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"

    fun level(seed: Int): Level {
        val rnd = Random(seed * 15_485_863L + 101)
        val base = Boards.Spec(5 + rnd.nextInt(2), 6 + rnd.nextInt(2), 8)
        val spec = when (seed % 5) {
            0 -> base.copy(numbers = 3)
            1 -> base.copy(oneWay = 5)
            2 -> base.copy(ice = 6)
            3 -> base.copy(doubles = 2, numbers = 3)
            else -> base.copy(numbers = 2, oneWay = 2, ice = 2)
        }
        return Boards.pick(spec, effort = 400, candidates = 60, rnd = rnd, number = 1, name = "Friend's table")
    }

    fun encode(b: FriendBoard): String {
        var bits = b.seed.toLong()
        bits = bits shl 6 or b.undos.coerceIn(0, MAX_UNDOS).toLong()
        bits = bits shl 2 or b.hints.coerceIn(0, MAX_HINTS).toLong()
        bits = bits shl 7 or check(bits)
        val chars = CharArray(LENGTH) { ALPHABET[(bits shr (5 * (LENGTH - 1 - it)) and 31).toInt()] }.concatToString()
        return chars.take(3) + "-" + chars.drop(3)
    }

    /** Null when the text isn't a code or has a typo. */
    fun decode(text: String): FriendBoard? {
        val clean = normalize(text)
        if (clean.length != LENGTH) return null
        var bits = 0L
        for (c in clean) bits = bits shl 5 or ALPHABET.indexOf(c).toLong()
        val body = bits shr 7
        if (check(body) != bits and 127) return null
        return FriendBoard((body shr 8).toInt(), (body shr 2 and 63).toInt(), (body and 3).toInt())
    }

    /** The code inside a pasted message, or whatever was typed so far. */
    fun find(text: String): String {
        val pasted = Regex("[0-9A-Z]{3}-[0-9A-Z]{4}(?![0-9A-Z])").findAll(text.uppercase()).map { it.value }.firstOrNull { decode(it) != null }
        return normalize(pasted ?: text).take(LENGTH)
    }

    fun normalize(text: String): String = text.uppercase()
        .map { if (it == 'O') '0' else if (it == 'I' || it == 'L') '1' else it }
        .filter { it in ALPHABET }.joinToString("")

    private fun check(body: Long): Long = (body * 2_654_435_761L xor (body shr 11)) % 127

    fun shareText(b: FriendBoard): String = buildString {
        append("I set you a table in Last Footstep. ")
        append(if (b.undos == 0 && b.hints == 0) "I cleared it with no undos and no hints." else "I took ${result(b)}.")
        append(" Can you beat that?\nCode: ").append(encode(b))
        append("\nIn the game: Specials, then Friend's table.")
    }

    fun result(b: FriendBoard): String {
        val undos = if (b.undos >= MAX_UNDOS) "$MAX_UNDOS+" else b.undos.toString()
        val hints = if (b.hints >= MAX_HINTS) "$MAX_HINTS+" else b.hints.toString()
        return "$undos undo${if (b.undos == 1) "" else "s"} and $hints hint${if (b.hints == 1) "" else "s"}"
    }

    /** Fewer hints wins; with equal hints, fewer undos. */
    fun beats(attempt: Attempt, b: FriendBoard): Boolean =
        compareValuesBy(attempt.hints to attempt.undos, b.hints to b.undos, { it.first }, { it.second }) < 0

    fun ties(attempt: Attempt, b: FriendBoard): Boolean = attempt.hints == b.hints && attempt.undos == b.undos
}
