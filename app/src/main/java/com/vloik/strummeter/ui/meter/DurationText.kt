package com.vloik.strummeter.ui.meter

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.vloik.strummeter.R
import kotlin.time.Duration

/** The text for a value that is not available. */
const val NO_VALUE = "—"

/** Text for an estimated time, for example "25 min" or "1 h 10 min". No estimate gives [NO_VALUE]. */
@Composable
fun durationText(duration: Duration?): String {
    if (duration == null) return NO_VALUE
    val minutes = roundUpToMinutes(duration)
    return if (minutes < 60) {
        stringResource(R.string.duration_minutes, minutes)
    } else {
        stringResource(R.string.duration_hours_minutes, minutes / 60, minutes % 60)
    }
}

/** Rounds up to full minutes, at least 1. So the app never shows "0 min" before the target. */
internal fun roundUpToMinutes(duration: Duration): Long =
    ((duration.inWholeSeconds + 59) / 60).coerceAtLeast(1)
