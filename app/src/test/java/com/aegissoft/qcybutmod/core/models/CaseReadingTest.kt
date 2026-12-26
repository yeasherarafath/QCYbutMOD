package com.aegissoft.qcybutmod.core.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CaseReadingTest {

    private val now = 1_800_000_000_000L

    @Test
    fun gattZeroCaseByteIsNotAReading() {
        assertNull(CaseReading.fromGatt(byteArrayOf(0x64, 0x64, 0x00), now))
        assertNull(CaseReading.fromGatt(byteArrayOf(0x64, 0x64), now))
        assertNull(CaseReading.fromGatt(byteArrayOf(0x64, 0x64, 0x80.toByte()), now))
        assertNull(CaseReading.fromGatt(byteArrayOf(0x64, 0x64, 0x7F), now))
    }

    @Test
    fun gattCaseByteIsDecoded() {
        assertEquals(CaseReading(70, false, now), CaseReading.fromGatt(byteArrayOf(0x64, 0x64, 0x46), now))
        assertEquals(CaseReading(70, true, now), CaseReading.fromGatt(byteArrayOf(0x64, 0x64, 0xC6.toByte()), now))
        assertEquals(CaseReading(100, false, now), CaseReading.fromGatt(byteArrayOf(0x64, 0x64, 0x65), now))
    }

    @Test
    fun beaconWithoutCaseIsNotAReading() {
        assertNull(CaseReading.fromBeacon(QcyBatteryInfo(leftLevel = 50), now))
        assertEquals(CaseReading(55, true, now), CaseReading.fromBeacon(QcyBatteryInfo(caseLevel = 55, isCaseCharging = true), now))
    }

    @Test
    fun storedValueRoundTripsAndRejectsGarbage() {
        val reading = CaseReading(42, true, now)
        assertEquals(reading, CaseReading.decode(reading.encode()))
        listOf(null, "", "42", "0|true|1", "101|true|1", "42|yes|1", "42|true|x", "42|true|0", "42|true|1|9").forEach {
            assertNull(it, CaseReading.decode(it))
        }
    }

    @Test
    fun identicalReadingsAreThrottled() {
        val old = CaseReading(42, false, now)
        assertFalse(old.isWorthReplacing(CaseReading(42, false, now + 15_000)))
        assertTrue(old.isWorthReplacing(CaseReading(42, false, now + 60_000)))
        assertTrue(old.isWorthReplacing(CaseReading(41, false, now + 15_000)))
        assertTrue(old.isWorthReplacing(CaseReading(42, true, now + 15_000)))
    }

    @Test
    fun caseStaysVisibleAfterDisconnectWithItsAge() {
        val reading = CaseReading(70, false, now)
        val gone = QcyDeviceState(isConnected = false, lastCase = reading)
        assertEquals(70, gone.displayCaseLevel)
        assertEquals("70%", gone.caseText(now + 1_000))
        val later = now + 10 * 60_000
        assertEquals("70% (${reading.timeText(later)})", gone.caseText(later))
    }

    @Test
    fun unknownCaseIsNeverInvented() {
        assertEquals("--", QcyDeviceState(isConnected = true).caseText(now))
        assertEquals(-1, QcyDeviceState(battery = QcyBatteryInfo(caseLevel = 70)).displayCaseLevel)
    }

    @Test
    fun estimateIsMarkedAndNeverReplacesARealReading() {
        val estimate = CaseEstimate(usedPercent = 30.0, isCalibrated = true)
        assertEquals("~70%", QcyDeviceState(caseEstimate = estimate).caseText(now))
        assertEquals("50%", QcyDeviceState(caseEstimate = estimate, lastCase = CaseReading(50, false, now)).caseText(now))
    }

    @Test
    fun liveLevelWinsWhileConnected() {
        val state = QcyDeviceState(
            isConnected = true,
            battery = QcyBatteryInfo(caseLevel = 60),
            lastCase = CaseReading(70, false, now)
        )
        assertEquals(60, state.displayCaseLevel)
    }
}
