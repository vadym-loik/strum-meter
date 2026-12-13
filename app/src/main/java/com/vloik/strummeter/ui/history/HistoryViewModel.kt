package com.vloik.strummeter.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vloik.strummeter.data.history.HistoryRepository
import com.vloik.strummeter.data.history.HistorySettingsRepository
import com.vloik.strummeter.data.history.SessionDetail
import com.vloik.strummeter.data.history.SessionSummary
import com.vloik.strummeter.monitor.MonitorScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    /** Null until the database gives the sessions. */
    val sessions: List<SessionSummary>? = null,
    val enabled: Boolean = true,
)

/** For the history screen and the session screen. */
class HistoryViewModel(
    private val history: HistoryRepository,
    private val settings: HistorySettingsRepository,
    private val scheduler: MonitorScheduler,
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> =
        combine(history.sessions, settings.enabled) { sessions, enabled -> HistoryUiState(sessions, enabled) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun session(id: Long): Flow<SessionDetail?> = history.session(id)

    /** When the alerts and the history are off, the next check stops the checks. */
    fun setEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settings.setEnabled(enabled)
            scheduler.start()
        }
    }

    fun deleteAll() {
        viewModelScope.launch { history.deleteAll() }
    }
}
