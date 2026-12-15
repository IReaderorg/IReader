package ireader.domain.preferences.models.prefs

import ireader.core.prefs.Preference
import ireader.domain.preferences.models.FontType
import ireader.domain.preferences.models.getDefaultFont
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class FontPreferences(
    private val preference: Preference<String>,
) : Preference<FontType> {

    override fun key(): String {
        return preference.key()
    }
    override fun get(): FontType {
        return if (isSet()) {
            getFont()
        } else {
            getDefaultFont()
        }
    }


    private val localFontFamily = listOf<FontType>(
        FontType("Cooper Arabic", ireader.domain.models.common.FontFamilyModel.Custom("Cooper Arabic", "cooper_arabic"))
    )

    fun getFont(): FontType {
        val fontName = preference.get()
        
        // Check if it's a local font first
        localFontFamily.find { it.name == fontName }?.let { font ->
            return font
        }
        
        // Otherwise, it's a Google Font
        return kotlin.runCatching {
            // Return domain model with custom font (Google Font)
            // The actual FontFamily will be created by toComposeFontFamily() in the presentation layer
            FontType(
                fontName,
                ireader.domain.models.common.FontFamilyModel.Custom(fontName)
            )
        }.getOrElse {
            FontType("Lora", ireader.domain.models.common.FontFamilyModel.Custom("Lora"))
        }
    }

    override fun set(value: FontType) {
        if (value != getDefaultFont()) {
            preference.set(value.name)
        } else {
            preference.delete()
        }
    }

    override fun isSet(): Boolean {
        return preference.isSet()
    }

    override fun delete() {
        preference.delete()
    }

    override fun defaultValue(): FontType {
        return getDefaultFont()
    }

    override fun changes(): Flow<FontType> {
        return preference.changes()
            .map { get() }
    }

    override fun stateIn(scope: CoroutineScope): StateFlow<FontType> {
        return preference.changes().map { get() }.stateIn(scope, SharingStarted.Eagerly, get())
    }
}

fun Preference<String>.asFont(): FontPreferences {
    return FontPreferences(this)
}
