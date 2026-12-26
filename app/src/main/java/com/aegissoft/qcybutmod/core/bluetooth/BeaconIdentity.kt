package com.aegissoft.qcybutmod.core.bluetooth

object BeaconIdentity {
    private const val EMPTY_MAC = "00:00:00:00:00:00"

    /**
     * True only when the beacon shares an address with our headset. A matching model name is
     * not enough: another person's earbuds of the same model advertise the same name.
     */
    fun sharesAddress(beacon: List<String?>, own: List<String?>): Boolean {
        val ownAddresses = own.mapNotNull(::normalize).toSet()
        return beacon.mapNotNull(::normalize).any { it in ownAddresses }
    }

    private fun normalize(mac: String?): String? =
        mac?.trim()?.uppercase()?.takeIf { it.isNotEmpty() && it != EMPTY_MAC }
}
