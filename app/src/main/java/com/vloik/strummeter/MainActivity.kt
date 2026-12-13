package com.vloik.strummeter

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vloik.strummeter.data.AndroidBatteryRepository
import com.vloik.strummeter.data.DataStoreAlertRepository
import com.vloik.strummeter.data.DataStoreDesignCapacityRepository
import com.vloik.strummeter.data.history.DataStoreHistorySettingsRepository
import com.vloik.strummeter.data.history.HistoryDatabase
import com.vloik.strummeter.data.history.RoomHistoryRepository
import com.vloik.strummeter.monitor.WorkManagerMonitorScheduler
import com.vloik.strummeter.ui.StrumApp
import com.vloik.strummeter.ui.alerts.AlertsViewModel
import com.vloik.strummeter.ui.health.HealthViewModel
import com.vloik.strummeter.ui.history.HistoryViewModel
import com.vloik.strummeter.ui.meter.MeterViewModel
import com.vloik.strummeter.ui.theme.StrumTheme

/**
 * Creates the parts of the app and connects them.
 * AppCompatActivity, not ComponentActivity: AppCompat applies the in-app language on Android 8-12.
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val battery = AndroidBatteryRepository(applicationContext)
        val scheduler = WorkManagerMonitorScheduler(applicationContext)
        // The history is on by default, so the background checks must run after the first start.
        scheduler.ensureRunning()

        val factory = viewModelFactory {
            initializer { MeterViewModel(battery) }
            initializer { HealthViewModel(battery, DataStoreDesignCapacityRepository(applicationContext)) }
            initializer { AlertsViewModel(DataStoreAlertRepository(applicationContext), scheduler) }
            initializer {
                HistoryViewModel(
                    RoomHistoryRepository(HistoryDatabase.get(applicationContext)),
                    DataStoreHistorySettingsRepository(applicationContext),
                    scheduler,
                )
            }
        }
        setContent {
            StrumTheme {
                StrumApp(factory)
            }
        }
    }
}
