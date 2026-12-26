package com.aegissoft.qcybutmod.core.bluetooth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BeaconIdentityTest {

    private val own = listOf("C4:AC:60:E2:6B:33", "84:AC:60:E2:6B:32")

    @Test
    fun matchesAnySharedAddressIgnoringCase() {
        assertTrue(BeaconIdentity.sharesAddress(listOf("11:11:11:11:11:11", "84:ac:60:e2:6b:32", null), own))
    }

    @Test
    fun rejectsAnotherHeadset() {
        assertFalse(BeaconIdentity.sharesAddress(listOf("C4:AC:60:AA:BB:CC", "84:AC:60:AA:BB:CD", null), own))
    }

    @Test
    fun emptyAndZeroAddressesNeverMatch() {
        assertFalse(BeaconIdentity.sharesAddress(listOf("", null, "00:00:00:00:00:00"), listOf("", null, "00:00:00:00:00:00")))
    }
}
