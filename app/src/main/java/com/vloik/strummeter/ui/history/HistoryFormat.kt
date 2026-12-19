package com.vloik.strummeter.ui.history

import com.vloik.strummeter.ui.components.NO_VALUE
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** For example "13 Dec 2026, 14:05", in the format of the phone language. */
fun formatDateTime(timestampMs: Long): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withLocale(Locale.getDefault())
        .format(Instant.ofEpochMilli(timestampMs).atZone(ZoneId.systemDefault()))

/** For example "14:05" or "2:05 PM", in the format of the phone language. */
fun formatTime(timestampMs: Long): String =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        .withLocale(Locale.getDefault())
        .format(Instant.ofEpochMilli(timestampMs).atZone(ZoneId.systemDefault()))

/** For example "23 % → 80 %". */
fun formatLevels(startPercent: Float, endPercent: Float): String = "%.0f %% → %.0f %%".format(startPercent, endPercent)

fun formatChargedMah(mah: Int?): String = mah?.let { "+$it mAh" } ?: NO_VALUE

fun formatPower(watts: Float): String = "%.1f W".format(watts)

fun formatTemperature(celsius: Float): String = "%.1f °C".format(celsius)
