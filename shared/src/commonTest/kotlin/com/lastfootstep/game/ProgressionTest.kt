package com.lastfootstep.game

import com.lastfootstep.ui.food.Food
import com.lastfootstep.ui.theme.Worlds
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProgressionTest {

    @Test
    fun starsFollowTheRules() {
        val level = Levels.all[10]
        assertEquals(3, Stars.of(level, Attempt()))
        assertEquals(3, Stars.of(level, Attempt(undos = Stars.undoAllowance(level))))
        assertEquals(2, Stars.of(level, Attempt(undos = Stars.undoAllowance(level) + 1)))
        assertEquals(2, Stars.of(level, Attempt(restarts = 1)))
        assertEquals(1, Stars.of(level, Attempt(hints = 1)))
    }

    @Test
    fun unlockWindowKeepsThreeUnclearedLevelsOpen() {
        val none = Unlocks.unlocked(List(10) { 0 })
        assertEquals(listOf(true, true, true, false), none.take(4))
        val some = Unlocks.unlocked(listOf(3, 0, 2, 0, 0, 0, 0))
        assertEquals(listOf(true, true, true, true, true, false, false), some)
    }

    @Test
    fun everyLevelHasItsOwnFoodAndWorld() {
        // The first 50 levels each serve their own food; levels 51-100 serve them again in order.
        val foods = Food.levelFoods.size
        assertEquals(50, foods)
        assertEquals(foods, (0 until foods).map { Food.forLevel(it) }.toSet().size)
        for (i in foods until Levels.all.size) assertEquals(Food.forLevel(i - foods), Food.forLevel(i))
        assertEquals(6, Food.entries.count { it.isDessert })
        val covered = Worlds.all.flatMap { it.levels.toList() }
        assertEquals(Levels.all.indices.toList(), covered)
        // The first six worlds each have their own dessert; later worlds reuse them.
        assertEquals(6, Worlds.all.take(6).map { it.dessert }.toSet().size)
    }

    @Test
    fun rewindFindsTheLastGoodStep() {
        // Level 3 (loop): stepping straight onto the exit is an early exit.
        val level = Levels.all[2]
        val bad = Game(level).moveTo(level.exit)
        assertEquals(Status.EarlyExit, bad.status)
        assertEquals(1, bad.lastGoodLength())
        assertEquals(level.size - 2, bad.leftBehind().size)
    }

    @Test
    fun strandedTilesSpotCutOffPlates() {
        val level = Levels.all[3] // S## / ### / ##E
        val fresh = Game(level)
        assertTrue(fresh.strandedTiles().isEmpty())
        // S(0)->1->4 cuts off tile 2 (top-right corner) into a dead end
        val g = fresh.moveTo(1).moveTo(4)
        assertTrue(2 in g.strandedTiles())
    }

    @Test
    fun dailyLevelsAreDeterministicAndSolvable() {
        val day = Daily.dayNumber(2026, 12, 5)
        assertEquals(20792, day)
        for (d in day until day + 5) {
            val a = Daily.level(d)
            val b = Daily.level(d)
            assertEquals(a.rows, b.rows)
            assertTrue(a.size >= 15, "day $d too small: ${a.size}")
            assertTrue(Solver.parityOk(a))
            val route = Solver.solveFrom(a)
            assertTrue(route != null && route.size == a.size, "day $d unsolvable")
        }
        assertFalse(Daily.level(day).rows == Daily.level(day + 1).rows)
    }
}
