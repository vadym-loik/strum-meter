package com.vloik.strummeter.data

import kotlin.math.abs

enum class ChargeStatus { CHARGING, DISCHARGING, FULL, NOT_CHARGING, UNKNOWN }

enum class PowerSource { AC, USB, WIRELESS, DOCK, NONE }

/** One snapshot of the battery state. Current is positive when the battery charges. */
data class BatteryReading(
    val levelPercent: Float,
    val currentMa: Int,
    val voltageMv: Int,
    val temperatureC: Float,
    val status: ChargeStatus,
    val source: PowerSource,
    val timestampMs: Long,
) {
    val powerW: Float get() = abs(currentMa) * voltageMv / 1_000_000f
}
