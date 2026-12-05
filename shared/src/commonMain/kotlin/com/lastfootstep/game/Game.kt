package com.lastfootstep.game

enum class Status { Playing, Won, Stuck, EarlyExit }

/**
 * Immutable game state: the level and the walk so far.
 * Tiles in [path] except the last one have disappeared.
 */
data class Game(val level: Level, val path: List<Int> = listOf(level.start)) {

    val current: Int get() = path.last()
    val walked: Int get() = path.size
    val remaining: Int get() = level.size - path.size
    private val gone: Set<Int> = path.dropLast(1).toSet()

    fun isGone(tile: Int) = tile in gone

    /** Tiles the player can step onto now. */
    val moves: List<Int>
        get() = if (status != Status.Playing) emptyList()
        else level.neighbors[current].filter { it !in path }

    val status: Status
        get() = when {
            current == level.exit && remaining == 0 -> Status.Won
            current == level.exit -> Status.EarlyExit
            level.neighbors[current].none { it !in path } -> Status.Stuck
            else -> Status.Playing
        }

    fun move(dir: Dir): Game {
        val target = level.indexAt(level.tiles[current] + dir) ?: return this
        return moveTo(target)
    }

    fun moveTo(tile: Int): Game = if (tile in moves) copy(path = path + tile) else this

    fun undo(): Game = if (path.size > 1) copy(path = path.dropLast(1)) else this

    fun restart(): Game = Game(level)

    /** The next tile on a winning route from here, or null if every route from here fails. */
    fun hint(): Int? = Solver.solveFrom(level, path)?.getOrNull(path.size)
}
