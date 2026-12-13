package com.vloik.strummeter.data

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

/**
 * The one DataStore for all app settings.
 * DataStore allows only one instance for each file, so all repositories must use this property.
 */
internal val Context.settingsDataStore by preferencesDataStore(name = "settings")
