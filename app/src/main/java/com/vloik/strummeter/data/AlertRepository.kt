package com.vloik.strummeter.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val ALERT_LEVEL_RANGE_PERCENT = 50..100
val ALERT_TEMPERATURE_RANGE_C = 35..50

/** What the user selected on the alerts screen. */
data class AlertSettings(
    val enabled: Boolean = false,
    val levelPercent: Int = 80,
    val temperatureC: Int = 40,
) {
    init {
        require(levelPercent in ALERT_LEVEL_RANGE_PERCENT) { "Alert level $levelPercent % is out of range" }
        require(temperatureC in ALERT_TEMPERATURE_RANGE_C) { "Alert temperature $temperatureC °C is out of range" }
    }
}

/** Which alerts the app sent already, so it sends each alert only one time. */
data class AlertState(
    val levelAlertSent: Boolean = false,
    val temperatureAlertSent: Boolean = false,
)

interface AlertSettingsRepository {
    val settings: Flow<AlertSettings>
    suspend fun saveSettings(settings: AlertSettings)
}

interface AlertStateRepository {
    val state: Flow<AlertState>
    suspend fun saveState(state: AlertState)
}

private val ENABLED_KEY = booleanPreferencesKey("alerts_enabled")
private val LEVEL_KEY = intPreferencesKey("alert_level_percent")
private val TEMPERATURE_KEY = intPreferencesKey("alert_temperature_c")
private val LEVEL_SENT_KEY = booleanPreferencesKey("alert_level_sent")
private val TEMPERATURE_SENT_KEY = booleanPreferencesKey("alert_temperature_sent")

class DataStoreAlertRepository(private val context: Context) : AlertSettingsRepository, AlertStateRepository {

    private val defaults = AlertSettings()

    override val settings: Flow<AlertSettings> = context.settingsDataStore.data.map { preferences ->
        AlertSettings(
            enabled = preferences[ENABLED_KEY] ?: defaults.enabled,
            // coerceIn keeps the app working if a future version changes the ranges.
            levelPercent = (preferences[LEVEL_KEY] ?: defaults.levelPercent).coerceIn(ALERT_LEVEL_RANGE_PERCENT),
            temperatureC = (preferences[TEMPERATURE_KEY] ?: defaults.temperatureC).coerceIn(ALERT_TEMPERATURE_RANGE_C),
        )
    }

    override suspend fun saveSettings(settings: AlertSettings) {
        context.settingsDataStore.edit { preferences ->
            preferences[ENABLED_KEY] = settings.enabled
            preferences[LEVEL_KEY] = settings.levelPercent
            preferences[TEMPERATURE_KEY] = settings.temperatureC
        }
    }

    override val state: Flow<AlertState> = context.settingsDataStore.data.map { preferences ->
        AlertState(
            levelAlertSent = preferences[LEVEL_SENT_KEY] ?: false,
            temperatureAlertSent = preferences[TEMPERATURE_SENT_KEY] ?: false,
        )
    }

    override suspend fun saveState(state: AlertState) {
        context.settingsDataStore.edit { preferences ->
            preferences[LEVEL_SENT_KEY] = state.levelAlertSent
            preferences[TEMPERATURE_SENT_KEY] = state.temperatureAlertSent
        }
    }
}
