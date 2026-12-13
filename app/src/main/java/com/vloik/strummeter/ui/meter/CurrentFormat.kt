package com.vloik.strummeter.ui.meter

import kotlin.math.abs

/** The minus sign (U+2212). It has the same width as the digits, so the text does not jump. */
private const val MINUS_SIGN = '\u2212'

/**
 * Formats the battery current, for example "900 mA" when the battery charges
 * and "−900 mA" when it discharges.
 */
fun formatCurrentMa(currentMa: Int): String {
    val sign = if (currentMa < 0) MINUS_SIGN.toString() else ""
    return "$sign${abs(currentMa)} mA"
}
