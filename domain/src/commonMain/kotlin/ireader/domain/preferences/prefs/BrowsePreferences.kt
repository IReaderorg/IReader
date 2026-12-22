package ireader.domain.preferences.prefs

import ireader.core.prefs.Preference
import ireader.core.prefs.PreferenceStore
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer

class BrowsePreferences(private val preferenceStore: PreferenceStore) {

    fun concurrentGlobalSearches(): Preference<Int> {
        return preferenceStore.getInt("browse_concurrent_searches", 3)
    }

    fun selectedLanguages(): Preference<Set<String>> {
        // Default to empty set which means "all languages"
        // This way users see all sources by default, not just English
        return preferenceStore.getStringSet("browse_selected_languages", emptySet())
    }

    fun searchTimeout(): Preference<Long> {
        return preferenceStore.getLong("browse_search_timeout", 30000L)
    }

    fun maxResultsPerSource(): Preference<Int> {
        return preferenceStore.getInt("browse_max_results", 25)
    }

    /** Per source id: global searches in a row that errored or found nothing (see orderGlobalSearchSources). */
    fun globalSearchSourceMisses(): Preference<Map<Long, Int>> {
        return preferenceStore.getJsonObject(
            "browse_global_search_misses",
            emptyMap(),
            MapSerializer(Long.serializer(), Int.serializer())
        )
    }

    fun excludeRemoteInstalledCatalogs(): Preference<Boolean> {
        return preferenceStore.getBoolean("browse_exclude_remote_installed", true)
    }
}
