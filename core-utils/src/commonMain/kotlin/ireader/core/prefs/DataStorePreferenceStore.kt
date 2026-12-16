package ireader.core.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import ireader.core.log.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.KSerializer
import kotlinx.serialization.modules.SerializersModule

/**
 * DataStore-backed implementation of the [PreferenceStore] interface.
 *
 * Maintains a shared in-memory snapshot of [Preferences] synced with [dataStore] so
 * synchronous [Preference.get] / [Preference.isSet] reads avoid blocking after initial load,
 * and [Preference.set] / [Preference.delete] update memory optimistically while persisting
 * asynchronously in FIFO order on [scope].
 */
class DataStorePreferenceStore(
    private val dataStore: DataStore<Preferences>,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : PreferenceStore {

    private val cachedPreferences = MutableStateFlow<Preferences?>(null)
    private val pendingWrites = MutableStateFlow(0)
    private val writeMutex = Mutex()

    init {
        scope.launch {
            dataStore.data
                .catch { exception ->
                    if (exception !is IOException) {
                        Log.error(exception, "Unexpected exception observing DataStore preferences")
                    }
                    emit(emptyPreferences())
                }
                .collect { preferences ->
                    if (pendingWrites.value == 0) {
                        cachedPreferences.value = preferences
                    }
                }
        }
    }

    internal fun currentSnapshot(): Preferences {
        cachedPreferences.value?.let { return it }
        val loaded = runBlocking {
            try {
                dataStore.data
                    .catch { exception ->
                        if (exception is IOException) {
                            emit(emptyPreferences())
                        } else {
                            throw exception
                        }
                    }
                    .first()
            } catch (_: Exception) {
                emptyPreferences()
            }
        }
        cachedPreferences.compareAndSet(null, loaded)
        return cachedPreferences.value ?: loaded
    }

    @Suppress("TooGenericExceptionCaught")
    internal fun updateAsync(description: String, transform: (MutablePreferences) -> Unit) {
        val base = currentSnapshot()
        cachedPreferences.update { current ->
            (current ?: base).toMutablePreferences().apply(transform).toPreferences()
        }
        pendingWrites.update { it + 1 }
        scope.launch {
            try {
                writeMutex.withLock {
                    dataStore.edit { preferences ->
                        transform(preferences)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                Log.error(e, "IOException while $description")
            } catch (e: Exception) {
                Log.error(e, "Unexpected exception while $description")
            } finally {
                pendingWrites.update { (it - 1).coerceAtLeast(0) }
            }
        }
    }

    internal fun preferencesFlow(): Flow<Preferences> {
        return flow {
            emit(currentSnapshot())
            cachedPreferences.filterNotNull().collect { emit(it) }
        }.distinctUntilChanged()
    }

    override fun getString(key: String, defaultValue: String): Preference<String> {
        return DataStorePreference(
            store = this,
            key = key,
            defaultValue = defaultValue,
            adapter = DataStoreStringAdapter
        )
    }

    override fun getLong(key: String, defaultValue: Long): Preference<Long> {
        return DataStorePreference(
            store = this,
            key = key,
            defaultValue = defaultValue,
            adapter = DataStoreLongAdapter
        )
    }

    override fun getInt(key: String, defaultValue: Int): Preference<Int> {
        return DataStorePreference(
            store = this,
            key = key,
            defaultValue = defaultValue,
            adapter = DataStoreIntAdapter
        )
    }

    override fun getFloat(key: String, defaultValue: Float): Preference<Float> {
        return DataStorePreference(
            store = this,
            key = key,
            defaultValue = defaultValue,
            adapter = DataStoreFloatAdapter
        )
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Preference<Boolean> {
        return DataStorePreference(
            store = this,
            key = key,
            defaultValue = defaultValue,
            adapter = DataStoreBooleanAdapter
        )
    }

    override fun getStringSet(key: String, defaultValue: Set<String>): Preference<Set<String>> {
        return DataStorePreference(
            store = this,
            key = key,
            defaultValue = defaultValue,
            adapter = DataStoreStringSetAdapter
        )
    }

    override fun <T> getObject(
        key: String,
        defaultValue: T,
        serializer: (T) -> String,
        deserializer: (String) -> T
    ): Preference<T> {
        return DataStorePreference(
            store = this,
            key = key,
            defaultValue = defaultValue,
            adapter = DataStoreObjectAdapter(serializer, deserializer)
        )
    }

    override fun <T> getJsonObject(
        key: String,
        defaultValue: T,
        serializer: KSerializer<T>,
        serializersModule: SerializersModule
    ): Preference<T> {
        return DataStorePreference(
            store = this,
            key = key,
            defaultValue = defaultValue,
            adapter = DataStoreJsonObjectAdapter(
                defaultValue = defaultValue,
                serializer = serializer,
                serializersModule = serializersModule
            )
        )
    }
}
