package com.vloik.strummeter.ui.meter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vloik.strummeter.data.BatteryReading
import com.vloik.strummeter.data.BatteryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.stateIn

private const val READ_INTERVAL_MS = 1000L
/** Number of readings to keep for the graph: one minute at one reading per second. */
const val HISTORY_SIZE = 60

data class MeterUiState(
    val latest: BatteryReading? = null,
    /** Power in watts for the last readings, oldest first. */
    val powerHistory: List<Float> = emptyList(),
)

class MeterViewModel(repository: BatteryRepository) : ViewModel() {

    val uiState: StateFlow<MeterUiState> = repository.readings(READ_INTERVAL_MS)
        .runningFold(MeterUiState()) { state, reading ->
            MeterUiState(
                latest = reading,
                powerHistory = (state.powerHistory + reading.powerW).takeLast(HISTORY_SIZE),
            )
        }
        // Stop reading 5 s after the screen is gone, but survive a screen rotation.
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MeterUiState())
}
