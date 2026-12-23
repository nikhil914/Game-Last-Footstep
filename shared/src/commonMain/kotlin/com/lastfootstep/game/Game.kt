package com.lastfootstep.game

enum class Status { Playing, Won, Stuck, EarlyExit }

/**
 * Immutable game state: the level and the walk so far.
 * A tile disappears once Nom steps off it with no servings left.
 */
data class Game(val level: Level, val path: List<Int> = listOf(level.start)) {

    val current: Int get() = path.last()
    val walked: Int get() = path.size

    /** Servings still on the table. */
    val remaining: Int get() = level.steps - path.size
    private val left: IntArray = level.servings.copyOf().also { l -> path.forEach { l[it]-- } }
    private val eaten: Int = path.count { level.course[it] > 0 }

    fun servingsLeft(tile: Int): Int = left[tile]

    fun isGone(tile: Int) = tile != current && left[tile] == 0

    /** The numbered plate to eat next, or 0 when none is left. */
    val nextCourse: Int get() = if (level.course.any { it > eaten }) eaten + 1 else 0

    /** Tiles the player can step onto now. */
    val moves: List<Int> = if (current == level.exit) emptyList() else buildList {
        level.forEachStep(path.getOrElse(path.size - 2) { -1 }, current, left, eaten) { add(it) }
    }

    val status: Status
        get() = when {
            current == level.exit && remaining == 0 -> Status.Won
            current == level.exit -> Status.EarlyExit
            moves.isEmpty() -> Status.Stuck
            else -> Status.Playing
        }

    fun move(dir: Dir): Game {
        val target = level.indexAt(level.tiles[current] + dir) ?: return this
        return moveTo(target)
    }

    /** Steps onto [tile] and, on ice, slides on until something stops Nom. */
    fun moveTo(tile: Int): Game {
        if (tile !in moves) return this
        var g = copy(path = path + tile)
        while (g.sliding) g = g.copy(path = g.path + g.moves.first())
        return g
    }

    /** True on ice with the plate straight ahead still open: Nom can't stop here. */
    private val sliding: Boolean
        get() = path.size > 1 && level.ice[current] && moves.size == 1 && moves[0] == level.ahead(path[path.size - 2], current)

    /** Takes back the last move, a whole slide at once. */
    fun undo(): Game {
        if (path.size <= 1) return this
        var g = copy(path = path.dropLast(1))
        while (g.sliding) g = g.copy(path = g.path.dropLast(1))
        return g
    }

    fun restart(): Game = Game(level)

    /** Undo presses it would take to get back to the start. */
    val undosToStart: Int get() = generateSequence(this) { it.undo() }.indexOfFirst { it.path.size == 1 }

    /** The next tile on a winning route from here, or null if every route from here fails. */
    fun hint(): Int? = Solver.solveFrom(level, path)?.getOrNull(path.size)

    companion object {
        /** Rebuilds a saved walk step by step, or null if it no longer fits the level. */
        fun replay(level: Level, path: List<Int>): Game? {
            if (path.firstOrNull() != level.start) return null
            var g = Game(level)
            for (t in path.drop(1)) {
                if (t !in g.moves) return null
                g = g.copy(path = g.path + t)
            }
            return if (g.sliding) null else g
        }
    }
}
