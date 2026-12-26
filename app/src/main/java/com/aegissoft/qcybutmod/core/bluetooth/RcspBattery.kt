package com.aegissoft.qcybutmod.core.bluetooth

import java.util.UUID

/**
 * Read-only battery support for JieLi-based QCY earbuds (MeloBuds N20 and similar), which expose
 * the RCSP service 0xA002 instead of the usual 0xA001.
 *
 * Frame: FE DC BA | flags | opcode | length (BE16) | body | EF
 * Reply body: status, sequence, payload.
 */
object RcspBattery {
    val SERVICE: UUID = UUID.fromString("0000a002-0000-1000-8000-00805f9b34fb")
    val WRITE_CHAR: UUID = UUID.fromString("00000001-0000-1000-8000-00805f9b34fb")
    val NOTIFY_CHAR: UUID = UUID.fromString("00000002-0000-1000-8000-00805f9b34fb")

    private const val FLAG_COMMAND = 0x80
    private const val COMMAND_WITH_REPLY = 0xC0
    private const val OP_GET_ADV_INFO = 0xC1
    private const val OP_QCY_TUNNEL = 0xFF
    private const val QCY_READ = 0xFE
    private const val QCY_BATTERY = 0x2F
    private const val ADV_TYPE_BATTERY = 0x00
    private const val HEADER_SIZE = 7
    private const val MAX_BUFFER = 4096

    class Frame(val flags: Int, val opcode: Int, val body: ByteArray) {
        val isAdvInfo: Boolean get() = opcode == OP_GET_ADV_INFO
    }

    /** Newer QCY firmware: battery item inside the QCY tunnel. */
    fun tunnelQuery(sequence: Int): ByteArray = command(OP_QCY_TUNNEL, sequence, QCY_READ, 0x01, QCY_BATTERY)

    /** Older JieLi firmware: battery attribute only (mask bit 0). */
    fun advInfoQuery(sequence: Int): ByteArray = command(OP_GET_ADV_INFO, sequence, 0x00, 0x00, 0x00, 0x01)

    /** Returns the raw [L, R, Case] bytes, or null when the frame carries no battery data. */
    fun batteryBytes(frame: Frame): ByteArray? {
        val isReply = frame.flags and FLAG_COMMAND == 0
        if (isReply && frame.body.firstOrNull()?.toInt() != 0) return null
        val payload = frame.body.drop(if (isReply) 2 else 1)
        return when (frame.opcode) {
            OP_QCY_TUNNEL -> tunnelBattery(payload)
            OP_GET_ADV_INFO -> advInfoBattery(payload)
            else -> null
        }?.takeIf { it.size >= 2 }?.toByteArray()
    }

    private fun tunnelBattery(payload: List<Byte>): List<Byte>? {
        if (payload.size < 2 || payload[0].toInt() != QCY_BATTERY) return null
        val params = payload.drop(2)
        return params.takeIf { it.size == payload[1].toInt() and 0xFF }
    }

    private fun advInfoBattery(payload: List<Byte>): List<Byte>? {
        var offset = 0
        while (offset + 1 < payload.size) {
            val length = payload[offset].toInt() and 0xFF
            val end = offset + 1 + length
            if (length == 0 || end > payload.size) return null
            if (payload[offset + 1].toInt() == ADV_TYPE_BATTERY) return payload.subList(offset + 2, end)
            offset = end
        }
        return null
    }

    private fun command(opcode: Int, sequence: Int, vararg payload: Int): ByteArray {
        val length = payload.size + 1
        val header = intArrayOf(
            0xFE, 0xDC, 0xBA, COMMAND_WITH_REPLY, opcode, length shr 8, length and 0xFF, sequence and 0xFF
        )
        return (header + payload + 0xEF).map { it.toByte() }.toByteArray()
    }

    /** Rebuilds frames that arrive split or merged across notifications. */
    class Assembler {
        private var buffer = ByteArray(0)

        @Synchronized
        fun reset() {
            buffer = ByteArray(0)
        }

        @Synchronized
        fun append(chunk: ByteArray): List<Frame> {
            buffer += chunk
            val frames = mutableListOf<Frame>()
            while (true) {
                val start = indexOfMagic()
                if (start < 0) {
                    buffer = buffer.takeLast(2).toByteArray()
                    break
                }
                if (start > 0) buffer = buffer.copyOfRange(start, buffer.size)
                if (buffer.size < HEADER_SIZE) break
                val bodyEnd = HEADER_SIZE + (unsigned(5) shl 8 or unsigned(6))
                if (bodyEnd >= MAX_BUFFER) {
                    buffer = buffer.copyOfRange(1, buffer.size)
                    continue
                }
                if (buffer.size <= bodyEnd) break
                if (unsigned(bodyEnd) != 0xEF) {
                    buffer = buffer.copyOfRange(1, buffer.size)
                    continue
                }
                frames += Frame(unsigned(3), unsigned(4), buffer.copyOfRange(HEADER_SIZE, bodyEnd))
                buffer = buffer.copyOfRange(bodyEnd + 1, buffer.size)
            }
            return frames
        }

        private fun unsigned(index: Int) = buffer[index].toInt() and 0xFF

        private fun indexOfMagic(): Int = (0..buffer.size - 3).firstOrNull {
            unsigned(it) == 0xFE && unsigned(it + 1) == 0xDC && unsigned(it + 2) == 0xBA
        } ?: -1
    }
}
