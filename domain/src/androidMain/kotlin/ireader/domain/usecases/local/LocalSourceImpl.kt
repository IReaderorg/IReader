package ireader.domain.usecases.local

import android.content.Context
import ireader.core.source.LocalCatalogSource
import ireader.core.source.LocalSource
import ireader.core.source.model.ChapterInfo
import ireader.core.source.model.Command
import ireader.core.source.model.CommandList
import ireader.core.source.model.FilterList
import ireader.core.source.model.Listing
import ireader.core.source.model.LocalNovelDetails
import ireader.core.source.model.MangaInfo
import ireader.core.source.model.MangasPageInfo
import ireader.core.source.model.Page
import ireader.core.source.model.Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.parser.Parser
import java.io.File
import java.util.zip.ZipFile

/**
 * Android implementation of LocalCatalogSource
 * Scans local storage for novels following the Tachiyomi/Mihon folder structure
 */
class LocalSourceImpl(
    private val context: Context
) : LocalCatalogSource {
    
    override val id: Long = LocalSource.SOURCE_ID
    override val name: String = "Local Source"
    override val lang: String = "en"
    
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }
    
    private fun getLocalDirectory(): File {
        val baseDir = context.getExternalFilesDir(null) ?: context.filesDir
        return File(baseDir, LocalSource.LOCAL_FOLDER_NAME).apply {
            if (!exists()) mkdirs()
        }
    }
    
    override suspend fun scanLocalNovels(): List<MangaInfo> = withContext(Dispatchers.IO) {
        val localDir = getLocalDirectory()
        val novels = mutableListOf<MangaInfo>()
        
        localDir.listFiles()?.filter { it.isDirectory }?.forEach { novelFolder ->
            try {
                val novelInfo = parseNovelFolder(novelFolder)
                novels.add(novelInfo)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                ireader.core.log.Log.debug { "Failed to parse novel folder ${novelFolder.name}: ${e.message}" }
            }
        }
        
        novels.sortedBy { it.title }
    }
    
    private fun parseNovelFolder(folder: File): MangaInfo {
        val folderName = folder.name
        val detailsFile = File(folder, "details.json")
        val coverFile = File(folder, "cover.jpg").takeIf { it.exists() }
            ?: File(folder, "cover.png").takeIf { it.exists() }
        
        // Parse details.json if it exists
        val details = if (detailsFile.exists()) {
            try {
                json.decodeFromString<LocalNovelDetails>(detailsFile.readText())
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                ireader.core.log.Log.debug { "Failed to parse details.json in $folderName: ${e.message}" }
                null
            }
        } else null
        
        return MangaInfo(
            key = "local_${folderName}",
            title = details?.title ?: folderName,
            author = details?.author ?: "",
            artist = details?.artist ?: "",
            description = details?.description ?: "",
            genres = details?.genre ?: emptyList(),
            status = details?.toStatus() ?: MangaInfo.UNKNOWN,
            cover = coverFile?.absolutePath ?: ""
        )
    }
    
    override suspend fun scanNovelChapters(novelKey: String): List<ChapterInfo> = withContext(Dispatchers.IO) {
        val folderName = novelKey.removePrefix("local_")
        val novelFolder = File(getLocalDirectory(), folderName)
        
        if (!novelFolder.exists() || !novelFolder.isDirectory) {
            return@withContext emptyList()
        }
        
        val chapters = mutableListOf<ChapterInfo>()
        
        novelFolder.listFiles()
            ?.filter { it.isFile && it.extension.lowercase() in supportedFormats }
            ?.sortedBy { it.name }
            ?.forEachIndexed { index, file ->
                try {
                    val chapterInfo = parseChapterFile(file, novelKey, index)
                    chapters.add(chapterInfo)
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    ireader.core.log.Log.debug { "Failed to parse chapter file ${file.name}: ${e.message}" }
                }
            }
        
        chapters
    }
    
    private fun parseChapterFile(file: File, novelKey: String, index: Int): ChapterInfo {
        val fileName = file.nameWithoutExtension
        
        // Use a delimiter that won't appear in folder names
        return ChapterInfo(
            key = "local_${novelKey}|||${file.name}",
            name = fileName,
            dateUpload = file.lastModified(),
            number = index.toFloat(),
            type = ChapterInfo.NOVEL
        )
    }
    
    override suspend fun readChapterFile(chapterKey: String): List<Page> = withContext(Dispatchers.IO) {
        ireader.core.log.Log.debug { "LocalSource: Reading chapter with key: $chapterKey" }
        
        // Extract novel folder and file name from key
        // Format: local_local_FolderName|||FileName.ext
        val withoutPrefix = chapterKey.removePrefix("local_local_")
        ireader.core.log.Log.debug { "LocalSource: After removing prefix: $withoutPrefix" }
        
        val parts = withoutPrefix.split("|||")
        if (parts.size != 2) {
            ireader.core.log.Log.debug { "LocalSource: ERROR - Could not split key into parts. Parts: $parts" }
            return@withContext emptyList()
        }
        
        val folderName = parts[0]
        val fileName = parts[1]
        ireader.core.log.Log.debug { "LocalSource: Folder: $folderName, File: $fileName" }
        
        val localDir = getLocalDirectory()
        ireader.core.log.Log.debug { "LocalSource: Local directory: ${localDir.absolutePath}" }
        
        val novelFolder = File(localDir, folderName)
        val file = File(novelFolder, fileName)
        ireader.core.log.Log.debug { "LocalSource: Looking for file: ${file.absolutePath}" }
        ireader.core.log.Log.debug { "LocalSource: File exists: ${file.exists()}" }
        
        if (!file.exists()) {
            ireader.core.log.Log.debug { "LocalSource: ERROR - File does not exist!" }
            return@withContext emptyList()
        }
        
        val result = when (file.extension.lowercase()) {
            "epub" -> {
                ireader.core.log.Log.debug { "LocalSource: Reading as EPUB" }
                readEpubFile(file)
            }
            "txt" -> {
                ireader.core.log.Log.debug { "LocalSource: Reading as TXT" }
                readTextFile(file)
            }
            else -> {
                ireader.core.log.Log.debug { "LocalSource: ERROR - Unsupported file extension: ${file.extension}" }
                emptyList()
            }
        }
        
        ireader.core.log.Log.debug { "LocalSource: Read ${result.size} pages" }
        result
    }
    
    private fun readEpubFile(file: File): List<Page> {
        val pages = mutableListOf<Page>()
        
        try {
            ZipFile(file).use { zip ->
                val opfEntry = findOpfFile(zip) ?: return emptyList()
                val opfContent = zip.getInputStream(opfEntry).bufferedReader().readText()
                val opfDoc = Ksoup.parse(opfContent, Parser.xmlParser())
                
                val opfPath = opfEntry.name
                val basePath = if (opfPath.contains("/")) opfPath.substringBeforeLast("/") + "/" else ""
                
                // Get spine items
                val spineItems = opfDoc.select("spine itemref")
                val manifestItems = opfDoc.select("manifest item").associateBy { it.attr("id") }
                
                spineItems.forEach { itemref ->
                    val idref = itemref.attr("idref")
                    val manifestItem = manifestItems[idref]
                    val href = manifestItem?.attr("href") ?: return@forEach
                    
                    val fullPath = basePath + href
                    val entry = zip.getEntry(fullPath) ?: return@forEach
                    
                    try {
                        val html = zip.getInputStream(entry).bufferedReader().readText()
                        val doc = Ksoup.parse(html)
                        
                        doc.select("h1, h2, h3, h4, h5, h6, p, blockquote, pre, li").forEach { element ->
                            val text = element.text().trim()
                            if (text.isNotBlank()) {
                                pages.add(Text(text))
                            }
                        }
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        ireader.core.log.Log.debug { "Failed to read EPUB content: ${e.message}" }
                    }
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            ireader.core.log.Log.debug { "Failed to read EPUB file: ${e.message}" }
        }
        
        return pages
    }
    
    private fun readTextFile(file: File): List<Page> {
        return try {
            val content = file.readText()
            // Split by paragraphs (double newline) or single newline
            content.split(Regex("\n\n+|\n"))
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .map { Text(it) }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            ireader.core.log.Log.debug { "Failed to read text file: ${e.message}" }
            emptyList()
        }
    }
    
    private fun findOpfFile(zip: ZipFile): java.util.zip.ZipEntry? {
        val containerEntry = zip.getEntry("META-INF/container.xml")
        if (containerEntry != null) {
            val containerXml = zip.getInputStream(containerEntry).bufferedReader().readText()
            val doc = Ksoup.parse(containerXml, Parser.xmlParser())
            val rootfile = doc.selectFirst("rootfile[full-path]")
            val opfPath = rootfile?.attr("full-path")
            if (opfPath != null) {
                return zip.getEntry(opfPath)
            }
        }
        
        return zip.entries().asSequence().find { it.name.endsWith(".opf") }
    }
    
    // CatalogSource implementation
    override suspend fun getMangaList(sort: Listing?, page: Int): MangasPageInfo {
        val novels = scanLocalNovels()
        return MangasPageInfo(novels, hasNextPage = false)
    }
    
    override suspend fun getMangaList(filters: FilterList, page: Int): MangasPageInfo {
        return getMangaList(null, page)
    }
    
    override fun getListings(): List<Listing> {
        return listOf(
            object : Listing("All") {}
        )
    }
    
    override fun getFilters(): FilterList {
        return emptyList()
    }
    
    override fun getCommands(): CommandList {
        return emptyList()
    }
    
    override suspend fun getMangaDetails(manga: MangaInfo, commands: List<Command<*>>): MangaInfo {
        return manga
    }
    
    override suspend fun getChapterList(manga: MangaInfo, commands: List<Command<*>>): List<ChapterInfo> {
        return scanNovelChapters(manga.key)
    }
    
    override suspend fun getPageList(chapter: ChapterInfo, commands: List<Command<*>>): List<Page> {
        return readChapterFile(chapter.key)
    }
    
    override fun getLocalFolderPath(): String {
        return getLocalDirectory().absolutePath
    }
    
    companion object {
        private val supportedFormats = setOf("epub", "txt")
    }
}
