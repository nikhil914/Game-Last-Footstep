package com.lastfootstep.ui

import com.lastfootstep.game.Attempt
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NavTest {
    private val walk = PausedWalk(path = listOf(0, 1, 2), attempt = Attempt(undos = 1))

    @AfterTest
    fun backToMap() {
        while (Nav.canGoBack) Nav.back()
    }

    @Test
    fun walkSurvivesATripToSettings() {
        Nav.go(Screen.Play(3))
        Nav.openSettings(walk)
        assertEquals(Screen.Settings, Nav.current)
        Nav.back()
        assertEquals(Screen.Play(3), Nav.current)
        assertEquals(walk, Nav.takePaused())
        assertNull(Nav.takePaused())
    }

    @Test
    fun leavingTheLevelDropsTheWalk() {
        Nav.go(Screen.Play(3))
        Nav.openSettings(walk)
        Nav.back()
        Nav.back()
        Nav.go(Screen.Play(3))
        assertNull(Nav.takePaused())
    }

    @Test
    fun nextLevelStartsFresh() {
        Nav.go(Screen.Play(3))
        Nav.openSettings(walk)
        Nav.back()
        Nav.replace(Screen.Play(4))
        assertNull(Nav.takePaused())
    }
}
