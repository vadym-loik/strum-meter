package com.vloik.strummeter.data.history

import kotlin.math.max
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

/**
 * A longer time without a sample starts a new session. The background check does not run without a
 * charger, so a gap means that the phone was disconnected. A disconnect shorter than this gap
 * continues the same session.
 */
val SESSION_GAP = 15.minutes

/**
 * The list shows a session only from this number of samples. One sample has no duration and no change,
 * for example "60 % → 60 % · 1 min". The second sample comes after about 2 minutes.
 */
const val MIN_SAMPLES_TO_SHOW = 2

/** The app deletes sessions that are older than this. */
val HISTORY_RETENTION = 90.days

/** One point of a session. */
data class HistorySample(
    val timestampMs: Long,
    val levelPercent: Float,
    val powerW: Float,
    val temperatureC: Float,
    val chargeCounterUah: Int?,
)

data class SessionSummary(
    val id: Long,
    val startMs: Long,
    val endMs: Long,
    val startLevelPercent: Float,
    val endLevelPercent: Float,
    /** Null if the phone does not report the charge counter. */
    val chargedMah: Int?,
    val maxPowerW: Float,
    val maxTemperatureC: Float,
) {
    val duration: Duration get() = (endMs - startMs).milliseconds
}

data class SessionDetail(val summary: SessionSummary, val samples: List<HistorySample>)

fun continuesSession(lastSampleMs: Long, nowMs: Long): Boolean = nowMs - lastSampleMs <= SESSION_GAP.inWholeMilliseconds

fun retentionCutoffMs(nowMs: Long): Long = nowMs - HISTORY_RETENTION.inWholeMilliseconds

/** Calculates the summary from the samples. Gives null for a session without samples. */
fun summarize(id: Long, samples: List<HistorySample>): SessionSummary? {
    val sorted = samples.sortedBy { it.timestampMs }
    val first = sorted.firstOrNull() ?: return null
    val last = sorted.last()
    return SessionSummary(
        id = id,
        startMs = first.timestampMs,
        endMs = last.timestampMs,
        startLevelPercent = first.levelPercent,
        endLevelPercent = last.levelPercent,
        chargedMah = chargedMah(first.chargeCounterUah, last.chargeCounterUah),
        maxPowerW = sorted.maxOf { it.powerW },
        maxTemperatureC = sorted.maxOf { it.temperatureC },
    )
}

/** The difference of the charge counter. It is exact, unlike a sum of the currents of the samples. */
private fun chargedMah(firstUah: Int?, lastUah: Int?): Int? {
    if (firstUah == null || lastUah == null) return null
    return max(0, lastUah - firstUah) / 1000
}
