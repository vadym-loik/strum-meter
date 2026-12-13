package com.vloik.strummeter.data

import kotlin.math.roundToInt

enum class HealthStatus { GOOD, OVERHEAT, COLD, DEAD, OVER_VOLTAGE, FAILURE, UNKNOWN }

/** The battery values that change slowly. Null means that the phone does not report the value. */
data class BatteryHealth(
    val status: HealthStatus,
    val technology: String?,
    /** Android 14+ only. */
    val cycleCount: Int?,
    val estimatedCapacityMah: Int?,
)

/** Below this level, one percent of error in the level gives a large error in the capacity. */
const val MIN_LEVEL_FOR_CAPACITY = 20

/**
 * Estimates the full capacity: the charge in the battery now, divided by the level.
 * Gives null without a charge counter, or below [MIN_LEVEL_FOR_CAPACITY].
 */
fun estimateFullCapacityMah(chargeCounterUah: Int?, levelPercent: Float): Int? {
    if (chargeCounterUah == null || levelPercent < MIN_LEVEL_FOR_CAPACITY) return null
    return (chargeCounterUah / levelPercent * 100 / 1000).roundToInt()
}

/** The estimated capacity as a percent of the design capacity. A new battery can give more than 100 %. */
fun healthPercent(estimatedCapacityMah: Int?, designCapacityMah: Int?): Int? {
    if (estimatedCapacityMah == null || designCapacityMah == null) return null
    return (estimatedCapacityMah * 100f / designCapacityMah).roundToInt()
}
