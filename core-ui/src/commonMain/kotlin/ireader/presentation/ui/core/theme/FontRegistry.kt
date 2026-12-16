package ireader.presentation.ui.core.theme

import androidx.compose.ui.text.font.FontFamily
import ireader.core.io.VirtualFile
import ireader.domain.models.fonts.CustomFont
import ireader.core.util.synchronized

/**
 * Registry for managing custom fonts and their FontFamily objects
 */
object FontRegistry {
    private val lock = Any()
    private val fontFamilyCache = mutableMapOf<String, FontFamily>()
    
    /**
     * Load a font from file and create a FontFamily
     * @param font The CustomFont to load
     * @return FontFamily or null if loading fails
     */
    suspend fun loadFontFamily(font: CustomFont, fontFile: VirtualFile): FontFamily? {
        // Check cache first
        synchronized(lock) {
            fontFamilyCache[font.id]?.let { return it }
        }
        
        return try {
            if (!fontFile.exists()) {
                return null
            }
            
            // Create FontFamily from file
            val fontFamily = createFontFamilyFromFile(fontFile)
            
            // Cache it
            synchronized(lock) {
                fontFamilyCache[font.id] = fontFamily
            }
            fontFamily
        } catch (e: Exception) {
            ireader.core.log.Log.error(e, "Unexpected error")
            null
        }
    }
    
    /**
     * Get a cached FontFamily by font ID
     */
    fun getFontFamily(fontId: String): FontFamily? {
        return synchronized(lock) { fontFamilyCache[fontId] }
    }
    
    /**
     * Remove a font from the cache
     */
    fun removeFontFamily(fontId: String) {
        synchronized(lock) {
            fontFamilyCache.remove(fontId)
        }
    }
    
    /**
     * Clear all cached fonts
     */
    fun clearCache() {
        synchronized(lock) {
            fontFamilyCache.clear()
        }
    }
    
    /**
     * Validate if a file is a valid font file by checking magic bytes
     * @param file The file to validate
     * @return true if valid TTF or OTF file
     */
    suspend fun validateFontFile(file: VirtualFile): Boolean {
        if (!file.exists()) {
            return false
        }
        
        return try {
            val bytes = file.readBytes()
            if (bytes.size < 4) {
                return false
            }
            
            val header = bytes.take(4).toByteArray()
            
            // Check for TTF magic bytes: 0x00 0x01 0x00 0x00 or "true" or "typ1"
            // Check for OTF magic bytes: "OTTO"
            when {
                // TTF: 0x00010000
                header[0] == 0x00.toByte() && header[1] == 0x01.toByte() && 
                header[2] == 0x00.toByte() && header[3] == 0x00.toByte() -> true
                
                // TTF: "true"
                header[0] == 't'.code.toByte() && header[1] == 'r'.code.toByte() && 
                header[2] == 'u'.code.toByte() && header[3] == 'e'.code.toByte() -> true
                
                // TTF: "typ1"
                header[0] == 't'.code.toByte() && header[1] == 'y'.code.toByte() && 
                header[2] == 'p'.code.toByte() && header[3] == '1'.code.toByte() -> true
                
                // OTF: "OTTO"
                header[0] == 'O'.code.toByte() && header[1] == 'T'.code.toByte() && 
                header[2] == 'T'.code.toByte() && header[3] == 'O'.code.toByte() -> true
                
                else -> false
            }
        } catch (e: Exception) {
            ireader.core.log.Log.error(e, "Unexpected error")
            false
        }
    }
}

/**
 * Platform-specific font family creation
 */
expect suspend fun createFontFamilyFromFile(file: VirtualFile): FontFamily
