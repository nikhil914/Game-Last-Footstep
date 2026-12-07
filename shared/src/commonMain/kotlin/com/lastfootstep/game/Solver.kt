package com.lastfootstep.game

/**
 * Brute-force solver. A level is a Hamiltonian path problem on a grid graph:
 * visit every tile exactly once, starting at the start tile and ending on the exit.
 */
object Solver {

    /** Checkerboard colour of a tile: 0 or 1. Every step changes colour. */
    private fun colour(p: Pos) = (p.x + p.y) and 1

    /**
     * Grid graphs are bipartite, so a route alternates colours.
     * With an even tile count the route must start and end on different colours and the colours must be balanced.
     * With an odd count it starts and ends on the majority colour, which has exactly one more tile.
     * Failing this means the level is impossible; passing it does not prove the level is possible.
     */
    fun parityOk(level: Level): Boolean {
        val c0 = level.tiles.count { colour(it) == 0 }
        val c1 = level.size - c0
        val cs = colour(level.tiles[level.start])
        val ce = colour(level.tiles[level.exit])
        return if (level.size % 2 == 0) {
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
        val visited = BooleanArray(level.size)
        path.forEach { visited[it] = true }
        val route = path.toMutableList()
        return if (search(level, visited, route, path.size)) route else null
    }

    /** Counts complete routes from the start, stopping at [limit]. */
    fun countSolutions(level: Level, limit: Int = 1000): Int {
        val visited = BooleanArray(level.size)
        visited[level.start] = true
        var count = 0
        fun dfs(v: Int, depth: Int) {
            if (count >= limit) return
            if (v == level.exit) {
                if (depth == level.size) count++
                return
            }
            if (!stillPossible(level, visited, v)) return
            for (u in level.neighbors[v]) if (!visited[u]) {
                visited[u] = true
                dfs(u, depth + 1)
                visited[u] = false
            }
        }
        dfs(level.start, 1)
        return count
    }

    /**
     * Like [countSolutions], but gives up after [budget] search steps and returns null,
     * so generated boards with huge search trees can be skipped instead of stalling the UI.
     */
    fun countSolutionsWithin(level: Level, limit: Int, budget: Int): Int? = searchWithin(level, limit, budget)?.routes

    /** Routes found (up to a limit) and search steps used. More steps on a one-route board = more dead ends to rule out. */
    data class Work(val routes: Int, val steps: Int)

    fun searchWithin(level: Level, limit: Int, budget: Int): Work? {
        val visited = BooleanArray(level.size)
        visited[level.start] = true
        var count = 0
        var steps = 0
        fun dfs(v: Int, depth: Int) {
            if (count >= limit || steps > budget) return
            steps++
            if (v == level.exit) {
                if (depth == level.size) count++
                return
            }
            if (!stillPossible(level, visited, v)) return
            for (u in level.neighbors[v]) if (!visited[u]) {
                visited[u] = true
                dfs(u, depth + 1)
                visited[u] = false
            }
        }
        dfs(level.start, 1)
        return if (steps > budget && count < limit) null else Work(count, steps)
    }

    private fun search(level: Level, visited: BooleanArray, route: MutableList<Int>, depth: Int): Boolean {
        val v = route.last()
        if (v == level.exit) return depth == level.size
        if (!stillPossible(level, visited, v)) return false
        for (u in level.neighbors[v]) if (!visited[u]) {
            visited[u] = true
            route += u
            if (search(level, visited, route, depth + 1)) return true
            route.removeAt(route.lastIndex)
            visited[u] = false
        }
        return false
    }

    /**
     * Pruning, standing on tile [from]:
     *  - every unvisited tile must still be connected to [from];
     *  - no unvisited tile other than the exit may be a dead end (one way in, no way out).
     */
    private fun stillPossible(level: Level, visited: BooleanArray, from: Int): Boolean {
        for (u in 0 until level.size) {
            if (visited[u] || u == level.exit) continue
            val open = level.neighbors[u].count { !visited[it] || it == from }
            if (open <= 1) return false
        }
        val seen = BooleanArray(level.size)
        val stack = ArrayDeque<Int>()
        stack += from
        seen[from] = true
        var reached = 0
        while (stack.isNotEmpty()) {
            val v = stack.removeLast()
            for (u in level.neighbors[v]) if (!visited[u] && !seen[u]) {
                seen[u] = true
                reached++
                stack += u
            }
        }
        return reached == visited.count { !it }
    }
}
