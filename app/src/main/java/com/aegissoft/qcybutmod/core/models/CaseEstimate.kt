package com.aegissoft.qcybutmod.core.models

/**
 * Estimates the case level from how much the earbuds have charged since the case was last full,
 * for earbuds that never report the case itself.
 */
data class CaseEstimate(
    val usedPercent: Double = 0.0,
    val lastLeft: Int = UNKNOWN,
    val lastRight: Int = UNKNOWN,
    val isCalibrated: Boolean = false,
    val reminded: Boolean = false
) {
    val level: Int
        get() = if (isCalibrated) (100 - usedPercent).toInt().coerceIn(0, 100) else UNKNOWN

    val needsReminder: Boolean
        get() = isCalibrated && !reminded && level <= REMIND_AT

    fun observe(left: Int, right: Int): CaseEstimate {
        val gained = gain(lastLeft, left) + gain(lastRight, right)
        return copy(
            usedPercent = (usedPercent + gained / GAIN_PER_CASE_PERCENT).coerceAtMost(100.0),
            lastLeft = nextLevel(lastLeft, left),
            lastRight = nextLevel(lastRight, right)
        )
    }

    fun markFull(): CaseEstimate = copy(usedPercent = 0.0, isCalibrated = true, reminded = false)

    fun encode(): String = "$usedPercent|$lastLeft|$lastRight|$isCalibrated|$reminded"

    companion object {
        const val UNKNOWN = -1
        const val REMIND_AT = 35

        /** QCY rates 10 h per charge and 40 h with the case: 3 recharges of both earbuds. */
        private const val FULL_RECHARGES = 3
        private const val GAIN_PER_CASE_PERCENT = 2.0 * FULL_RECHARGES

        /** Smaller rises are treated as measurement noise until they add up. */
        private const val MIN_GAIN = 3

        fun decode(text: String?): CaseEstimate? {
            val parts = text?.split("|")?.takeIf { it.size == 5 } ?: return null
            return CaseEstimate(
                usedPercent = parts[0].toDoubleOrNull()?.takeIf { it in 0.0..100.0 } ?: return null,
                lastLeft = parts[1].toIntOrNull()?.takeIf { it in UNKNOWN..100 } ?: return null,
                lastRight = parts[2].toIntOrNull()?.takeIf { it in UNKNOWN..100 } ?: return null,
                isCalibrated = parts[3].toBooleanStrictOrNull() ?: return null,
                reminded = parts[4].toBooleanStrictOrNull() ?: return null
            )
        }

        private fun gain(last: Int, now: Int): Int =
            if (last in 1..100 && now in 1..100 && now - last >= MIN_GAIN) now - last else 0

        private fun nextLevel(last: Int, now: Int): Int = when {
            now !in 1..100 -> last
            last !in 1..100 || now < last || now - last >= MIN_GAIN -> now
            else -> last
        }
    }
}
