package ireader.presentation.ui.home.sources.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ireader.domain.catalogs.interactor.GetCatalogsByType
import ireader.domain.preferences.prefs.BrowsePreferences
import ireader.i18n.UiText
import ireader.presentation.ui.core.viewmodel.BaseViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ireader.i18n.resources.*
import ireader.i18n.resources.language_added
import androidx.compose.runtime.Stable

class BrowseSettingsViewModel(
    private val browsePreferences: BrowsePreferences,
    private val getCatalogsByType: GetCatalogsByType,
) : BaseViewModel() {

    var state by mutableStateOf(BrowseSettingsState())
        private set

    init {
        // Load initial selected languages from preferences synchronously
        val initialSelectedLanguages = browsePreferences.selectedLanguages().get()
        val initialExcludeRemote = browsePreferences.excludeRemoteInstalledCatalogs().get()
        state = state.copy(
            selectedLanguages = initialSelectedLanguages,
            excludeRemoteInstalled = initialExcludeRemote
        )

        // Then observe changes
        browsePreferences.selectedLanguages().changes()
            .onEach { languages ->
                state = state.copy(selectedLanguages = languages)
            }
            .launchIn(scope)

        browsePreferences.excludeRemoteInstalledCatalogs().changes()
            .onEach { excludeRemote ->
                state = state.copy(excludeRemoteInstalled = excludeRemote)
            }
            .launchIn(scope)

        // Load available languages from installed extensions
        scope.launch {
            getCatalogsByType.subscribe(excludeRemoteInstalled = false)
                .collect { (pinned, unpinned, remote) ->
                    val allLanguages = buildSet {
                        // Get languages from installed sources
                        pinned.forEach { catalog ->
                            catalog.source?.lang?.let { add(it) }
                        }
                        unpinned.forEach { catalog ->
                            catalog.source?.lang?.let { add(it) }
                        }
                        // Get languages from remote sources
                        remote.forEach { catalog ->
                            add(catalog.lang)
                        }
                    }.sorted()

                    state = state.copy(availableLanguages = allLanguages)
                }
        }
    }

    // Language preferences are now stored in BrowsePreferences and observed by ExtensionViewModel

    fun toggleLanguage(languageCode: String) {
        scope.launch {
            val current = state.selectedLanguages.toMutableSet()
            if (languageCode in current) {
                current.remove(languageCode)
                // If empty after removal, it means "all languages"
                browsePreferences.selectedLanguages().set(current)
                showSnackBar(UiText.DynamicString(if (current.isEmpty()) "All languages selected" else "Language removed"))
            } else {
                current.add(languageCode)
                browsePreferences.selectedLanguages().set(current)
                showSnackBar(UiText.MStringResource(ireader.i18n.resources.Res.string.language_added))
            }
        }
    }

    fun selectAll() {
        scope.launch {
            val allLanguages = state.availableLanguages.toSet()
            browsePreferences.selectedLanguages().set(allLanguages)
            showSnackBar(UiText.DynamicString("All languages selected"))
        }
    }

    fun deselectAll() {
        scope.launch {
            // Empty set means "all languages"
            val allLanguages = emptySet<String>()
            browsePreferences.selectedLanguages().set(allLanguages)
            showSnackBar(UiText.DynamicString("All languages selected"))
        }
    }

    fun toggleExcludeRemoteInstalled(exclude: Boolean) {
        browsePreferences.excludeRemoteInstalledCatalogs().set(exclude)
    }
}

@Stable
data class BrowseSettingsState(
    val availableLanguages: List<String> = emptyList(),
    val selectedLanguages: Set<String> = emptySet(), // Empty = all languages
    val excludeRemoteInstalled: Boolean = true
)
