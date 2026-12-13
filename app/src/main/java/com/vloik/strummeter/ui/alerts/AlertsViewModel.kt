package com.vloik.strummeter.ui.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vloik.strummeter.alerts.AlertScheduler
import com.vloik.strummeter.data.AlertSettings
import com.vloik.strummeter.data.AlertSettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlertsViewModel(
    private val repository: AlertSettingsRepository,
    private val scheduler: AlertScheduler,
) : ViewModel() {

    /** Null until DataStore gives the saved settings. */
    val settings: StateFlow<AlertSettings?> =
        repository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Saves the settings, then starts or stops the checks. A start also checks again with the new limits. */
    fun save(settings: AlertSettings) {
        viewModelScope.launch {
            repository.saveSettings(settings)
            if (settings.enabled) scheduler.start() else scheduler.stop()
        }
    }
}
