package com.vloik.strummeter.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vloik.strummeter.R
import com.vloik.strummeter.language.LanguageList
import com.vloik.strummeter.language.applyAppLanguage
import com.vloik.strummeter.language.currentAppLanguage
import com.vloik.strummeter.ui.alerts.AlertsRoute
import com.vloik.strummeter.ui.alerts.AlertsViewModel
import com.vloik.strummeter.ui.components.PageIndicator
import com.vloik.strummeter.ui.health.HealthScreen
import com.vloik.strummeter.ui.health.HealthViewModel
import com.vloik.strummeter.ui.history.HistoryScreen
import com.vloik.strummeter.ui.history.HistoryViewModel
import com.vloik.strummeter.ui.meter.MeterScreen
import com.vloik.strummeter.ui.meter.MeterUiState
import com.vloik.strummeter.ui.settings.SettingsScreen
import com.vloik.strummeter.ui.theme.NightBackground
import kotlinx.coroutines.launch

/** The pages in the order of the swipe. The first page opens when the app starts. */
enum class AppPage(@StringRes val title: Int) {
    METER(R.string.page_meter),
    HISTORY(R.string.history),
    HEALTH(R.string.battery_health),
    SETTINGS(R.string.settings),
}

/** The dots at the top and the pages below them. A swipe or a tap on a dot changes the page. */
@Composable
fun AppPages(
    pagerState: PagerState,
    factory: ViewModelProvider.Factory,
    meterState: MeterUiState,
    onSessionClick: (Long) -> Unit,
) {
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightBackground)
            .safeDrawingPadding(),
    ) {
        PageIndicator(
            pageTitles = AppPage.entries.map { stringResource(it.title) },
            currentPage = pagerState.currentPage,
            onPageClick = { scope.launch { pagerState.animateScrollToPage(it) } },
            modifier = Modifier.fillMaxWidth(),
        )
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            when (AppPage.entries[page]) {
                AppPage.METER -> MeterScreen(meterState)
                AppPage.HISTORY -> HistoryPage(factory, onSessionClick)
                AppPage.HEALTH -> HealthPage(factory)
                AppPage.SETTINGS -> SettingsPage(factory)
            }
        }
    }
}

@Composable
private fun HistoryPage(factory: ViewModelProvider.Factory, onSessionClick: (Long) -> Unit) {
    val viewModel: HistoryViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(
        state = state,
        onSessionClick = onSessionClick,
        onEnabledChange = viewModel::setEnabled,
        onDeleteAll = viewModel::deleteAll,
    )
}

@Composable
private fun HealthPage(factory: ViewModelProvider.Factory) {
    val viewModel: HealthViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HealthScreen(state, onSaveDesignCapacity = viewModel::saveDesignCapacity)
}

@Composable
private fun SettingsPage(factory: ViewModelProvider.Factory) {
    val alertsViewModel: AlertsViewModel = viewModel(factory = factory)
    SettingsScreen(
        alertsSection = { AlertsRoute(alertsViewModel) },
        // A new language recreates the activity. The pager state is saved, so the settings page stays open.
        languageSection = { LanguageList(selected = currentAppLanguage(), onSelect = ::applyAppLanguage) },
    )
}
