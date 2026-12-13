package com.vloik.strummeter.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vloik.strummeter.language.LanguageDialog
import com.vloik.strummeter.language.applyAppLanguage
import com.vloik.strummeter.language.currentAppLanguage
import com.vloik.strummeter.ui.alerts.AlertsRoute
import com.vloik.strummeter.ui.alerts.AlertsViewModel
import com.vloik.strummeter.ui.health.HealthScreen
import com.vloik.strummeter.ui.health.HealthViewModel
import com.vloik.strummeter.ui.history.HistoryScreen
import com.vloik.strummeter.ui.history.HistoryViewModel
import com.vloik.strummeter.ui.history.SessionScreen
import com.vloik.strummeter.ui.meter.MeterMenuItem
import com.vloik.strummeter.ui.meter.MeterScreen
import com.vloik.strummeter.ui.meter.MeterViewModel

sealed interface Screen {
    data object Meter : Screen
    data object Health : Screen
    data object Alerts : Screen
    data object History : Screen
    data class Session(val id: Long) : Screen
}

/** Saves the back stack as text, so it survives a screen rotation, a language change, and a process restart. */
private val BackStackSaver = listSaver<SnapshotStateList<Screen>, String>(
    save = { stack -> stack.map { it.toKey() } },
    restore = { keys -> keys.map(::screenFromKey).toMutableStateList() },
)

private const val SESSION_PREFIX = "session:"

private fun Screen.toKey(): String = when (this) {
    Screen.Meter -> "meter"
    Screen.Health -> "health"
    Screen.Alerts -> "alerts"
    Screen.History -> "history"
    is Screen.Session -> "$SESSION_PREFIX$id"
}

private fun screenFromKey(key: String): Screen = when {
    key == "meter" -> Screen.Meter
    key == "health" -> Screen.Health
    key == "alerts" -> Screen.Alerts
    key == "history" -> Screen.History
    key.startsWith(SESSION_PREFIX) -> Screen.Session(key.removePrefix(SESSION_PREFIX).toLong())
    else -> error("Unknown screen key: $key")
}

/** The app: a back stack of screens. The last screen in the stack is on the display. */
@Composable
fun StrumApp(factory: ViewModelProvider.Factory) {
    val backStack = rememberSaveable(saver = BackStackSaver) { mutableStateListOf<Screen>(Screen.Meter) }
    val open: (Screen) -> Unit = { backStack.add(it) }
    // The main screen always stays at the bottom of the stack.
    val back: () -> Unit = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }
    BackHandler(enabled = backStack.size > 1, onBack = back)

    // Collected on all screens, so the graph history stays when the user opens another screen.
    val meterViewModel: MeterViewModel = viewModel(factory = factory)
    val meterState by meterViewModel.uiState.collectAsStateWithLifecycle()

    when (val screen = backStack.last()) {
        Screen.Meter -> {
            var showLanguageDialog by remember { mutableStateOf(false) }
            MeterScreen(
                state = meterState,
                onMenuItemClick = { item ->
                    when (item) {
                        MeterMenuItem.HISTORY -> open(Screen.History)
                        MeterMenuItem.HEALTH -> open(Screen.Health)
                        MeterMenuItem.ALERTS -> open(Screen.Alerts)
                        MeterMenuItem.LANGUAGE -> showLanguageDialog = true
                    }
                },
            )
            if (showLanguageDialog) {
                LanguageDialog(
                    selected = currentAppLanguage(),
                    onSelect = { language ->
                        showLanguageDialog = false
                        applyAppLanguage(language)
                    },
                    onDismiss = { showLanguageDialog = false },
                )
            }
        }

        Screen.Health -> {
            val healthViewModel: HealthViewModel = viewModel(factory = factory)
            val healthState by healthViewModel.uiState.collectAsStateWithLifecycle()
            HealthScreen(healthState, onBack = back, onSaveDesignCapacity = healthViewModel::saveDesignCapacity)
        }

        Screen.Alerts -> AlertsRoute(viewModel(factory = factory), onBack = back)

        Screen.History -> {
            val historyViewModel: HistoryViewModel = viewModel(factory = factory)
            val historyState by historyViewModel.uiState.collectAsStateWithLifecycle()
            HistoryScreen(
                state = historyState,
                onSessionClick = { open(Screen.Session(it)) },
                onEnabledChange = historyViewModel::setEnabled,
                onDeleteAll = historyViewModel::deleteAll,
                onBack = back,
            )
        }

        is Screen.Session -> {
            val historyViewModel: HistoryViewModel = viewModel(factory = factory)
            val detail by remember(screen.id) { historyViewModel.session(screen.id) }.collectAsStateWithLifecycle(null)
            SessionScreen(detail, onBack = back)
        }
    }
}
