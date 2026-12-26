package com.aegissoft.qcybutmod.core.audio

object VoiceMessages {
    const val ANC_OFF = "Normal mode"
    const val ANC_ON = "Noise cancelling"
    const val TRANSPARENCY = "Transparency mode"

    const val GAME_MODE = "Game mode"
    const val IN_EAR = "In-ear detection"
    const val SLEEP_MODE = "Sleep mode"
    const val LDAC = "LDAC high-resolution audio"
    const val MULTIPOINT = "Dual-device connection"

    const val WARNING_BOTH_EARBUDS = "Noise cancelling needs both earbuds to be in"
    const val STATE_ON = "on"
    const val STATE_OFF = "off"

    fun featureChanged(featureName: String, enabled: Boolean): String {
        return "$featureName ${if (enabled) STATE_ON else STATE_OFF}"
    }

    fun connection(modelName: String, batteryPercent: Int): String {
        val battText = if (batteryPercent in 1..100) ", battery $batteryPercent percent" else ""
        return "$modelName connected$battText"
    }

    fun disconnection(modelName: String): String {
        return "$modelName disconnected"
    }

    fun battery(left: Int, right: Int, caseLevel: Int): String {
        val parts = mutableListOf<String>()
        if (left in 0..100) parts.add("left earbud $left percent")
        if (right in 0..100) parts.add("right earbud $right percent")
        if (caseLevel in 0..100) parts.add("charging case $caseLevel percent")
        return if (parts.isNotEmpty()) {
            "Battery status: ${parts.joinToString(", ")}"
        } else {
            "Battery level can't be read"
        }
    }

    fun keyAction(earbud: String, gestureType: String, actionName: String): String {
        val cleanEarbud = earbud.trim()
        val cleanGesture = gestureType.trim()
        val cleanAction = actionName.trim()
        return buildString {
            if (cleanEarbud.isNotEmpty()) append("$cleanEarbud, ")
            if (cleanGesture.isNotEmpty()) append("$cleanGesture ")
            append("set to $cleanAction")
        }
    }
}
