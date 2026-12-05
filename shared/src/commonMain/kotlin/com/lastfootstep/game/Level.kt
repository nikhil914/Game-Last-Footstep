package com.lastfootstep.game

/** A grid position. x grows to the right, y grows downward. */
data class Pos(val x: Int, val y: Int) {
    operator fun plus(d: Dir) = Pos(x + d.dx, y + d.dy)
}

enum class Dir(val dx: Int, val dy: Int) {
    Up(0, -1), Down(0, 1), Left(-1, 0), Right(1, 0)
}

/**
 * A level parsed from rows of text:
 *  `#` tile, `S` start tile, `E` exit tile, `.` empty water.
 * Tiles are numbered in reading order; the rest of the game refers to tiles by that index.
 */
class Level(
    val number: Int,
    val name: String,
    val lesson: String,
    val rows: List<String>,
) {
    val width: Int = rows.maxOf { it.length }
    val height: Int = rows.size
    val tiles: List<Pos>
    val start: Int
    val exit: Int
    private val indexOf: Map<Pos, Int>

    /** neighbors[i] = indices of tiles orthogonally adjacent to tile i. */
    val neighbors: List<IntArray>

    init {
        val t = mutableListOf<Pos>()
        var s = -1
        var e = -1
        rows.forEachIndexed { y, row ->
            row.forEachIndexed { x, c ->
                when (c) {
                    '#', 'S', 'E' -> {
                        if (c == 'S') s = t.size
                        if (c == 'E') e = t.size
                        t += Pos(x, y)
                    }
                    '.' -> Unit
                    else -> error("Level $number: unknown cell '$c'")
                }
            }
        }
        require(s >= 0) { "Level $number has no start" }
        require(e >= 0) { "Level $number has no exit" }
        require(s != e) { "Level $number: start and exit must differ" }
        tiles = t
        start = s
        exit = e
        indexOf = t.withIndex().associate { (i, p) -> p to i }
        neighbors = t.map { p -> Dir.entries.mapNotNull { indexOf[p + it] }.toIntArray() }
    }

    val size: Int get() = tiles.size

    fun indexAt(p: Pos): Int? = indexOf[p]
}
