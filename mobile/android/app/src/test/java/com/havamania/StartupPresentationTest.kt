package com.havamania

import org.junit.Assert.*
import org.junit.Test

class StartupPresentationTest {
    @Test fun completedStartupDoesNotRestartItsPresentation() {
        val startup = StartupPresentationViewModel()
        assertFalse(startup.completed)
        assertEquals("splash", startup.initialScreen)
        startup.finish()
        assertTrue(startup.completed)
        assertEquals("main", startup.initialScreen)
        startup.finish()
        assertEquals("main", startup.initialScreen)
    }
    @Test fun aNewProcessDoesNotInheritTheOldCompletedPresentation() {
        val previous = StartupPresentationViewModel().apply { finish() }
        val fresh = StartupPresentationViewModel()
        assertTrue(previous.completed)
        assertFalse(fresh.completed)
        assertEquals("splash", fresh.initialScreen)
    }
}
