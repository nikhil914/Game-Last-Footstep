package com.lastfootstep.game

import kotlin.math.abs

/** Three hint sizes. Bigger hints give away more and cost more. */
enum class HintTier(val cost: Int, val title: String, val detail: String) {
    Nudge(1, "Small hint", "Which way to step next."),
    Idea(2, "Just the idea", "The plan for this board, in one line."),
    Full(3, "Full hint", "Shows the whole way from here."),
}

/**
 * What a hint shows: a sentence, the next plate to ring, plates to glow (the idea),
 * and for a full hint the rest of the route.
 */
data class Hint(val text: String, val next: Int, val glow: Set<Int> = emptySet(), val trail: List<Int> = emptyList())

object Hints {

    /** What is left of a hinted [route] for a walk still on it. Empty while off the route; undoing back onto it brings it back. */
    fun ahead(route: List<Int>, path: List<Int>): List<Int> =
        if (route.size > path.size && route.subList(0, path.size) == path) route.drop(path.size) else emptyList()

    /** Builds a hint from the walk so far, or null if every route from here fails. */
    fun make(game: Game, tier: HintTier): Hint? {
        val route = Solver.solveFrom(game.level, game.path) ?: return null
        val rest = route.drop(game.path.size)
        val next = rest.firstOrNull() ?: return null
        return when (tier) {
            HintTier.Nudge -> Hint("Step ${dirWord(game.level, game.current, next)}.", next)
            HintTier.Idea -> idea(game, rest)
            HintTier.Full -> Hint("Follow the dots. ${rest.size} bite${if (rest.size == 1) "" else "s"} to dessert.", next, trail = rest)
        }
    }

    private fun idea(game: Game, rest: List<Int>): Hint {
        val level = game.level
        val left = rest.toSet()
        // With numbers left, the next one is the plan: everything on the way to it, nothing past it.
        val next = game.nextCourse
        if (next > 0) {
            val at = rest.indexOfFirst { level.course[it] == next }
            val before = rest.take(at).distinct()
            val text = when {
                at == 0 -> "Plate $next comes next."
                before.size <= 2 -> "Head for plate $next. Only the glowing plates come before it."
                else -> "Eat ${before.size} plates on the way to plate $next. The glowing one is the last before it."
            }
            return Hint(text, rest.first(), glow = if (before.size <= 2) (before + rest[at]).toSet() else setOf(before.last(), rest[at]))
        }
        // The first narrow gap on the route: a plate that splits what's left in two.
        for ((k, gap) in rest.withIndex()) {
            if (gap == level.exit || k == 0 || level.servings[gap] > 1) continue
            if (splits(level, left, gap)) {
                val before = rest.take(k)
                val side = sideWord(level, game.current, before)
                return Hint(
                    "Clear the plates $side before you cross the glowing gap. There's no way back through it.",
                    rest.first(),
                    glow = setOf(gap),
                )
            }
        }
        val finish = rest.takeLast(minOf(4, rest.size))
        if (level.neighbors[level.exit].count { it in left } >= 2) {
            return Hint("Plan back from dessert: the walk ends through the glowing plates. Save them for last.", rest.first(), glow = finish.toSet())
        }
        val corner = left.firstOrNull { t -> t != level.exit && level.neighbors[t].count { it in left || it == game.current } == 2 }
        if (corner != null) {
            return Hint("A plate with only two ways in must be walked through, not past. Don't leave the glowing one behind.", rest.first(), glow = setOf(corner))
        }
        return Hint("Sweep in rows and keep the area by dessert for the very end.", rest.first(), glow = finish.toSet())
    }

    /** True when removing [gap] from [left] leaves more than one piece. */
    private fun splits(level: Level, left: Set<Int>, gap: Int): Boolean {
        val rest = left - gap
        val first = rest.firstOrNull() ?: return false
        val seen = mutableSetOf(first)
        val stack = ArrayDeque(listOf(first))
        while (stack.isNotEmpty()) {
            val v = stack.removeLast()
            for (u in level.neighbors[v]) if (u in rest && seen.add(u)) stack += u
        }
        return seen.size < rest.size
    }

    private fun dirWord(level: Level, from: Int, to: Int): String {
        val a = level.tiles[from]
        val b = level.tiles[to]
        return when {
            b.x > a.x -> "right"
            b.x < a.x -> "left"
            b.y > a.y -> "down"
            else -> "up"
        }
    }

    private fun sideWord(level: Level, from: Int, tiles: List<Int>): String {
        val here = level.tiles[from]
        val dx = tiles.sumOf { level.tiles[it].x - here.x }.toFloat() / tiles.size
        val dy = tiles.sumOf { level.tiles[it].y - here.y }.toFloat() / tiles.size
        if (abs(dx) < 0.75f && abs(dy) < 0.75f) return "around you"
        return if (abs(dx) >= abs(dy)) {
            if (dx > 0) "to your right" else "to your left"
        } else {
            if (dy > 0) "below you" else "above you"
        }
    }
}
