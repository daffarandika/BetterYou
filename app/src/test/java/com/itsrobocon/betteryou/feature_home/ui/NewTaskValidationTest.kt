package com.itsrobocon.betteryou.feature_home.ui

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class NewTaskValidationTest {

    @Test
    fun blankTitle_isError() {
        listOf("", "   ").forEach { assertNotNull("title '$it'", newTaskNameError(it)) }
    }

    @Test
    fun blankDescription_isError() {
        listOf("", "   ").forEach { assertNotNull("description '$it'", newTaskDescriptionError(it)) }
        assertNull(newTaskDescriptionError("Pray 5 times"))
    }

    @Test
    fun coinThatIsNotAPositiveInt_isError() {
        listOf("", "0", "-3", "abc", "99999999999").forEach {
            assertNotNull("coin '$it'", newTaskCoinRewardError(it))
        }
    }

    @Test
    fun coinIsLimitedToOneMillion() {
        assertNull(newTaskCoinRewardError("1"))
        assertNull(newTaskCoinRewardError("1000000"))
        assertNotNull(newTaskCoinRewardError("1000001"))
        assertNotNull(newTaskCoinRewardError("2147483647"))
    }

    @Test
    fun titleAndPositiveCoin_isValid() {
        assertNull(newTaskNameError("Solat"))
        assertNull(newTaskCoinRewardError("5"))
    }
}
