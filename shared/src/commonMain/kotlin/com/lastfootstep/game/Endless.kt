package com.lastfootstep.game

import kotlin.random.Random

/**
 * "More plates": generated levels after level 100, endless and the same for every player.
 * Every other board brings special plates; the rest are plain.
 * Built like the daily plate but larger, growing with the level number. Among the candidates it keeps a
 * one-route board that takes the solver the most work to settle (more tempting dead ends), else the one with
 * the fewest routes. Boards whose route count can't be settled quickly are skipped.
 */
object Endless {
    /** Shown number of the first endless level. */
    const val FIRST_NUMBER = 101

    private const val CANDIDATES = 12
    private const val ROUTE_LIMIT = 12
    private const val BUDGET = 200_000

    fun level(n: Int): Level = if (n % 2 == 1) twisted(n) else plain(n)

    private fun twisted(n: Int): Level {
        val grow = (n / 10).coerceAtMost(2)
        val base = Boards.Spec(6 + grow / 2, 7 + (grow + 1) / 2, 6)
        val spec = when (n / 2 % 5) {
            0 -> base.copy(numbers = 4)
            1 -> base.copy(oneWay = 7)
            2 -> base.copy(ice = 8)
            3 -> base.copy(doubles = 3, numbers = 4)
            else -> base.copy(numbers = 3, oneWay = 3, ice = 3, doubles = 1)
        }
        val number = FIRST_NUMBER + n
        return Boards.pick(spec, effort = 4_000, candidates = 60, rnd = Random(n * 104_729L + 47), number = number, name = "Plate $number")
    }

    private fun plain(n: Int): Level {
        val rnd = Random(n * 104_729L + 31)
        val grow = (n / 10).coerceAtMost(5)
        val number = FIRST_NUMBER + n
        val name = "Plate $number"
        val lesson = "A fresh table. Plan back from dessert."
        var best: Level? = null
        var bestRoutes = Int.MAX_VALUE
        var bestSteps = -1
        repeat(CANDIDATES) {
            val w = (6 + rnd.nextInt(2) + grow / 2).coerceAtMost(9)
            val h = (6 + rnd.nextInt(2) + (grow + 1) / 2).coerceAtMost(10)
            val candidate = Daily.carve(w, h, 4 + rnd.nextInt(12), rnd, number, name, lesson)
            val work = Solver.searchWithin(candidate, ROUTE_LIMIT, BUDGET) ?: return@repeat
            if (work.routes < 1) return@repeat
            if (work.routes < bestRoutes || (work.routes == bestRoutes && work.steps > bestSteps)) {
                best = candidate
                bestRoutes = work.routes
                bestSteps = work.steps
            }
        }
        val start = best ?: return Daily.carve(6, 6, 10, Random(n.toLong()), number, name, lesson)
        return harden(start, rnd, Solver.searchWithin(start, HARDEN_ROUTES, BUDGET) ?: Solver.Work(HARDEN_ROUTES, 0), HARDEN_TRIES + 5 * grow)
    }

    private const val HARDEN_TRIES = 160
    private const val HARDEN_BUDGET = 40_000
    private const val HARDEN_ROUTES = 40

    /**
     * Cuts plates out (or adds them back inside the frame) two at a time, keeping a change only when the board
     * has no more routes than before and takes at least as much search to settle. Pairs of neighbours keep the
     * checkerboard balance, so most changes stay solvable; this turns open rooms into gaps, pockets and bridges.
     */
    private fun harden(level: Level, rnd: Random, work: Solver.Work, tries: Int): Level {
        var best = level
        var bestWork = work
        val minSize = level.size - 6
        repeat(tries) {
            val grid = best.rows.map { it.toCharArray() }
            val h = grid.size
            val w = grid[0].size
            val end = if (rnd.nextInt(10) < 3) best.tiles[if (rnd.nextBoolean()) best.start else best.exit] else null
            val x = end?.x ?: rnd.nextInt(w)
            val y = end?.y ?: rnd.nextInt(h)
            val d = Dir.entries[rnd.nextInt(4)]
            val x2 = x + d.dx
            val y2 = y + d.dy
            if (x2 !in 0 until w || y2 !in 0 until h) return@repeat
            val a = grid[y][x]
            val b = grid[y2][x2]
            when {
                a == '#' && b == '#' -> {
                    grid[y][x] = '.'
                    grid[y2][x2] = '.'
                }
                a == '.' && b == '.' -> {
                    grid[y][x] = '#'
                    grid[y2][x2] = '#'
                }
                // Slide start or exit two steps along a straight line: same checkerboard colour.
                (a == 'S' || a == 'E') && b == '#' -> {
                    val x3 = x2 + d.dx
                    val y3 = y2 + d.dy
                    if (x3 !in 0 until w || y3 !in 0 until h || grid[y3][x3] != '#') return@repeat
                    grid[y3][x3] = a
                    grid[y][x] = '#'
                }
                else -> return@repeat
            }
            val candidate = Level(best.number, best.name, best.lesson, grid.map { it.concatToString() })
            if (candidate.size < minSize || !Solver.parityOk(candidate) || !sound(candidate)) return@repeat
            val cw = Solver.searchWithin(candidate, HARDEN_ROUTES, HARDEN_BUDGET) ?: return@repeat
            if (cw.routes in 1..bestWork.routes && (cw.routes < bestWork.routes || cw.routes > 1 || cw.steps >= bestWork.steps)) {
                best = candidate
                bestWork = cw
            }
        }
        return best
    }

    /** One piece, and no dead-end plate except start or exit. */
    private fun sound(level: Level): Boolean {
        for (i in 0 until level.size) if (level.neighbors[i].size <= 1 && i != level.start && i != level.exit) return false
        val seen = BooleanArray(level.size)
        val stack = ArrayDeque(listOf(level.start))
        seen[level.start] = true
        var count = 1
        while (stack.isNotEmpty()) {
            for (u in level.neighbors[stack.removeLast()]) if (!seen[u]) {
                seen[u] = true
                count++
                stack += u
            }
        }
        return count == level.size
    }
}
