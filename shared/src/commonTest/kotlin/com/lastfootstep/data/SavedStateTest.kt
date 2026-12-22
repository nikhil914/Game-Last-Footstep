package com.lastfootstep.data

import com.lastfootstep.game.Attempt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SavedStateTest {
    @Test
    fun walksRoundTrip() {
        val w = SavedWalk(-12345, listOf(0, 4, 5), Attempt(hints = 1, undos = 7, restarts = 2, full = 1), fails = 3)
        assertEquals(w, SavedWalk.decode(w.encode()))
        assertNull(SavedWalk.decode(""))
        assertNull(SavedWalk.decode("1,2,3|0"))
        assertNull(SavedWalk.decode("1,2,3,4,5,6|0,x"))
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
