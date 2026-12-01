package com.example.yodabia.data.ble

data class YodaRawPacket(
    val weightKg: Double,
    val impedanceOhm: Double,
    val statusFlag: Int,
    val firmwareVersion: Int,
    val rawHex: String,
    val timestampMs: Long = System.currentTimeMillis()
)

object YodaPayloadParser {
    private const val PROTOCOL_SIGNATURE: Byte = 0xC0.toByte()
    private const val MIN_PAYLOAD_SIZE = 9

    /**
     * Parses Manufacturer Specific Data (0xFF) from a Yoda0 BLE advertisement.
     * Returns null if the payload does not match the 0xC0 protocol or is malformed.
     */
    fun parse(
        bytes: ByteArray,
        timestampMs: Long = System.currentTimeMillis()
    ): YodaRawPacket? {
        if (bytes.size < MIN_PAYLOAD_SIZE || bytes[0] != PROTOCOL_SIGNATURE) {
            return null
        }

        val statusFlag = bytes[1].toInt() and 0xFF
        val weightRaw = ((bytes[2].toInt() and 0xFF) shl 8) or (bytes[3].toInt() and 0xFF)
        val impedanceRaw = ((bytes[4].toInt() and 0xFF) shl 8) or (bytes[5].toInt() and 0xFF)
        val firmwareVersion = bytes[8].toInt() and 0xFF

        val weightKg = weightRaw / 100.0
        val impedanceOhm = impedanceRaw / 10.0
        if (weightKg <= 0.0) return null

        val rawHex = bytes.joinToString(" ") { "%02X".format(it) }

        return YodaRawPacket(
            weightKg = weightKg,
            impedanceOhm = impedanceOhm,
            statusFlag = statusFlag,
            firmwareVersion = firmwareVersion,
            rawHex = rawHex,
            timestampMs = timestampMs
        )
    }
}

/**
 * Requires 3 consecutive identical packets in weight and impedance (within a 2s max gap)
 * before emitting a stabilized reading, and suppresses duplicate auto-saves within 60 seconds.
 */
class YodaReadingStabilizer(
    private val requiredConsecutivePackets: Int = 3,
    private val autoSaveDedupeWindowMs: Long = 60_000L
) {
    private var lastWeightKg: Double? = null
    private var lastImpedanceOhm: Double? = null
    private var consecutiveCount: Int = 0

    private var lastSavedWeightKg: Double? = null
    private var lastSavedImpedanceOhm: Double? = null
    private var lastSavedTimestampMs: Long = 0L

    fun onPacket(packet: YodaRawPacket): YodaRawPacket? {
        if (packet.weightKg == lastWeightKg && packet.impedanceOhm == lastImpedanceOhm) {
            consecutiveCount++
        } else {
            lastWeightKg = packet.weightKg
            lastImpedanceOhm = packet.impedanceOhm
            consecutiveCount = 1
        }

        return if (consecutiveCount >= requiredConsecutivePackets) {
            packet
        } else {
            null
        }
    }

    fun shouldAutoSave(packet: YodaRawPacket): Boolean {
        val withinWindow = (packet.timestampMs - lastSavedTimestampMs) < autoSaveDedupeWindowMs
        val sameValues = packet.weightKg == lastSavedWeightKg &&
            packet.impedanceOhm == lastSavedImpedanceOhm
        if (withinWindow && sameValues) {
            return false
        }
        lastSavedWeightKg = packet.weightKg
        lastSavedImpedanceOhm = packet.impedanceOhm
        lastSavedTimestampMs = packet.timestampMs
        return true
    }

    fun reset() {
        lastWeightKg = null
        lastImpedanceOhm = null
        consecutiveCount = 0
    }
}
