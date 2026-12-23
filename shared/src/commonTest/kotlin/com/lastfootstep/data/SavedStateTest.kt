package com.lastfootstep.data

import com.lastfootstep.game.Attempt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SavedStateTest {
    @Test
    fun walksRoundTrip() {
        val w = SavedWalk(-12345, listOf(0, 4, 5), Attempt(hints = 1, undos = 7, restarts = 2, full = 1), fails = 3)
        assertEquals(w, SavedWalk.decode(w.encode()))
        assertNull(SavedWalk.decode(""))
        assertNull(SavedWalk.decode("1,2,3|0"))
        assertNull(SavedWalk.decode("1,2,3,4,5,6|0,x"))
        val hinted = w.copy(hintRoute = listOf(0, 4, 5, 6), hintGlow = setOf(6, 9))
        assertEquals(hinted, SavedWalk.decode(hinted.encode()))
    }

    @Test
    fun walksSavedByOlderVersionsStillLoad() {
        assertEquals(SavedWalk(1, listOf(0, 1), Attempt(hints = 2, undos = 3, restarts = 4, full = 5), 6), SavedWalk.decode("1,2,3,4,5,6|0,1"))
    }

    @Test
    fun aHintIsRememberedAtTheStart() {
        assertFalse(SavedWalk(1, listOf(0), Attempt(undos = 2, restarts = 1), 0).worthKeeping)
        assertTrue(SavedWalk(1, listOf(0), Attempt(hints = 1, full = 1, restarts = 1), 0).worthKeeping)
        assertTrue(SavedWalk(1, listOf(0, 1), Attempt(), 0).worthKeeping)
    }

    @Test
    fun streakGrowsAndForgivesOneDayAWeek() {
        val s = Streak(lastDay = 100, count = 5, best = 5, freezeWeek = -1)
        assertEquals(Streak(101, 6, 6, -1), s.cleared(101))
        assertEquals(Streak(102, 6, 6, 14), s.cleared(102))
        assertEquals(Streak(102, 1, 5, 14), s.copy(freezeWeek = 14).cleared(102))
        assertEquals(Streak(103, 1, 5, -1), s.cleared(103))
        assertNull(s.cleared(100))
    }

    @Test
    fun flyingWestKeepsTheStreak() {
        val s = Streak(lastDay = 100, count = 5, best = 5, freezeWeek = -1)
        assertNull(s.cleared(99))
        assertEquals(DailyStatus(true, 5), DailyStatus.of(100, 5, -1, 99))
        // A clock that was far ahead and got corrected doesn't freeze the streak.
        assertEquals(Streak(90, 1, 5, -1), s.cleared(90))
    }

    @Test
    fun aDailyOpenedBeforeMidnightCounts() {
        assertTrue(Streak.counts(100, today = 100, openedOnDay = true))
        assertTrue(Streak.counts(100, today = 101, openedOnDay = true))
        assertFalse(Streak.counts(100, today = 101, openedOnDay = false))
        assertFalse(Streak.counts(100, today = 102, openedOnDay = true))
    }

    @Test
    fun dailyStatusFollowsTheStreakRules() {
        assertEquals(DailyStatus(true, 4), DailyStatus.parse("100,4,9,-1", 100))
        assertEquals(DailyStatus(false, 4), DailyStatus.parse("100,4,9,-1", 101))
        assertEquals(DailyStatus(false, 4), DailyStatus.parse("100,4,9,-1", 102))
        assertEquals(DailyStatus(false, 0), DailyStatus.parse("100,4,9,14", 102))
        assertEquals(DailyStatus(false, 0), DailyStatus.parse("100,4,9,-1", 103))
        assertEquals(DailyStatus(false, 0), DailyStatus.parse(null, 100))
    }
}
