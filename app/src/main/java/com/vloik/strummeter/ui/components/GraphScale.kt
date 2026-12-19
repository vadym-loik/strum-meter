package com.vloik.strummeter.ui.components

import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

/** One point of a graph. [x] goes from 0 (left edge) to 1 (right edge). */
data class GraphPoint(val x: Float, val y: Float)

/** The steps of a "nice" axis maximum, for each power of ten: 1, 2, 5, 10, 20, 50, … */
private val NICE_STEPS = listOf(1f, 2f, 5f, 10f)

/**
 * Rounds the largest value up to a "nice" number, so the axis labels are easy to read
 * and do not change with each small change of the values. For example 15.6 gives 20, and 4.5 gives 5.
 */
fun niceAxisMax(maxValue: Float): Float {
    if (maxValue <= 0f) return 1f
    val magnitude = 10f.pow(floor(log10(maxValue)))
    val step = NICE_STEPS.first { it * magnitude >= maxValue }
    return step * magnitude
}

/** The values of the grid lines, from the bottom to the top: zero, the middle, and the maximum. */
fun axisTicks(axisMax: Float): List<Float> = listOf(0f, axisMax / 2, axisMax)

/** A tick label with only the decimals that it needs, for example "20 W", "2.5 W", or "0.25 W". */
fun formatAxisValue(value: Float, unit: String): String {
    val decimals = when {
        value == value.roundToInt().toFloat() -> 0
        value * 10 == (value * 10).roundToInt().toFloat() -> 1
        else -> 2
    }
    return "%.${decimals}f %s".format(value, unit)
}

/**
 * Points for a graph of the last values: one value for each slot, the newest at the right edge.
 * With fewer values than slots, the line starts later, not at the left edge.
 */
fun recentValuePoints(values: List<Float>, slots: Int): List<GraphPoint> {
    require(slots >= 2) { "A graph needs 2 or more slots" }
    val firstSlot = slots - values.size
    return values.mapIndexed { index, value -> GraphPoint((firstSlot + index) / (slots - 1f), value) }
}

/**
 * Points at their real time: the first point at the left edge, the last at the right edge.
 * If all points have the same time, they are spread evenly.
 */
fun timedPoints(timesMs: List<Long>, values: List<Float>): List<GraphPoint> {
    require(timesMs.size == values.size) { "Each value needs a time" }
    if (values.size < 2) return values.map { GraphPoint(1f, it) }
    val start = timesMs.first()
    val span = timesMs.last() - start
    return values.mapIndexed { index, value ->
        val x = if (span > 0) (timesMs[index] - start).toFloat() / span else index / (values.size - 1f)
        GraphPoint(x, value)
    }
}
