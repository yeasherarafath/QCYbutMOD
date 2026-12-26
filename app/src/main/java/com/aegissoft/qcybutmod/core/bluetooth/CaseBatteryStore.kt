package com.aegissoft.qcybutmod.core.bluetooth

import android.content.Context
import com.aegissoft.qcybutmod.core.models.CaseReading

/** Remembers the last reported case level per headset, in app-private storage. */
class CaseBatteryStore(context: Context) {

    private val prefs = context.getSharedPreferences("qcy_case_battery", Context.MODE_PRIVATE)

    fun load(classicMac: String, now: Long = System.currentTimeMillis()): CaseReading? {
        if (classicMac.isBlank()) return null
        return CaseReading.decode(prefs.getString(classicMac.uppercase(), null))?.takeUnless { it.isExpired(now) }
    }

    fun save(classicMac: String, reading: CaseReading) {
        if (classicMac.isBlank()) return
        prefs.edit().putString(classicMac.uppercase(), reading.encode()).apply()
    }
}
