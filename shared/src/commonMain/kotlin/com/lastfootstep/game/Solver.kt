package com.lastfootstep.game

/**
 * Brute-force solver. A level is a Hamiltonian path problem on a grid graph:
 * eat every serving, starting at the start tile and ending on the exit.
 */
object Solver {

    /** Checkerboard colour of a tile: 0 or 1. Every step changes colour. */
    private fun colour(p: Pos) = (p.x + p.y) and 1

    /**
     * Grid graphs are bipartite, so a route alternates colours.
     * With an even number of steps the route must start and end on different colours and the colours must be balanced.
     * With an odd number it starts and ends on the majority colour, which has exactly one more step.
     * Failing this means the level is impossible; passing it does not prove the level is possible.
     */
    fun parityOk(level: Level): Boolean {
        val c0 = level.tiles.indices.sumOf { if (colour(level.tiles[it]) == 0) level.servings[it] else 0 }
        val c1 = level.steps - c0
        val cs = colour(level.tiles[level.start])
        val ce = colour(level.tiles[level.exit])
        return if (level.steps % 2 == 0) {
            cs != ce && c0 == c1
        } else {
            val majority = if (c0 > c1) 0 else 1
            cs == ce && cs == majority && kotlin.math.abs(c0 - c1) == 1
        }
    }

    /**
     * Finds one complete route that continues the walk [path] (path.first() must be the start).
     * Returns the full route including [path], or null when no route leaves nothing behind.
     */
    fun solveFrom(level: Level, path: List<Int> = listOf(level.start)): List<Int>? {
        val s = Search(level, path)
        return if (s.first(path.getOrElse(path.size - 2) { -1 }, path.last())) s.route else null
    }

    /** Counts complete routes from the start, stopping at [limit]. */
    fun countSolutions(level: Level, limit: Int = 1000): Int = Search(level, listOf(level.start)).count(limit, Int.MAX_VALUE).routes

    /**
     * Like [countSolutions], but gives up after [budget] search steps and returns null,
     * so generated boards with huge search trees can be skipped instead of stalling the UI.
     */
    fun countSolutionsWithin(level: Level, limit: Int, budget: Int): Int? = searchWithin(level, limit, budget)?.routes

    /** Routes found (up to a limit) and search steps used. More steps on a one-route board = more dead ends to rule out. */
    data class Work(val routes: Int, val steps: Int)

    fun searchWithin(level: Level, limit: Int, budget: Int): Work? =
        Search(level, listOf(level.start)).count(limit, budget).takeIf { it.steps <= budget || it.routes >= limit }

    private class Search(val level: Level, path: List<Int>) {
        val left = level.servings.copyOf().also { l -> path.forEach { l[it]-- } }
        val route = path.toMutableList()
        private var eaten = path.count { level.course[it] > 0 }
        private var routes = 0
        private var steps = 0
        private val seen = BooleanArray(level.size)
        private val stack = IntArray(level.size)

        private fun enter(u: Int) {
            left[u]--
            if (level.course[u] > 0) eaten++
            route += u
        }

        private fun leave(u: Int) {
            left[u]++
            if (level.course[u] > 0) eaten--
            route.removeAt(route.lastIndex)
        }

        fun first(prev: Int, v: Int): Boolean {
            if (v == level.exit) return route.size == level.steps
            if (!stillPossible(v)) return false
            level.forEachStep(prev, v, left, eaten) { u ->
                enter(u)
                if (first(v, u)) return true
                leave(u)
            }
            return false
        }

        fun count(limit: Int, budget: Int): Work {
            walk(-1, level.start, limit, budget)
            return Work(routes, steps)
        }

        private fun walk(prev: Int, v: Int, limit: Int, budget: Int) {
            if (routes >= limit || steps > budget) return
            steps++
            if (v == level.exit) {
                if (route.size == level.steps) routes++
                return
            }
            if (!stillPossible(v)) return
            level.forEachStep(prev, v, left, eaten) { u ->
                enter(u)
                walk(v, u, limit, budget)
                leave(u)
            }
        }

        /**
         * Pruning, standing on tile [from]:
         *  - every tile with servings left must still be connected to [from];
         *  - none of them other than the exit may be a dead end (one way in, no way out).
         */
        private fun stillPossible(from: Int): Boolean {
            var todo = 0
            for (u in 0 until level.size) {
                seen[u] = false
                if (left[u] == 0) continue
                if (u != from) todo++
                if (u != level.exit && u != from && level.waysLeft(u, left, from) < 2) return false
            }
            var top = 0
            stack[top++] = from
            seen[from] = true
            var reached = 0
            while (top > 0) {
                for (u in level.neighbors[stack[--top]]) if (left[u] > 0 && !seen[u]) {
                    seen[u] = true
                    reached++
                    stack[top++] = u
                }
            }
            return reached == todo
        }
    }
}
