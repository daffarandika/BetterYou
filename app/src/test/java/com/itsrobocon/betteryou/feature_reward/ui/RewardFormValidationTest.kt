package com.itsrobocon.betteryou.feature_reward.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RewardFormValidationTest {

    @Test
    fun blankName_isError() {
        listOf("", "  ").forEach { assertNotNull("name '$it'", validateRewardForm(it, "5").name) }
    }

    @Test
    fun priceOutsideOneToMillion_isError() {
        listOf("", "0", "-1", "abc", "1000001").forEach {
            assertNotNull("price '$it'", validateRewardForm("Movie", it).price)
        }
    }

    @Test
    fun validForm_hasNoErrors() {
        assertTrue(validateRewardForm("Movie", "1").isValid)
        assertTrue(validateRewardForm("Movie", "1000000").isValid)
    }

    @Test
    fun errorsAreReportedPerField() {
        val e = validateRewardForm("", "5")
        assertFalse(e.isValid)
        assertNull(e.price)
        assertEquals("Name cannot be empty", e.name)
    }
}
