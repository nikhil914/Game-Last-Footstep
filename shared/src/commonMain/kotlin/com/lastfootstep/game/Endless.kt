package com.lastfootstep.game

import kotlin.random.Random

/**
 * "More plates": generated levels after level 100, endless and the same for every player.
 * Built like the daily plate but larger, growing slowly, and keeping the candidate with the fewest
 * routes (ideally exactly one). Boards whose route count can't be settled quickly are skipped.
 */
object Endless {
    /** Shown number of the first endless level. */
    const val FIRST_NUMBER = 101

    private const val CANDIDATES = 10
    private const val ROUTE_LIMIT = 12
    private const val BUDGET = 120_000

    fun level(n: Int): Level {
        val rnd = Random(n * 104_729L + 31)
        val grow = (n / 15).coerceAtMost(3)
        val number = FIRST_NUMBER + n
        val name = "Plate $number"
        val lesson = "A fresh table. Plan back from dessert."
        var best: Level? = null
        var bestRoutes = Int.MAX_VALUE
        repeat(CANDIDATES) {
            val w = 6 + rnd.nextInt(2) + grow / 2
            val h = 6 + rnd.nextInt(2) + (grow + 1) / 2
            val candidate = Daily.carve(w, h, 8 + rnd.nextInt(14), rnd, number, name, lesson)
            val routes = Solver.countSolutionsWithin(candidate, ROUTE_LIMIT, BUDGET) ?: return@repeat
            if (routes in 1 until bestRoutes) {
                best = candidate
                bestRoutes = routes
            }
            if (bestRoutes == 1) return best!!
        }
        return best ?: Daily.carve(6, 6, 10, Random(n.toLong()), number, name, lesson)
    }
}
