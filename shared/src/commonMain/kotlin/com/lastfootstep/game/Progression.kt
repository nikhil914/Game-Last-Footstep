package com.lastfootstep.game

/** What the player leaned on while clearing a level. [full] counts the hints that showed the whole way. */
data class Attempt(val hints: Int = 0, val undos: Int = 0, val restarts: Int = 0, val full: Int = 0) {
    /** Straight through: no hint, no undo, no restart. Worth a badge, never needed for stars. */
    val clean: Boolean get() = hints == 0 && undos == 0 && restarts == 0
}

/**
 * Star rules, shown to the player on the win sheet:
 *  3 stars: no hint. 2 stars: a hint or two on the way. 1 star: a full hint showed the route.
 * Undo and restart are always free, so trying things out never costs a star.
 */
object Stars {
    fun of(attempt: Attempt): Int = when {
        attempt.full > 0 -> 1
        attempt.hints > 0 -> 2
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

/** Plates with food still on them. On a loss these are the ones left behind. */
fun Game.leftBehind(): List<Int> = (0 until level.size).filter { servingsLeft(it) > 0 }

/**
 * Plates that can no longer be eaten from here, found cheaply (no full search):
 * unwalked plates cut off from the player, plus dead ends (one way in, no way out) that aren't the exit.
 * Empty does not prove the level is still solvable; non-empty proves it is not.
 */
fun Game.strandedTiles(): Set<Int> {
    if (status != Status.Playing) return emptySet()
    val left = IntArray(level.size) { servingsLeft(it) }
    val out = HashSet<Int>()
    val seen = BooleanArray(level.size)
    val stack = ArrayDeque<Int>()
    stack += current
    seen[current] = true
    while (stack.isNotEmpty()) {
        val v = stack.removeLast()
        for (u in level.neighbors[v]) if (left[u] > 0 && !seen[u]) {
            seen[u] = true
            stack += u
        }
    }
    for (u in 0 until level.size) {
        if (left[u] == 0 || u == current) continue
        if (!seen[u] || (u != level.exit && level.waysLeft(u, left, current) < 2)) out += u
    }
    return out
}
