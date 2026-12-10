package com.lastfootstep.data

import com.lastfootstep.data.UpdatePolicy.Declined
import com.lastfootstep.data.UpdatePolicy.Flow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UpdatePolicyTest {
    private fun choose(
        available: Boolean = true,
        versionCode: Int = 14,
        priority: Int = 0,
        flexible: Boolean = true,
        immediate: Boolean = true,
        declined: Declined? = null,
        today: Int = 100,
    ) = UpdatePolicy.choose(available, versionCode, priority, flexible, immediate, declined, today)

    @Test
    fun nothingWhenNoUpdate() {
        assertEquals(Flow.None, choose(available = false))
        assertEquals(Flow.None, choose(available = false, priority = 5))
    }

    @Test
    fun normalUpdateIsFlexible() {
        assertEquals(Flow.Flexible, choose())
        assertEquals(Flow.Flexible, choose(priority = 3))
    }

    @Test
    fun criticalUpdateIsImmediateWhenAllowed() {
        assertEquals(Flow.Immediate, choose(priority = 4))
        assertEquals(Flow.Immediate, choose(priority = 5, declined = Declined(14, 100)))
        assertEquals(Flow.Flexible, choose(priority = 5, immediate = false))
    }

    @Test
    fun nothingWhenNoFlowAllowed() {
        assertEquals(Flow.None, choose(flexible = false, immediate = false, priority = 5))
        assertEquals(Flow.None, choose(flexible = false))
    }

    @Test
    fun declinedVersionWaitsThreeDays() {
        assertEquals(Flow.None, choose(declined = Declined(14, 100), today = 100))
        assertEquals(Flow.None, choose(declined = Declined(14, 98), today = 100))
        assertEquals(Flow.Flexible, choose(declined = Declined(14, 97), today = 100))
    }

    @Test
    fun newerVersionIsOfferedRightAway() {
        assertEquals(Flow.Flexible, choose(versionCode = 15, declined = Declined(14, 100)))
    }

    @Test
    fun declinedRoundTrips() {
        val d = Declined(14, 20431)
        assertEquals(d, UpdatePolicy.decode(UpdatePolicy.encode(d)))
        assertNull(UpdatePolicy.decode(null))
        assertNull(UpdatePolicy.decode(""))
        assertNull(UpdatePolicy.decode("14"))
        assertNull(UpdatePolicy.decode("a:b"))
    }
}
