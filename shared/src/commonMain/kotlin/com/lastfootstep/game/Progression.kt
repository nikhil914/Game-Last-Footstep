package com.lastfootstep.game

/** What the player leaned on while clearing a level. Used for the star rating. */
data class Attempt(val hints: Int = 0, val undos: Int = 0, val restarts: Int = 0)

/**
 * Star rules, shown to the player on the win sheet:
 *  1 star: cleared. 2 stars: cleared without a hint.
 *  3 stars: no hint, no restart, and only a few undos (exploring is fine, guessing is not).
 */
object Stars {
    fun undoAllowance(level: Level): Int = maxOf(2, level.size / 4)

    fun of(level: Level, attempt: Attempt): Int = when {
        attempt.hints > 0 -> 1
        attempt.restarts > 0 || attempt.undos > undoAllowance(level) -> 2
        else -> 3
    }
}

/**
 * Which levels can be opened. Cleared levels always open, plus the first [WINDOW] uncleared ones,
 * so a player stuck on one level can still move ahead.
 */
object Unlocks {
    const val WINDOW = 3

    fun unlocked(stars: List<Int>): List<Boolean> {
        var openUncleared = 0
        return stars.map { s ->
            when {
                s > 0 -> true
                openUncleared < WINDOW -> {
                    openUncleared++
                    true
                }
                else -> false
            }
        }
    }
}

/**
 * Length of the longest prefix of the walk that can still be finished,
 * so a stuck player can rewind straight to their last good step.
 */
fun Game.lastGoodLength(): Int {
    for (k in path.size downTo 1) {
        if (Solver.solveFrom(level, path.take(k)) != null) return k
    }
    return 1
}

/** Tiles not walked yet. On a loss these are the plates left behind. */
fun Game.leftBehind(): List<Int> = (0 until level.size).filter { it !in path }

/**
 * Plates that can no longer be eaten from here, found cheaply (no full search):
 * unwalked plates cut off from the player, plus dead ends (one way in, no way out) that aren't the exit.
 * Empty does not prove the level is still solvable; non-empty proves it is not.
 */
fun Game.strandedTiles(): Set<Int> {
    if (status != Status.Playing) return emptySet()
    val walked = path.toSet()
    val out = HashSet<Int>()
    val seen = BooleanArray(level.size)
    val stack = ArrayDeque<Int>()
    stack += current
    seen[current] = true
    while (stack.isNotEmpty()) {
        val v = stack.removeLast()
        for (u in level.neighbors[v]) if (u !in walked && !seen[u]) {
            seen[u] = true
            stack += u
        }
    }
    for (u in 0 until level.size) if (u !in walked && !seen[u]) out += u
    for (u in 0 until level.size) {
        if (u in walked || u == level.exit) continue
        val open = level.neighbors[u].count { it !in walked || it == current }
        if (open <= 1) out += u
    }
    if (level.exit !in walked && !seen[level.exit]) out += level.exit
    return out
}
