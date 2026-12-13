package com.vloik.strummeter.data

import kotlin.math.roundToLong
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Estimated times to 80 % and until the battery is full. Null means "no estimate".
 * "Full" is the target of Android: with a charge limit (for example 80 %), Android counts the time to the limit.
 */
data class ChargeTimes(val toEightyPercent: Duration?, val toFull: Duration?) {
    companion object {
        val NONE = ChargeTimes(toEightyPercent = null, toFull = null)
    }
}

/**
 * Estimates the times to 80 % and to 100 % while the phone charges.
 *
 * For "full", the estimate of Android comes first, because Android knows that charging slows down
 * near the end, and it knows the charge limit of the phone. Our own estimate is for a constant current
 * to 100 %, so it is too short above 80 %, and it does not know the charge limit.
 */
fun estimateChargeTimes(reading: BatteryReading, averageCurrentMa: Float): ChargeTimes {
    if (reading.status != ChargeStatus.CHARGING) return ChargeTimes.NONE

    val toFull = reading.systemTimeToFull
        ?: estimateTimeToLevel(reading.levelPercent, reading.chargeCounterUah, averageCurrentMa, 100f)
    val toEighty = estimateTimeToLevel(reading.levelPercent, reading.chargeCounterUah, averageCurrentMa, 80f)
    // The two estimates come from different sources. 80 % must not come after 100 %.
    val toEightyLimited = if (toEighty != null && toFull != null) minOf(toEighty, toFull) else toEighty
    return ChargeTimes(toEightyPercent = toEightyLimited, toFull = toFull)
}

/**
 * Estimates the time to [targetPercent] for a constant current.
 * The battery now holds [chargeCounterUah] at [levelPercent], so each percent is chargeCounterUah / levelPercent.
 * Gives null if the battery is at the target already, or if there is not enough data.
 */
internal fun estimateTimeToLevel(
    levelPercent: Float,
    chargeCounterUah: Int?,
    averageCurrentMa: Float,
    targetPercent: Float,
): Duration? {
    if (chargeCounterUah == null || levelPercent <= 0f || averageCurrentMa <= 0f) return null
    if (levelPercent >= targetPercent) return null
    val neededUah = chargeCounterUah.toDouble() * (targetPercent - levelPercent) / levelPercent
    val currentUa = averageCurrentMa * 1000.0
    val hours = neededUah / currentUa
    return (hours * 3600).roundToLong().seconds
}
