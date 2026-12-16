package ireader.domain.usecases.fonts

import java.io.File

/**
 * Pure domain contract for downloading & caching Google Fonts on desktop.
 * Ktor implementation lives in `:data` (`ireader.data.fonts.GoogleFontsDownloaderImpl`).
 */
interface GoogleFontsDownloader {
    suspend fun downloadFont(fontName: String): File?
    fun isFontCached(fontName: String): Boolean
    fun clearCache()
    fun getCacheSize(): Long
}
