package com.vloik.strummeter.ui.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vloik.strummeter.data.BatteryHealth
import com.vloik.strummeter.data.BatteryHealthRepository
import com.vloik.strummeter.data.DesignCapacityRepository
import com.vloik.strummeter.data.healthPercent
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The health values change slowly, so one reading each 5 seconds is enough. */
private const val HEALTH_INTERVAL_MS = 5_000L

data class HealthUiState(
    val health: BatteryHealth? = null,
    val designCapacityMah: Int? = null,
) {
    val healthPercent: Int? get() = healthPercent(health?.estimatedCapacityMah, designCapacityMah)
}

class HealthViewModel(
    healthRepository: BatteryHealthRepository,
    private val designCapacityRepository: DesignCapacityRepository,
) : ViewModel() {

    val uiState: StateFlow<HealthUiState> =
        combine(healthRepository.health(HEALTH_INTERVAL_MS), designCapacityRepository.designCapacityMah) { health, design ->
            HealthUiState(health, design)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HealthUiState())

    /** Null removes the saved value. */
    fun saveDesignCapacity(mah: Int?) {
        viewModelScope.launch { designCapacityRepository.setDesignCapacityMah(mah) }
    }
}
