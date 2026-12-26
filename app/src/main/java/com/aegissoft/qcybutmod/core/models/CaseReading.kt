package com.aegissoft.qcybutmod.core.models

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** A case level the earbuds actually reported, and when. */
data class CaseReading(val level: Int, val isCharging: Boolean, val readAt: Long) {

    fun isStale(now: Long): Boolean = now - readAt > STALE_AFTER_MS

    fun isExpired(now: Long): Boolean = now - readAt > EXPIRE_AFTER_MS

    fun isWorthReplacing(newer: CaseReading): Boolean =
        level != newer.level || isCharging != newer.isCharging ||
            newer.readAt - readAt >= REFRESH_INTERVAL_MS

    fun timeText(now: Long): String {
        val day = SimpleDateFormat("yyyyMMdd", Locale.US)
        val pattern = if (day.format(Date(readAt)) == day.format(Date(now))) "HH:mm" else "dd.MM HH:mm"
        return SimpleDateFormat(pattern, Locale.US).format(Date(readAt))
    }

    fun encode(): String = "$level|$isCharging|$readAt"

    companion object {
        const val STALE_AFTER_MS = 2 * 60_000L
        const val EXPIRE_AFTER_MS = 7 * 24 * 60 * 60_000L
        private const val REFRESH_INTERVAL_MS = 60_000L

        fun decode(text: String?): CaseReading? {
            val parts = text?.split("|") ?: return null
            if (parts.size != 3) return null
            val level = parts[0].toIntOrNull()?.takeIf { it in 1..100 } ?: return null
            val charging = parts[1].toBooleanStrictOrNull() ?: return null
            val readAt = parts[2].toLongOrNull()?.takeIf { it > 0 } ?: return null
            return CaseReading(level, charging, readAt)
        }

        /** Third byte of a [L, R, Case] frame. 0x00 means "not reported", not 0%. */
        fun fromGatt(raw: ByteArray, now: Long): CaseReading? {
            val byte = raw.getOrNull(2)?.toInt()?.and(0xFF) ?: return null
            return of(byte and 0x7F, (byte and 0x80) != 0, now)
        }

        fun fromBeacon(battery: QcyBatteryInfo, now: Long): CaseReading? =
            of(battery.caseLevel, battery.isCaseCharging, now)

        private fun of(level: Int, charging: Boolean, now: Long): CaseReading? =
            if (level in 1..101) CaseReading(minOf(level, 100), charging, now) else null
    }
}

/** Live level while connected, otherwise the last level the earbuds reported, or -1. */
val QcyDeviceState.displayCaseLevel: Int
    get() = if (isConnected && battery.caseLevel in 1..100) battery.caseLevel else lastCase?.level ?: -1

/** "--", "70%", "~70%" when only estimated, or "70% (14:32)" when the reading is not recent. */
fun QcyDeviceState.caseText(now: Long): String {
    val level = displayCaseLevel
    if (level < 0) return if (caseEstimate.level >= 0) "~${caseEstimate.level}%" else "--"
    val reading = lastCase
    return if (reading != null && reading.isStale(now)) "$level% (${reading.timeText(now)})" else "$level%"
}
