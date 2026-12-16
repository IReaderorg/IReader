package ireader.core.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import ireader.core.util.synchronized

expect class PreferenceStoreFactory {
    fun create(vararg names: String): PreferenceStore
}

// DataStore owns its file for the process lifetime. Share the observer and pending writes too.
private val storesByPath = mutableMapOf<String, PreferenceStore>()

internal fun preferenceStoreForFile(path: String, open: () -> DataStore<Preferences>): PreferenceStore =
    synchronized(storesByPath) {
        storesByPath.getOrPut(path) { DataStorePreferenceStore(open()) }
    }
