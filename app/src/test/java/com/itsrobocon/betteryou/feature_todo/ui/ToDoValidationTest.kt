package com.itsrobocon.betteryou.feature_todo.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ToDoValidationTest {
    @Test
    fun emptyRewardIsOptionalAndMeansZero() {
        assertNull(toDoCoinRewardError(""))
        assertEquals(0, toDoCoinRewardOrZero(""))
    }

    @Test
    fun validRewardsAreAccepted() {
        assertNull(toDoCoinRewardError("1"))
        assertNull(toDoCoinRewardError("1000000"))
        assertEquals(25, toDoCoinRewardOrZero("25"))
    }

    @Test
    fun invalidRewardsAreRejected() {
        listOf("0", "-5", "abc", "1.5", "1000001", " ").forEach {
            assertNotNull("reward '$it'", toDoCoinRewardError(it))
        }
    }
}
