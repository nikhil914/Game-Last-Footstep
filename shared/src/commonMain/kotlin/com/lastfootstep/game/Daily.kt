package com.lastfootstep.game

import kotlin.random.Random

/**
 * Daily puzzle generator. Deterministic per day number, so every player gets the same board.
 *
 * Builds a random Hamiltonian path on a small rectangle with the backbite algorithm,
 * trims both ends to carve an irregular room, and keeps the candidate with the fewest routes
 * (fewer routes = more planning). Start and exit are the path's ends, so the level is always solvable.
 */
object Daily {

    /** Days since 1970-01-01 for a calendar date (proleptic Gregorian). */
    fun dayNumber(year: Int, month: Int, day: Int): Int {
        val y = if (month <= 2) year - 1 else year
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val mp = (month + 9) % 12
        val doy = (153 * mp + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    fun level(day: Int): Level {
        val rnd = Random(day * 7919L + 17)
        var best: Level? = null
        var bestRoutes = Int.MAX_VALUE
        repeat(CANDIDATES) {
            val candidate = candidate(day, rnd)
            val routes = Solver.countSolutions(candidate, limit = ROUTE_LIMIT)
            if (routes in 1 until bestRoutes) {
                best = candidate
                bestRoutes = routes
            }
        }
        return best ?: candidate(day, Random(day.toLong()))
    }

    private const val CANDIDATES = 6
    private const val ROUTE_LIMIT = 40

    private fun candidate(day: Int, rnd: Random): Level {
        val w = 5 + rnd.nextInt(2)
        val h = 5 + rnd.nextInt(2)
        val path = randomHamiltonianPath(w, h, rnd)
        val total = path.size
        val trim = total * (12 + rnd.nextInt(12)) / 100
        val fromStart = rnd.nextInt(trim + 1)
        val kept = path.subList(fromStart, total - (trim - fromStart))
        val grid = Array(h) { CharArray(w) { '.' } }
        kept.forEachIndexed { i, (x, y) ->
            grid[y][x] = when (i) {
                0 -> 'S'
                kept.lastIndex -> 'E'
                else -> '#'
            }
        }
        val rows = grid.map { it.concatToString() }
            .dropWhile { r -> r.all { it == '.' } }
            .dropLastWhile { r -> r.all { it == '.' } }
        val left = rows.minOf { r -> r.indexOfFirst { it != '.' } }
        val right = rows.maxOf { r -> r.indexOfLast { it != '.' } }
        return Level(DAILY_NUMBER, "Daily plate", "A fresh table every day.", rows.map { it.substring(left, right + 1) })
    }

    const val DAILY_NUMBER = 1000

    /** Random Hamiltonian path over a w x h grid via backbite moves on a zigzag start. */
    internal fun randomHamiltonianPath(w: Int, h: Int, rnd: Random): List<Pair<Int, Int>> {
        val path = ArrayList<Pair<Int, Int>>(w * h)
        for (y in 0 until h) {
            if (y % 2 == 0) for (x in 0 until w) path += x to y
            else for (x in w - 1 downTo 0) path += x to y
        }
        val dirs = listOf(0 to 1, 0 to -1, 1 to 0, -1 to 0)
        repeat(w * h * 30) {
            if (rnd.nextBoolean()) path.reverse()
            val (hx, hy) = path[0]
            val (dx, dy) = dirs[rnd.nextInt(4)]
            val n = (hx + dx) to (hy + dy)
            if (n.first !in 0 until w || n.second !in 0 until h) return@repeat
            val i = path.indexOf(n)
            if (i <= 1) return@repeat
            path.subList(0, i).reverse()
        }
        return path
    }
}
