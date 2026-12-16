package ireader.domain.usecases.fonts

import com.fleeksoft.ksoup.Ksoup
import ireader.core.prefs.PreferenceStore
import ireader.domain.utils.extensions.currentTimeToLong
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Pure domain contract for fetching the remote Google Fonts directory XML.
 * Ktor implementation lives in `:data` (`ireader.data.fonts.KtorRemoteFontCatalog`).
 */
fun interface RemoteFontCatalog {
    suspend fun fetchDirectoryXml(): String
}

class FontUseCase(
    private val remoteFontCatalog: RemoteFontCatalog,
    private val preferenceStore: PreferenceStore,
) {
    private var cachedFonts: List<String>? = null
    private var lastFetchTime: Long = 0
    private val cacheValidityDuration = 24 * 60 * 60 * 1000L // 24 hours

    private val fontListPref = preferenceStore.getString("cached_font_list", "")
    private val fontListTimePref = preferenceStore.getLong("cached_font_list_time", 0L)

    suspend fun getRemoteFonts(): List<String> {
        val currentTime = currentTimeToLong()

        if (cachedFonts != null && (currentTime - lastFetchTime) < cacheValidityDuration) {
            return cachedFonts!!
        }

        val persistedTime = fontListTimePref.get()
        if ((currentTime - persistedTime) < cacheValidityDuration) {
            val persistedFonts = fontListPref.get()
            if (persistedFonts.isNotEmpty()) {
                try {
                    val fonts = Json.decodeFromString<List<String>>(persistedFonts)
                    if (fonts.isNotEmpty()) {
                        cachedFonts = fonts
                        lastFetchTime = persistedTime
                        return fonts
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    ireader.core.log.Log.error("Failed to decode cached fonts", e)
                }
            }
        }

        return try {
            val response = remoteFontCatalog.fetchDirectoryXml()
            val fonts = Ksoup.parse(response).select("family").map { it.attr("name") }

            cachedFonts = fonts
            lastFetchTime = currentTime

            try {
                fontListPref.set(Json.encodeToString(fonts))
                fontListTimePref.set(currentTime)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                ireader.core.log.Log.error("Failed to persist font cache", e)
            }

            fonts
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ireader.core.log.Log.error("Failed to fetch fonts from API", e)

            cachedFonts?.let { return it }

            val persistedFonts = fontListPref.get()
            if (persistedFonts.isNotEmpty()) {
                try {
                    val fonts = Json.decodeFromString<List<String>>(persistedFonts)
                    if (fonts.isNotEmpty()) {
                        cachedFonts = fonts
                        return fonts
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (decodeError: Exception) {
                    ireader.core.log.Log.error("Failed to decode persisted fonts as fallback", decodeError)
                }
            }

            throw e
        }
    }

    fun clearCache() {
        cachedFonts = null
        lastFetchTime = 0
        fontListPref.delete()
        fontListTimePref.delete()
    }
}
