package com.vloik.strummeter.data.history

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.vloik.strummeter.data.settingsDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface HistorySettingsRepository {
    /** True by default: the history needs no permission, and users expect it to work. */
    val enabled: Flow<Boolean>
    suspend fun setEnabled(enabled: Boolean)
}

private val HISTORY_ENABLED_KEY = booleanPreferencesKey("history_enabled")

class DataStoreHistorySettingsRepository(private val context: Context) : HistorySettingsRepository {

    override val enabled: Flow<Boolean> = context.settingsDataStore.data.map { it[HISTORY_ENABLED_KEY] ?: true }

    override suspend fun setEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[HISTORY_ENABLED_KEY] = enabled }
    }
}
