package com.itsrobocon.betteryou.feature_home.ui

import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class TodayEpochDaysTest {

    @Test
    fun emitsTheNewDayOnceAfterMidnight() = runBlocking {
        val clockReadings = ArrayDeque(listOf(100L, 100L, 100L, 101L, 101L, 102L))

        val days = todayEpochDays(today = { clockReadings.removeFirst() }, checkEveryMs = 1)
            .take(3)
            .toList()

        assertEquals(listOf(100L, 101L, 102L), days)
    }
}
