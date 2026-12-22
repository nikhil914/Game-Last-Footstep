package com.lastfootstep.game

import kotlin.math.abs
import kotlin.math.ln
import kotlin.random.Random

/**
 * Generator for boards with special plates. It lays a full walk first and only adds plates that walk obeys,
 * so every board has at least one route.
 *
 * Daily plates and friend codes rebuild boards from a seed: changing anything here changes those boards.
 */
object Boards {
    data class Spec(
        val width: Int,
        val height: Int,
        val trimPercent: Int,
        val numbers: Int = 0,
        val oneWay: Int = 0,
        val ice: Int = 0,
        val doubles: Int = 0,
    )

    private const val BUDGET = 20_000
    private const val ROUTE_LIMIT = 30

    /**
     * Best of [candidates] boards: fewest routes first ([loose] routes or fewer count as equal), then the one whose search effort is closest to [effort]
     * (about 50 is gentle, 1,000 is hard).
     */
    fun pick(spec: Spec, effort: Int, candidates: Int, rnd: Random, number: Int, name: String, loose: Int = 1): Level {
        var best: Level? = null
        var bestRoutes = Int.MAX_VALUE
        var bestGap = Double.MAX_VALUE
        repeat(candidates) {
            val level = make(spec, rnd, number, name)
            val work = Solver.searchWithin(level, ROUTE_LIMIT, BUDGET) ?: return@repeat
            val routes = maxOf(work.routes, loose)
            val gap = abs(ln(work.steps.toDouble() / effort))
            if (routes < bestRoutes || (routes == bestRoutes && gap < bestGap)) {
                best = level
                bestRoutes = routes
                bestGap = gap
            }
        }
        return best ?: make(spec, rnd, number, name)
    }

    fun make(spec: Spec, rnd: Random, number: Int, name: String): Level {
        val full = Daily.randomHamiltonianPath(spec.width, spec.height, rnd).map { (x, y) -> Pos(x, y) }
        val trim = full.size * spec.trimPercent / 100
        val from = rnd.nextInt(trim + 1)
        val walk = full.subList(from, full.size - (trim - from)).toMutableList()
        val cells = HashMap<Pos, Char>()
        walk.forEach { cells[it] = '#' }
        cells[walk.first()] = 'S'
        cells[walk.last()] = 'E'
        addDoubles(spec.doubles, walk, cells, rnd)
        addIce(spec.ice, walk, cells, rnd)
        addOneWay(spec.oneWay, walk, cells, rnd)
        addNumbers(spec.numbers, walk, cells, rnd)

        val x0 = cells.keys.minOf { it.x }
        val x1 = cells.keys.maxOf { it.x }
        val y0 = cells.keys.minOf { it.y }
        val y1 = cells.keys.maxOf { it.y }
        val rows = (y0..y1).map { y -> (x0..x1).map { x -> cells[Pos(x, y)] ?: '.' }.joinToString("") }
        val level = Level(number, name, "", rows)
        return Level(number, name, lessonFor(level.twists), rows)
    }

    fun lessonFor(twists: Set<Twist>): String =
        when (twists.size) {
            0 -> "Plan back from dessert."
            1, 2 -> twists.joinToString(" ") { it.lesson }
            else -> "A bit of everything. Tap ? to see what each plate does."
        }

    /** Cuts a corner off the walk by sending it back over the plate diagonally across, which then needs two servings. */
    private fun addDoubles(count: Int, walk: MutableList<Pos>, cells: HashMap<Pos, Char>, rnd: Random) {
        var added = 0
        for (i in (2 until walk.size - 2).shuffled(rnd)) {
            if (added == count) return
            val a = walk[i - 1]
            val x = walk[i]
            val b = walk[i + 1]
            if (a.x == b.x || a.y == b.y || cells[x] != '#') continue
            val d = Pos(a.x + b.x - x.x, a.y + b.y - x.y)
            if (cells[d] != '#' || walk[i - 2] == d || walk[i + 2] == d) continue
            walk[i] = d
            cells -= x
            cells[d] = 'D'
            added++
        }
    }

    /** Ice goes where the walk runs straight on, or where the plate ahead is already gone. */
    private fun addIce(count: Int, walk: List<Pos>, cells: HashMap<Pos, Char>, rnd: Random) {
        var added = 0
        for (i in (1 until walk.size - 1).shuffled(rnd)) {
            if (added == count) return
            if (cells[walk[i]] != '#') continue
            val ahead = Pos(2 * walk[i].x - walk[i - 1].x, 2 * walk[i].y - walk[i - 1].y)
            if (walk[i + 1] != ahead && ahead in cells && walk.subList(i, walk.size).contains(ahead)) continue
            cells[walk[i]] = '~'
            added++
        }
    }

    private fun addOneWay(count: Int, walk: List<Pos>, cells: HashMap<Pos, Char>, rnd: Random) {
        var added = 0
        for (i in (1 until walk.size - 1).shuffled(rnd)) {
            if (added == count) return
            if (cells[walk[i]] != '#') continue
            val dir = Dir.entries.first { walk[i] + it == walk[i + 1] }
            cells[walk[i]] = "^v<>"[dir.ordinal]
            added++
        }
    }

    /** Spreads the numbers along the walk, one in each equal stretch of it. */
    private fun addNumbers(count: Int, walk: List<Pos>, cells: HashMap<Pos, Char>, rnd: Random) {
        if (count == 0) return
        var n = 0
        val span = (walk.size - 2) / count
        for (k in 0 until count) {
            val spot = (1 + k * span until 1 + (k + 1) * span).filter { cells[walk[it]] == '#' }.randomOrNull(rnd) ?: continue
            cells[walk[spot]] = '1' + n++
        }
    }
}
