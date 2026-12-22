package com.lastfootstep.game

/** A grid position. x grows to the right, y grows downward. */
data class Pos(val x: Int, val y: Int) {
    operator fun plus(d: Dir) = Pos(x + d.dx, y + d.dy)
}

enum class Dir(val dx: Int, val dy: Int) {
    Up(0, -1), Down(0, 1), Left(-1, 0), Right(1, 0)
}

/** Plates that add a rule of their own. [lesson] is the one-line explanation shown to the player. */
enum class Twist(val title: String, val lesson: String) {
    Numbers("Numbered plates", "Eat the numbered plates in order: 1, then 2, then 3."),
    OneWay("One-way plates", "Leave an arrow plate only the way it points."),
    Ice("Ice plates", "Ice is slippery: Nom slides straight on until something is in the way."),
    Double("Double plates", "Two servings: a double plate stays until you've visited it twice."),
}

/**
 * A level parsed from rows of text:
 *  `#` tile, `S` start tile, `E` exit tile, `.` empty water,
 *  `1`-`9` numbered plate (eaten in order), `^` `v` `<` `>` one-way plate (left only that way),
 *  `~` ice (Nom keeps sliding while the plate ahead is open), `D` double plate (two servings, so two visits).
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

    /** Course number per tile, 0 = not numbered. */
    val course: IntArray

    /** The only way off a one-way plate, null for other plates. */
    val arrow: Array<Dir?>
    val ice: BooleanArray

    /** Visits each tile needs: 2 on a double plate, else 1. */
    val servings: IntArray
    private val indexOf: Map<Pos, Int>

    /** neighbors[i] = indices of tiles orthogonally adjacent to tile i. */
    val neighbors: List<IntArray>

    init {
        val t = mutableListOf<Pos>()
        val kinds = mutableListOf<Char>()
        var s = -1
        var e = -1
        rows.forEachIndexed { y, row ->
            row.forEachIndexed { x, c ->
                when (c) {
                    '#', 'S', 'E', '^', 'v', '<', '>', '~', 'D', in '1'..'9' -> {
                        if (c == 'S') s = t.size
                        if (c == 'E') e = t.size
                        t += Pos(x, y)
                        kinds += c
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
        course = IntArray(t.size) { if (kinds[it] in '1'..'9') kinds[it] - '0' else 0 }
        arrow = Array(t.size) { i -> ARROWS.indexOf(kinds[i]).let { if (it < 0) null else Dir.entries[it] } }
        ice = BooleanArray(t.size) { kinds[it] == '~' }
        servings = IntArray(t.size) { if (kinds[it] == 'D') 2 else 1 }
        start = s
        exit = e
        indexOf = t.withIndex().associate { (i, p) -> p to i }
        neighbors = t.map { p -> Dir.entries.mapNotNull { indexOf[p + it] }.toIntArray() }
    }

    val size: Int get() = tiles.size

    /** Length of a winning walk. Same as [size] unless there are double plates. */
    val steps: Int = servings.sum()

    val twists: Set<Twist> = buildSet {
        if (course.any { it > 0 }) add(Twist.Numbers)
        if (arrow.any { it != null }) add(Twist.OneWay)
        if (ice.any { it }) add(Twist.Ice)
        if (servings.any { it > 1 }) add(Twist.Double)
    }

    /** The tile a slide would carry Nom onto after stepping [from] -> [onto], or -1. */
    fun ahead(from: Int, onto: Int): Int {
        val a = tiles[from]
        val b = tiles[onto]
        return indexOf[Pos(2 * b.x - a.x, 2 * b.y - a.y)] ?: -1
    }

    /**
     * Where a walk may go next from [at], having come from [prev] (-1 at the start).
     * [left] is the servings left per tile and [eaten] the numbered plates eaten so far.
     */
    inline fun forEachStep(prev: Int, at: Int, left: IntArray, eaten: Int, act: (Int) -> Unit) {
        if (ice[at] && prev >= 0) {
            val on = ahead(prev, at)
            if (on >= 0 && isOpen(on, left, eaten)) {
                act(on)
                return
            }
        }
        val way = arrow[at]
        for (u in neighbors[at]) {
            if (!isOpen(u, left, eaten)) continue
            if (way != null && tiles[u] != tiles[at] + way) continue
            act(u)
        }
    }

    fun isOpen(tile: Int, left: IntArray, eaten: Int): Boolean =
        left[tile] > 0 && (course[tile] == 0 || course[tile] == eaten + 1)

    /**
     * Upper bound on the ways in and out left for [tile], counting a double plate next door twice
     * and the tile Nom stands on once. Fewer than two means a non-exit tile can't be eaten.
     */
    fun waysLeft(tile: Int, left: IntArray, at: Int): Int {
        var n = 0
        for (u in neighbors[tile]) n += left[u] + if (u == at) 1 else 0
        return n
    }

    private companion object {
        /** In [Dir] order. */
        const val ARROWS = "^v<>"
    }

    fun indexAt(p: Pos): Int? = indexOf[p]
}
