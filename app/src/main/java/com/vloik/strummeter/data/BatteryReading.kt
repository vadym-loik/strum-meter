package com.vloik.strummeter.data

import kotlin.math.abs
import kotlin.time.Duration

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
    /** The charge that is in the battery now, in microamp-hours. Null if the phone does not report it. */
    val chargeCounterUah: Int? = null,
    /** The estimate of Android for the time to 100 %. Null if Android has no estimate. */
    val systemTimeToFull: Duration? = null,
) {
    val powerW: Float get() = abs(currentMa) * voltageMv / 1_000_000f
}
