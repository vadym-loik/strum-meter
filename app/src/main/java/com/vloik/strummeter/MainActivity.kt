package com.vloik.strummeter

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vloik.strummeter.alerts.WorkManagerAlertScheduler
import com.vloik.strummeter.data.AndroidBatteryRepository
import com.vloik.strummeter.data.DataStoreAlertRepository
import com.vloik.strummeter.data.DataStoreDesignCapacityRepository
import com.vloik.strummeter.language.LanguageDialog
import com.vloik.strummeter.language.applyAppLanguage
import com.vloik.strummeter.language.currentAppLanguage
import com.vloik.strummeter.ui.alerts.AlertsRoute
import com.vloik.strummeter.ui.alerts.AlertsViewModel
import com.vloik.strummeter.ui.health.HealthScreen
import com.vloik.strummeter.ui.health.HealthViewModel
import com.vloik.strummeter.ui.meter.MeterMenuItem
import com.vloik.strummeter.ui.meter.MeterScreen
import com.vloik.strummeter.ui.meter.MeterViewModel
import com.vloik.strummeter.ui.theme.StrumTheme

private enum class Screen { METER, HEALTH, ALERTS }

// AppCompatActivity, not ComponentActivity: AppCompat applies the in-app language on Android 8-12.
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val batteryRepository = AndroidBatteryRepository(applicationContext)
        val factory = viewModelFactory {
            initializer { MeterViewModel(batteryRepository) }
            initializer { HealthViewModel(batteryRepository, DataStoreDesignCapacityRepository(applicationContext)) }
            initializer {
                AlertsViewModel(DataStoreAlertRepository(applicationContext), WorkManagerAlertScheduler(applicationContext))
            }
        }
        setContent {
            StrumTheme {
                var screen by rememberSaveable { mutableStateOf(Screen.METER) }
                // Collected on all screens, so the graph history stays when the user opens another screen.
                val meterViewModel: MeterViewModel = viewModel(factory = factory)
                val meterState by meterViewModel.uiState.collectAsStateWithLifecycle()

                when (screen) {
                    Screen.METER -> {
                        var showLanguageDialog by remember { mutableStateOf(false) }
                        MeterScreen(
                            state = meterState,
                            onMenuItemClick = { item ->
                                when (item) {
                                    MeterMenuItem.HEALTH -> screen = Screen.HEALTH
                                    MeterMenuItem.ALERTS -> screen = Screen.ALERTS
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

                    Screen.HEALTH -> {
                        val healthViewModel: HealthViewModel = viewModel(factory = factory)
                        val healthState by healthViewModel.uiState.collectAsStateWithLifecycle()
                        BackHandler { screen = Screen.METER }
                        HealthScreen(
                            state = healthState,
                            onBack = { screen = Screen.METER },
                            onSaveDesignCapacity = healthViewModel::saveDesignCapacity,
                        )
                    }

                    Screen.ALERTS -> {
                        val alertsViewModel: AlertsViewModel = viewModel(factory = factory)
                        BackHandler { screen = Screen.METER }
                        AlertsRoute(alertsViewModel, onBack = { screen = Screen.METER })
                    }
                }
            }
        }
    }
}
