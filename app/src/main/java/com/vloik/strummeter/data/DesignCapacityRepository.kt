package com.vloik.strummeter.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The design capacities that the app accepts: from a small phone to a large tablet. */
val DESIGN_CAPACITY_RANGE_MAH = 500..30_000

/** The design capacity of the battery, from the phone specifications. The user types it. */
interface DesignCapacityRepository {
    /** Null if the user did not type a value. */
    val designCapacityMah: Flow<Int?>

    /** Saves the value. Null removes it. The value must be in [DESIGN_CAPACITY_RANGE_MAH]. */
    suspend fun setDesignCapacityMah(mah: Int?)
}

private val Context.settingsDataStore by preferencesDataStore(name = "settings")
private val DESIGN_CAPACITY_KEY = intPreferencesKey("design_capacity_mah")

class DataStoreDesignCapacityRepository(private val context: Context) : DesignCapacityRepository {

    override val designCapacityMah: Flow<Int?> =
        context.settingsDataStore.data.map { it[DESIGN_CAPACITY_KEY] }

    override suspend fun setDesignCapacityMah(mah: Int?) {
        require(mah == null || mah in DESIGN_CAPACITY_RANGE_MAH) { "Design capacity $mah mAh is out of range" }
        context.settingsDataStore.edit { settings ->
            if (mah == null) settings.remove(DESIGN_CAPACITY_KEY) else settings[DESIGN_CAPACITY_KEY] = mah
        }
    }
}
