package com.vloik.strummeter.ui.meter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vloik.strummeter.data.BatteryReading
import com.vloik.strummeter.data.BatteryRepository
import com.vloik.strummeter.data.ChargeTimes
import com.vloik.strummeter.data.estimateChargeTimes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.stateIn

private const val READ_INTERVAL_MS = 1000L
/** Number of readings to keep for the graph: one minute at one reading per second. */
const val HISTORY_SIZE = 60
/** Number of readings for the average current: 30 seconds. The average keeps the time estimates stable. */
private const val AVERAGE_SIZE = 30

data class MeterUiState(
    val latest: BatteryReading? = null,
    /** Power in watts for the last readings, oldest first. */
    val powerHistory: List<Float> = emptyList(),
    val chargeTimes: ChargeTimes = ChargeTimes.NONE,
)

class MeterViewModel(repository: BatteryRepository) : ViewModel() {

    val uiState: StateFlow<MeterUiState> = repository.readings(READ_INTERVAL_MS)
        .runningFold(ReadingHistory()) { history, reading -> history.add(reading) }
        .map { it.toUiState() }
        // Stop reading 5 s after the screen is gone, but survive a screen rotation.
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MeterUiState())
}

/** The last readings. Only the ViewModel uses the current history. */
private data class ReadingHistory(
    val latest: BatteryReading? = null,
    val powerW: List<Float> = emptyList(),
    val currentMa: List<Int> = emptyList(),
) {
    fun add(reading: BatteryReading) = ReadingHistory(
        latest = reading,
        powerW = (powerW + reading.powerW).takeLast(HISTORY_SIZE),
        currentMa = (currentMa + reading.currentMa).takeLast(AVERAGE_SIZE),
    )

    fun toUiState() = MeterUiState(
        latest = latest,
        powerHistory = powerW,
        chargeTimes = latest?.let { estimateChargeTimes(it, currentMa.average().toFloat()) } ?: ChargeTimes.NONE,
    )
}
