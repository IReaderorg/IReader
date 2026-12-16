package ireader.data.fonts

import io.ktor.client.call.body
import io.ktor.client.request.get
import ireader.core.http.HttpClients
import ireader.core.log.Log
import ireader.domain.usecases.fonts.GoogleFontsDownloader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Ktor-backed desktop Google Fonts downloader with local file caching.
 */
class GoogleFontsDownloaderImpl(
    private val httpClients: HttpClients
) : GoogleFontsDownloader {
    private val fontsDir = File(System.getProperty("user.home"), ".ireader/fonts/google").apply {
        mkdirs()
    }

    override suspend fun downloadFont(fontName: String): File? = withContext(Dispatchers.IO) {
        try {
            val cachedFont = getCachedFont(fontName)
            if (cachedFont != null && cachedFont.exists()) {
                Log.info("Using cached font: $fontName")
                return@withContext cachedFont
            }

            val fontFile = File(fontsDir, "${fontName.replace(" ", "")}.ttf")
            val cssUrl = "https://fonts.googleapis.com/css?family=${fontName.replace(" ", "+")}"

            val css: String = httpClients.default.get(cssUrl) {
                headers.append("User-Agent", "Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.0)")
            }.body()

            val fontUrlRegex = """url\((https://[^)]+\.(?:ttf|woff))\)""".toRegex()
            val matchResult = fontUrlRegex.find(css)
            var fontUrl = matchResult?.groupValues?.getOrNull(1)

            if (fontUrl == null || fontUrl.contains("woff2")) {
                val fontNameLower = fontName.lowercase().replace(" ", "-")
                fontUrl = "https://cdn.jsdelivr.net/fontsource/fonts/${fontNameLower}@latest/latin-400-normal.ttf"
            }

            try {
                val fontBytes: ByteArray = httpClients.default.get(fontUrl, block = {}).body()

                if (fontBytes.size > 4) {
                    val header = String(fontBytes.take(4).toByteArray())
                    if (header.startsWith("wOF")) {
                        Log.error("Font $fontName is WOFF/WOFF2 format, not supported by Compose Desktop")
                        return@withContext null
                    }
                }

                fontFile.writeBytes(fontBytes)

                if (!fontFile.canRead()) {
                    Log.error("Font file is not readable: ${fontFile.absolutePath}")
                    return@withContext null
                }

                return@withContext fontFile
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("Failed to download font $fontName", e)
            }

            Log.warn("Failed to download font: $fontName")
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error("Error downloading font $fontName: ${e.message}", e)
            null
        }
    }

    private fun getCachedFont(fontName: String): File? {
        val possibleFiles = listOf(
            File(fontsDir, "${fontName.replace(" ", "")}.ttf"),
            File(fontsDir, "${fontName.replace(" ", "")}.otf"),
            File(fontsDir, "${fontName.replace(" ", "-")}.ttf"),
            File(fontsDir, "${fontName.replace(" ", "-")}.otf")
        )
        return possibleFiles.firstOrNull { it.exists() }
    }

    override fun isFontCached(fontName: String): Boolean = getCachedFont(fontName) != null

    override fun clearCache() {
        try {
            fontsDir.listFiles()?.forEach { it.delete() }
            Log.info("Font cache cleared")
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error("Failed to clear font cache: ${e.message}", e)
        }
    }

    override fun getCacheSize(): Long = fontsDir.listFiles()?.sumOf { it.length() } ?: 0L
}
