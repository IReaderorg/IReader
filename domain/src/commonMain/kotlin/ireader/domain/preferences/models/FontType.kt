package ireader.domain.preferences.models

import ireader.domain.models.common.FontFamilyModel
import ireader.domain.models.reading.ReaderTextDefaults

data class FontType(
    val name: String,
    val fontFamily: FontFamilyModel
)
fun getDefaultFont(): FontType {
    return FontType(ReaderTextDefaults.FONT_NAME, FontFamilyModel.Custom(ReaderTextDefaults.FONT_NAME))
}
