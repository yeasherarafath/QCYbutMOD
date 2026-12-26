package com.aegissoft.qcybutmod.core.bluetooth

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RcspBatteryTest {

    private fun hex(text: String) = text.replace(" ", "").chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    private fun battery(text: String) =
        RcspBattery.Assembler().append(hex(text)).mapNotNull(RcspBattery::batteryBytes).singleOrNull()

    @Test
    fun queriesMatchPublishedFrames() {
        // Captured from a MeloBuds N20 Pro (OpenRCSP-SDK test vectors).
        assertArrayEquals(hex("fedcbac0ff000405fe012fef"), RcspBattery.tunnelQuery(5))
        // MeloBuds N50 protocol notes.
        assertArrayEquals(hex("fedcbac0c100050100000001ef"), RcspBattery.advInfoQuery(1))
    }

    @Test
    fun readsTunnelReply() {
        assertArrayEquals(hex("6464c6"), battery("fedcba 00 ff 0007 00 01 2f 03 6464c6 ef"))
    }

    @Test
    fun readsAdvInfoReplyAfterOtherAttributes() {
        assertArrayEquals(hex("d04b3c"), battery("fedcba 00 c1 000a 00 01 02 05 01 04 00 d04b3c ef"))
    }

    @Test
    fun acceptsUnsolicitedTunnelPush() {
        assertArrayEquals(hex("646400"), battery("fedcba 80 ff 0006 0c 2f 03 646400 ef"))
    }

    @Test
    fun ignoresErrorsOtherItemsAndBadLengths() {
        assertNull(battery("fedcba 00 ff 0007 01 01 2f 03 646446 ef"))
        assertNull(battery("fedcba 00 ff 0007 00 01 30 03 02020b ef"))
        assertNull(battery("fedcba 00 ff 0007 00 01 2f 04 646446 ef"))
        assertNull(battery("fedcba 00 c1 0005 00 01 09 00 64 ef"))
        assertNull(battery("fedcba 00 ff 0000 ef"))
    }

    @Test
    fun reassemblesSplitAndMergedNotifications() {
        val frame = hex("fedcba 00 ff 0007 00 01 2f 03 646446 ef")
        val assembler = RcspBattery.Assembler()
        assertTrue(assembler.append(hex("00ff") + frame.copyOfRange(0, 6)).isEmpty())
        val frames = assembler.append(frame.copyOfRange(6, frame.size) + frame)
        assertEquals(2, frames.size)
        frames.forEach { assertArrayEquals(hex("646446"), RcspBattery.batteryBytes(it)) }
    }

    @Test
    fun recoversFromGarbageAndByteByByteInput() {
        val stream = hex("fedcba 00 ff ffff 01") + hex("fedcba 00 ff 0002 00 01 aa") +
            hex("fedcba 00 ff 0007 00 01 2f 03 646446 ef")
        val assembler = RcspBattery.Assembler()
        val found = stream.flatMap { assembler.append(byteArrayOf(it)) }.mapNotNull(RcspBattery::batteryBytes)
        assertEquals(1, found.size)
        assertArrayEquals(hex("646446"), found.single())
    }
}
