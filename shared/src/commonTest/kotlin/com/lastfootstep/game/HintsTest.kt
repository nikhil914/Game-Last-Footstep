package com.lastfootstep.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HintsTest {
    private val loop = Levels.all[2] // S## / E##

    @Test
    fun sha256MatchesKnownVectors() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", HintCodes.sha256Hex("abc"))
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", HintCodes.sha256Hex(""))
        val long = "abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq"
        assertEquals("248d6a61d20638b8e5c026930c3e6039a33ce45964ff2167f6ecedd419db06c1", HintCodes.sha256Hex(long))
    }

    @Test
    fun wrongCodesAreRejected() {
        assertNull(HintCodes.indexOf("AAAAAAAAA"))
        assertNull(HintCodes.indexOf("short"))
        assertEquals("AB12CD34E", HintCodes.normalize(" ab12-cd34 e"))
    }

    @Test
    fun nudgePointsAtTheNextPlate() {
        val h = assertNotNull(Hints.make(Game(loop), HintTier.Nudge))
        assertEquals(1, h.next)
        assertEquals("Step right.", h.text)
    }

    @Test
    fun fullHintTrailIsTheRestOfAWinningRoute() {
        val level = Levels.all[20]
        val h = assertNotNull(Hints.make(Game(level), HintTier.Full))
        var g = Game(level)
        for (t in h.trail) g = g.moveTo(t)
        assertEquals(Status.Won, g.status)
    }

    @Test
    fun undoingBackOntoAHintedRouteBringsItBack() {
        val route = listOf(0, 1, 2, 5)
        assertEquals(listOf(2, 5), Hints.ahead(route, listOf(0, 1)))
        assertEquals(emptyList(), Hints.ahead(route, listOf(0, 3)))
        assertEquals(listOf(1, 2, 5), Hints.ahead(route, listOf(0)))
        assertEquals(emptyList(), Hints.ahead(route, route))
        assertEquals(emptyList(), Hints.ahead(emptyList(), listOf(0)))
    }

    @Test
    fun restartCostsAsManyUndosAsStepsTaken() {
        val g = Game(loop)
        assertEquals(0, g.undosToStart)
        assertEquals(2, g.move(Dir.Right).move(Dir.Right).undosToStart)
    }

    @Test
    fun ideaHintGlowsSomething() {
        for (i in listOf(2, 12, 20, 40)) {
            val h = assertNotNull(Hints.make(Game(Levels.all[i]), HintTier.Idea))
            assertTrue(h.glow.isNotEmpty() && h.text.isNotBlank(), "level ${i + 1}")
        }
    }

    @Test
    fun deadEndsGiveNoHint() {
        val dead = Game(Levels.all[3]).move(Dir.Right).move(Dir.Down)
        assertNull(Hints.make(dead, HintTier.Idea))
    }

    @Test
    fun costsGrowWithTheHint() {
        assertTrue(HintTier.Nudge.cost < HintTier.Idea.cost && HintTier.Idea.cost < HintTier.Full.cost)
    }
}
