package com.aegissoft.qcybutmod.core.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CaseEstimateTest {

    private fun full(level: Int = 100) = CaseEstimate().observe(level, level).markFull()

    private fun CaseEstimate.cycle(low: Int, high: Int = 100) = observe(low, low).observe(high, high)

    @Test
    fun unknownUntilUserConfirmsFullCase() {
        val estimate = CaseEstimate().observe(100, 100).cycle(10)
        assertEquals(CaseEstimate.UNKNOWN, estimate.level)
        assertFalse(estimate.needsReminder)
        assertEquals(100, estimate.markFull().level)
    }

    @Test
    fun threeFullRechargesEmptyTheCase() {
        var estimate = full()
        estimate = estimate.cycle(1)
        assertEquals(67, estimate.level)
        estimate = estimate.cycle(1)
        assertEquals(34, estimate.level)
        estimate = estimate.cycle(1).cycle(1)
        assertEquals(0, estimate.level)
    }

    @Test
    fun remindsAfterTwoFullRechargesOnlyOnce() {
        val afterOne = full().cycle(1)
        assertFalse(afterOne.needsReminder)
        val afterTwo = afterOne.cycle(1)
        assertTrue(afterTwo.needsReminder)
        assertFalse(afterTwo.copy(reminded = true).cycle(1).needsReminder)
        assertFalse(afterTwo.copy(reminded = true).markFull().reminded)
    }

    @Test
    fun drainingAndMissingReadingsUseNothing() {
        val estimate = full().observe(80, 80).observe(-1, 60).observe(0, 40).observe(75, 40)
        assertEquals(100, estimate.level)
        assertEquals(75, estimate.lastLeft)
    }

    @Test
    fun oneEarbudCostsHalf() {
        assertEquals(90, full().observe(40, 100).observe(100, 100).level)
    }

    @Test
    fun jitterIsIgnoredButSlowChargingCounts() {
        var jitter = full(50)
        repeat(50) { jitter = jitter.observe(51, 51).observe(50, 50) }
        assertEquals(100, jitter.level)
        var slow = full(40)
        for (level in 41..100) slow = slow.observe(level, level)
        assertEquals(80, slow.level)
    }

    @Test
    fun roundTripsAndRejectsGarbage() {
        val estimate = full().cycle(35)
        assertEquals(estimate, CaseEstimate.decode(estimate.encode()))
        listOf(null, "", "1|2", "NaN|1|1|true|false", "200|1|1|true|false", "1.0|101|1|true|false", "1.0|1|1|yes|false")
            .forEach { assertNull(it, CaseEstimate.decode(it)) }
    }
}
