package com.vloik.strummeter.data

import kotlin.math.abs

/**
 * Below this absolute value, we think the device reports milliamps, not microamps.
 * 10 000 µA is only 10 mA, which is too small for a phone that is on.
 */
private const val MICROAMP_THRESHOLD = 10_000

/**
 * Android must report CURRENT_NOW in microamps, positive when charging.
 * Many devices break this rule: some use milliamps, some flip the sign.
 * This function gives milliamps, positive when charging and negative when discharging.
 */
fun normalizeCurrentMa(rawCurrent: Int, isCharging: Boolean): Int {
    val magnitude = abs(rawCurrent)
    val milliamps = if (magnitude < MICROAMP_THRESHOLD) magnitude else magnitude / 1000
    return if (isCharging) milliamps else -milliamps
}
