package com.lastfootstep.game

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SpecialPlatesTest {
    private fun level(vararg rows: String) = Level(0, "t", "", rows.toList())

    @Test
    fun numbersOpenInOrder() {
        val g = Game(level("S1#", "2#E"))
        assertEquals(listOf(1), g.moves)
        assertEquals(1, g.nextCourse)
        val after = g.move(Dir.Right)
        assertEquals(2, after.nextCourse)
        assertEquals(1, g.nextCourse)
        assertEquals(0, Game(level("S#", "E#")).nextCourse)
    }

    @Test
    fun oneWayPlatesOnlyLetGoOneWay() {
        val l = level("Sv#", "###", "E##")
        val g = Game(l).move(Dir.Right)
        assertEquals(listOf(assertNotNull(l.indexAt(Pos(1, 1)))), g.moves)
        assertEquals(g, g.move(Dir.Right))
    }

    @Test
    fun iceSlidesUntilSomethingStopsNom() {
        val l = level("S~~#", "E###")
        val slid = Game(l).move(Dir.Right)
        assertEquals(listOf(0, 1, 2, 3), slid.path)
        assertEquals(Game(l), slid.undo())
        assertEquals(Status.Won, slid.move(Dir.Down).move(Dir.Left).move(Dir.Left).move(Dir.Left).status)
        // At the table's edge Nom stops on the ice and can turn.
        val edge = Game(level("S~", "E#")).move(Dir.Right)
        assertEquals(listOf(0, 1), edge.path)
        assertEquals(listOf(3), edge.moves)
    }

    @Test
    fun doublePlatesTakeTwoVisits() {
        val l = level("##.", "#DE", ".S.")
        val d = assertNotNull(l.indexAt(Pos(1, 1)))
        var g = Game(l).move(Dir.Up)
        assertEquals(1, g.servingsLeft(d))
        g = g.move(Dir.Left)
        assertFalse(g.isGone(d))
        g = g.move(Dir.Up).move(Dir.Right).move(Dir.Down)
        assertEquals(d, g.current)
        assertEquals(1, g.remaining)
        g = g.move(Dir.Right)
        assertEquals(Status.Won, g.status)
        assertTrue(g.isGone(d))
        assertEquals(l.steps, g.path.size)
        assertEquals(2, Solver.countSolutions(l))
    }

    @Test
    fun hintsWalkEveryTwistToTheEnd() {
        for (n in listOf(17, 24, 30, 39, 51, 60, 71, 79, 91, 99)) {
            val level = Levels.all[n - 1]
            var g = Game(level)
            while (g.status == Status.Playing) {
                assertTrue(g.strandedTiles().isEmpty(), "level $n marks a plate on the winning route")
                assertNotNull(Hints.make(g, HintTier.Idea), "level $n")
                g = g.moveTo(assertNotNull(g.hint(), "level $n"))
            }
            assertEquals(Status.Won, g.status, "level $n")
            while (g.path.size > 1) g = g.undo()
            assertEquals(Game(level), g)
        }
    }

    @Test
    fun replayRejectsWalksThatDontFit() {
        val l = level("S~~#", "E###")
        assertEquals(listOf(0, 1, 2, 3, 7), Game.replay(l, listOf(0, 1, 2, 3, 7))?.path)
        assertNull(Game.replay(l, listOf(0, 1)), "stopped in the middle of a slide")
        assertNull(Game.replay(l, listOf(0, 2)))
        assertNull(Game.replay(l, listOf(3)))
        assertNull(Game.replay(l, emptyList()))
    }

    @Test
    fun generatedBoardsAlwaysHaveARoute() {
        val rnd = Random(7)
        repeat(60) {
            val l = Boards.make(Boards.Spec(5, 5, 8, numbers = 2, oneWay = 3, ice = 3, doubles = 1), rnd, 0, "t")
            assertTrue(Solver.parityOk(l))
            assertEquals(l.steps, assertNotNull(Solver.solveFrom(l), l.rows.joinToString("/")).size)
        }
    }
}

class FriendBoardsTest {
    @Test
    fun codesRoundTripAndCatchTypos() {
        for (b in listOf(FriendBoard(0, 0, 0), FriendBoard(77_777, 5, 1), FriendBoard(FriendBoards.SEEDS - 1, 63, 3))) {
            val code = FriendBoards.encode(b)
            assertEquals(b, FriendBoards.decode(code))
            assertEquals(b, FriendBoards.decode(code.lowercase().replace("-", " ")))
            val swapped = code.dropLast(1) + if (code.last() == '7') '8' else '7'
            assertNull(FriendBoards.decode(swapped))
        }
        assertNull(FriendBoards.decode("nope"))
        assertEquals(FriendBoard(1, 63, 3), FriendBoards.decode(FriendBoards.encode(FriendBoard(1, 200, 9))))
    }

    @Test
    fun codeIsFoundInAPastedMessage() {
        val b = FriendBoard(4242, 3, 0)
        assertEquals(b, FriendBoards.decode(FriendBoards.find(FriendBoards.shareText(b))))
    }

    @Test
    fun fewerHintsThenFewerUndosWins() {
        val b = FriendBoard(1, undos = 4, hints = 1)
        assertTrue(FriendBoards.beats(Attempt(hints = 0, undos = 30), b))
        assertTrue(FriendBoards.beats(Attempt(hints = 1, undos = 3), b))
        assertFalse(FriendBoards.beats(Attempt(hints = 1, undos = 4), b))
        assertTrue(FriendBoards.ties(Attempt(hints = 1, undos = 4), b))
    }

    @Test
    fun sameSeedSameBoard() {
        for (seed in 0 until 5) {
            val l = FriendBoards.level(seed)
            assertEquals(l.rows, FriendBoards.level(seed).rows)
            assertEquals(l.steps, Solver.solveFrom(l)?.size)
        }
    }
}
