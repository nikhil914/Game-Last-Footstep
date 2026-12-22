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

    fun level(day: Int): Level = if (day < firstRhythmDay) classicLevel(day) else weekLevel(day)

    private fun classicLevel(day: Int): Level {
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

    /** The week builds from an easy Monday to a big Sunday. Index 0 is Monday. */
    enum class Rhythm(val label: String, internal val spec: Boards.Spec, internal val effort: Int) {
        Monday("Easy", Boards.Spec(4, 5, 8), 30),
        Tuesday("Easy", Boards.Spec(5, 5, 14, numbers = 2), 45),
        Wednesday("Medium", Boards.Spec(5, 5, 6, oneWay = 3), 90),
        Thursday("Medium", Boards.Spec(5, 6, 10, numbers = 3), 180),
        Friday("Tricky", Boards.Spec(5, 6, 6, ice = 5), 350),
        Saturday("Hard", Boards.Spec(6, 6, 6, numbers = 3, doubles = 2), 900),
        Sunday("Big Sunday", Boards.Spec(7, 7, 6, numbers = 3, oneWay = 3, ice = 3), 2500),
    }

    /** Day 0 (1970-01-01) was a Thursday. */
    fun rhythm(day: Int): Rhythm = Rhythm.entries[(day + 3).mod(7)]

    /** Difficulty label for the map card, or null for plates from before the weekly rhythm. */
    fun label(day: Int): String? = if (day < firstRhythmDay) null else rhythm(day).label

    private fun weekLevel(day: Int): Level {
        val r = rhythm(day)
        return Boards.pick(r.spec, r.effort, candidates = 60, rnd = Random(day * 7919L + 29), number = DAILY_NUMBER, name = "Daily plate", loose = if (r <= Rhythm.Tuesday) 3 else 1)
    }

    private const val CANDIDATES = 6
    private const val ROUTE_LIMIT = 40

    private fun candidate(day: Int, rnd: Random): Level {
        val w = 5 + rnd.nextInt(2)
        val h = 5 + rnd.nextInt(2)
        return carve(w, h, 12 + rnd.nextInt(12), rnd, DAILY_NUMBER, "Daily plate", "A fresh table every day.")
    }

    /**
     * Random Hamiltonian path on a w x h rectangle with [trimPercent] of it cut from the two ends.
     * The ends become start and exit, so the room always has at least one route.
     */
    internal fun carve(w: Int, h: Int, trimPercent: Int, rnd: Random, number: Int, name: String, lesson: String): Level {
        val path = randomHamiltonianPath(w, h, rnd)
        val total = path.size
        val trim = total * trimPercent / 100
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
        return Level(number, name, lesson, rows.map { it.substring(left, right + 1) })
    }

    /** Day of Daily #1. Shared numbers ("Daily #12") count from here. */
    val firstDay: Int = dayNumber(2026, 12, 1)

    /**
     * First Monday with the weekly rhythm. Earlier plates keep the old generator, so the archive
     * still shows the boards players earned their stars on.
     */
    val firstRhythmDay: Int = dayNumber(2026, 12, 28)

    fun number(day: Int): Int = day - firstDay + 1

    /** Calendar date (year, month, day) for a day number; inverse of [dayNumber]. */
    fun date(day: Int): Triple<Int, Int, Int> {
        val z = day + 719468
        val era = (if (z >= 0) z else z - 146096) / 146097
        val doe = z - era * 146097
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = doy - (153 * mp + 2) / 5 + 1
        val m = if (mp < 10) mp + 3 else mp - 9
        return Triple(yoe + era * 400 + (if (m <= 2) 1 else 0), m, d)
    }

    /**
     * Spoiler-free result for sharing: the table's shape (everyone sees it anyway), never the route.
     * The streak line only goes on today's plate.
     */
    fun shareText(level: Level, day: Int, stars: Int, attempt: Attempt, streak: Int?): String = buildString {
        append("Last Footstep Daily #").append(number(day)).append(' ')
        append("★".repeat(stars)).append("☆".repeat(3 - stars)).append('\n')
        level.rows.forEach { row ->
            row.forEach { c ->
                append(
                    when (c) {
                        'S' -> "🥟"
                        'E' -> "🍰"
                        '.' -> "⬜"
                        else -> "🟧"
                    },
                )
            }
            append('\n')
        }
        append(level.size).append(" plates · ")
        append(attempt.undos).append(if (attempt.undos == 1) " undo · " else " undos · ")
        append(if (attempt.hints == 0) "no hints" else "${attempt.hints} hint${if (attempt.hints == 1) "" else "s"}")
        if (streak != null && streak > 1) append("\n🔥 ").append(streak).append("-day streak")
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
