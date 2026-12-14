package com.itsrobocon.betteryou.feature_core

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UndoWindowTest {
    @Test
    fun idIsUndoableUntilFiveSeconds() = runTest {
        val window = UndoWindow()
        window.open(1L, this)
        window.open(2L, this)
        window.close(2L)
        advanceTimeBy(4_900)
        assertEquals(setOf(1L), window.ids.value)
        advanceTimeBy(100)
        runCurrent()
        assertEquals(emptySet<Long>(), window.ids.value)
    }

    @Test
    fun reopeningAfterCloseRestartsTheWindow() = runTest {
        val window = UndoWindow()
        window.open(1L, this)
        advanceTimeBy(2_000)
        window.close(1L)
        advanceTimeBy(1_000)
        window.open(1L, this)
        advanceTimeBy(4_900) // t = 7.9s: the first timer (t = 5s) must not have closed it
        assertEquals(setOf(1L), window.ids.value)
        advanceTimeBy(100)
        runCurrent()
        assertEquals(emptySet<Long>(), window.ids.value)
    }
}
