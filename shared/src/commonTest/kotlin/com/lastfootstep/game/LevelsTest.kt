package com.lastfootstep.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LevelsTest {

    @Test
    fun everyLevelPassesParityAndIsSolvable() {
        for (level in Levels.all) {
            assertTrue(Solver.parityOk(level), "Level ${level.number} fails the parity check")
            val route = assertNotNull(Solver.solveFrom(level), "Level ${level.number} has no solution")
            assertEquals(level.steps, route.size)
            assertEquals(level.size, route.toSet().size)
            assertEquals(level.exit, route.last())
            route.zipWithNext().forEach { (a, b) -> assertTrue(b in level.neighbors[a]) }
        }
    }

    @Test
    fun solutionCountsMatchTheDesign() {
        // Two routes on a few early rooms, and on 71-72, whose loop can be walked either way round.
        val two = setOf(4, 8, 9, 13, 14, 71, 72)
        val expected = Levels.all.map { if (it.number in two) 2 else 1 }
        assertEquals(expected, Levels.all.map { Solver.countSolutions(it) })
    }

    @Test
    fun boardsAreAllDifferentAndEachPlateHasItsWorld() {
        assertEquals(Levels.all.size, Levels.all.map { it.rows }.toSet().size)
        fun twists(range: IntRange) = range.map { Levels.all[it - 1].twists }
        assertTrue(twists(17..24).all { it == setOf(Twist.Numbers) })
        assertTrue(twists(30..39).all { it == setOf(Twist.OneWay) })
        assertTrue(twists(51..60).all { it == setOf(Twist.Ice) })
        assertTrue(twists(71..80).all { Twist.Double in it })
        assertTrue(twists(91..99).all { it.size == 4 })
    }

    @Test
    fun levelNumbersAreInOrder() {
        assertEquals((1..Levels.all.size).toList(), Levels.all.map { it.number })
    }

    @Test
    fun parityRejectsImpossibleLevel() {
        // 2x2 room: start and exit on the same colour with an even tile count.
        val bad = Level(0, "bad", "", listOf("S#", "#E"))
        assertFalse(Solver.parityOk(bad))
        assertNull(Solver.solveFrom(bad))
    }
}

class GameTest {
    private val loop = Levels.all[2] // S## / E##

    @Test
    fun steppingOnExitEarlyFails() {
        val g = Game(loop).move(Dir.Down)
        assertEquals(Status.EarlyExit, g.status)
        assertEquals(4, g.remaining)
    }

    @Test
    fun takingTheLongWayWins() {
        var g = Game(loop)
        for (d in listOf(Dir.Right, Dir.Right, Dir.Down, Dir.Left, Dir.Left)) g = g.move(d)
        assertEquals(Status.Won, g.status)
    }

    @Test
    fun tilesBehindDisappearAndBlockMoves() {
        val g = Game(loop).move(Dir.Right)
        assertTrue(g.isGone(loop.start))
        assertEquals(g, g.move(Dir.Left)) // cannot step back onto a gone tile
    }

    @Test
    fun undoRestoresTheTile() {
        val g = Game(loop).move(Dir.Right).undo()
        assertEquals(listOf(loop.start), g.path)
        assertFalse(g.isGone(loop.start))
    }

    @Test
    fun gettingStuckIsDetected() {
        val room = Levels.all[3] // S## / ### / ##E
        var g = Game(room)
        for (d in listOf(Dir.Right, Dir.Down, Dir.Right, Dir.Up)) g = g.move(d)
        // Now on the top-right tile; both neighbours are gone.
        assertEquals(Status.Stuck, g.status)
        assertTrue(g.moves.isEmpty())
    }

    @Test
    fun hintFollowsAWinningRouteAndReportsDeadEnds() {
        var g = Game(loop)
        while (g.status == Status.Playing) g = g.moveTo(assertNotNull(g.hint()))
        assertEquals(Status.Won, g.status)

        val room = Levels.all[3]
        // From (1,1) after S->(1,0)->(1,1): left column and right column are split; no route.
        val dead = Game(room).move(Dir.Right).move(Dir.Down)
        assertNull(dead.hint())
    }
}

class SpecialsTest {
    @Test
    fun everySpecialIsSolvableWithFewRoutes() {
        assertEquals(10, Specials.all.size)
        assertEquals((1..Specials.all.size).toList(), Specials.all.map { it.number })
        val counts = Specials.all.map { Solver.countSolutions(it) }
        assertEquals(listOf(1, 1, 1, 1, 2, 1, 1, 1, 1, 1), counts)
        for (level in Specials.all) assertTrue(Solver.parityOk(level), "Special ${level.number} fails parity")
    }
}
