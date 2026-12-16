package ireader.domain.preferences.prefs

import ireader.core.prefs.Preference
import ireader.core.prefs.PreferenceStore
import ireader.domain.preferences.models.FontType
import ireader.domain.preferences.models.getDefaultFont
import ireader.domain.preferences.models.prefs.asFont

class AndroidUiPreferences(
    private val preferenceStore: PreferenceStore,
) : PlatformUiPreferences {

    companion object PreferenceKeys {
        const val SAVED_FONT_PREFERENCES = "reader_font_family"
    }

    override fun font(): Preference<FontType> {
        return preferenceStore.getString(SAVED_FONT_PREFERENCES, getDefaultFont().name).asFont()
    }
}
