package com.example.yodabia.data.ble

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YodaPayloadParserTest {

    @Test
    fun `parses real Yoda0 sample payload accurately`() {
        // C0 06 25 F8 13 88 00 00 25 00 00 00 00 00 00
        val payload = byteArrayOf(
            0xC0.toByte(), 0x06,
            0x25, 0xF8.toByte(),
            0x13, 0x88.toByte(),
            0x00, 0x00,
            0x25,
            0x00, 0x00, 0x00, 0x00, 0x00, 0x00
        )

        val packet = YodaPayloadParser.parse(payload, timestampMs = 1000L)
        assertNotNull(packet)
        assertEquals(97.20, packet!!.weightKg, 0.001)
        assertEquals(500.0, packet.impedanceOhm, 0.001)
        assertEquals(0x06, packet.statusFlag)
        assertEquals(37, packet.firmwareVersion)
    }

    @Test
    fun `rejects payload without 0xC0 signature`() {
        val payload = byteArrayOf(0xB0.toByte(), 0x06, 0x25, 0xF8.toByte(), 0x13, 0x88.toByte(), 0, 0, 0x25)
        assertNull(YodaPayloadParser.parse(payload))
    }

    @Test
    fun `stabilizer requires 3 consecutive identical packets and dedupes within 60s`() {
        val stabilizer = YodaReadingStabilizer(requiredConsecutivePackets = 3, autoSaveDedupeWindowMs = 60_000L)
        val p1 = YodaRawPacket(97.20, 500.0, 0x04, 37, "C0 04 ...", 1000L)
        val p2 = YodaRawPacket(97.20, 500.0, 0x06, 37, "C0 06 ...", 1200L)
        val p3 = YodaRawPacket(97.20, 500.0, 0x06, 37, "C0 06 ...", 1400L)

        assertNull(stabilizer.onPacket(p1))
        assertNull(stabilizer.onPacket(p2))
        val stabilized = stabilizer.onPacket(p3)
        assertNotNull(stabilized)

        assertTrue(stabilizer.shouldAutoSave(stabilized!!))
        assertFalse(stabilizer.shouldAutoSave(stabilized.copy(timestampMs = 30_000L)))
        assertTrue(stabilizer.shouldAutoSave(stabilized.copy(timestampMs = 65_000L)))
    }
}
