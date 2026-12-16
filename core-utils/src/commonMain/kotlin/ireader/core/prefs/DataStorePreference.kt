package ireader.core.prefs

import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * DataStore-backed implementation of the [Preference] interface.
 *
 * Delegates reads and writes through [DataStorePreferenceStore]'s shared in-memory snapshot
 * and asynchronous write pipeline to avoid blocking caller threads.
 */
internal class DataStorePreference<T>(
    private val store: DataStorePreferenceStore,
    private val key: String,
    private val defaultValue: T,
    private val adapter: DataStoreAdapter<T>
) : Preference<T> {

    override fun key(): String = key

    override fun get(): T {
        return try {
            adapter.get(key, store.currentSnapshot(), defaultValue)
        } catch (_: Exception) {
            defaultValue
        }
    }

    override fun set(value: T) {
        val (prefKey, prefValue) = adapter.set(key, value)
        store.updateAsync("setting preference '$key'") { preferences ->
            @Suppress("UNCHECKED_CAST")
            preferences[prefKey as Preferences.Key<Any>] = prefValue
        }
    }

    override fun isSet(): Boolean {
        return try {
            store.currentSnapshot().contains(adapter.getKey(key))
        } catch (_: Exception) {
            false
        }
    }

    override fun delete() {
        val prefKey = adapter.getKey(key)
        store.updateAsync("deleting preference '$key'") { preferences ->
            preferences.remove(prefKey)
        }
    }

    override fun defaultValue(): T = defaultValue

    override fun changes(): Flow<T> {
        return store.preferencesFlow()
            .map { preferences ->
                adapter.get(key, preferences, defaultValue)
            }
            .distinctUntilChanged()
    }

    override fun stateIn(scope: CoroutineScope): StateFlow<T> {
        return changes().stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = get()
        )
    }
}
