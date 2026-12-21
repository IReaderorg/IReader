package ireader.domain.epub
import ireader.domain.utils.extensions.ioDispatcher

import ireader.core.log.Log
import ireader.core.source.model.ImageBase64
import ireader.core.source.model.ImageUrl
import ireader.core.source.model.Page
import ireader.core.source.model.Text
import ireader.core.util.IO
import ireader.core.util.randomUUID
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.models.entities.ChapterSorting
import ireader.domain.models.epub.ChapterExportSort
import ireader.domain.models.epub.EpubChapter
import ireader.domain.models.epub.EmbeddedImage
import ireader.domain.models.epub.EpubMetadata
import ireader.domain.models.epub.ExportOptions
import ireader.domain.usecases.epub.HtmlContentCleaner
import ireader.domain.utils.extensions.currentTimeToLong
import ireader.domain.utils.extensions.formatIsoDate
import ireader.domain.utils.extensions.formatIsoDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import okio.SYSTEM
import okio.buffer
import okio.ByteString.Companion.decodeBase64
import okio.use

/**
 * EPUB 3.0 Builder that creates valid EPUB files with proper structure,
 * metadata, and formatting options.
 * Uses Okio for KMP-compatible file operations.
 */
class EpubBuilder(
    private val remoteBytesFetcher: RemoteBytesFetcher,
    private val fileSystem: FileSystem
) {
    
    /**
     * Creates an EPUB file from a book and its chapters
     * 
     * @param book The book to export
     * @param chapters The chapters to include
     * @param options Export configuration options
     * @param outputUri The destination file path
     * @param tempDirPath Optional custom temp directory path (for Android compatibility)
     * @param translationsMap Optional map of chapter ID to translated chapter for translated export
     * @return Result containing the file path or an error
     */
    suspend fun createEpub(
        book: Book,
        chapters: List<Chapter>,
        options: ExportOptions,
        outputUri: String,
        tempDirPath: String? = null,
        translationsMap: Map<Long, ireader.domain.models.entities.TranslatedChapter> = emptyMap()
    ): Result<String> = withContext(ioDispatcher) {
        try {
            // Create temporary directory for EPUB structure
            val tempDir = createTempDirectory(tempDirPath)
            
            // Build EPUB structure
            createEpubStructure(tempDir)
            createMimetypeFile(tempDir)
            createContainerXml(tempDir)
            
            // Process chapters (with optional translated content) - includes image download
            val epubChapters = processChapters(chapters, options, translationsMap)
            
            // Download cover image first to determine actual format
            var coverExtension = "jpg"
            var coverMediaType = "image/jpeg"
            var coverEmbedded = false
            if (options.includeCover && book.cover.isNotEmpty()) {
                val coverResult = downloadAndEmbedCover(tempDir, book.cover)
                if (coverResult != null) {
                    coverExtension = coverResult.first
                    coverMediaType = coverResult.second
                    coverEmbedded = true
                    // Write a dedicated cover XHTML page so readers such as
                    // Google Play Books and Kindle render the cover from the
                    // front of the reading order, not just the manifest property.
                    createCoverPage(tempDir, coverExtension)
                }
            }
            
            // Save embedded chapter images
            epubChapters.forEach { chapter ->
                chapter.images.forEach { image ->
                    val imageFile = tempDir / "OEBPS" / "Images" / image.fileName
                    fileSystem.sink(imageFile).buffer().use { it.write(image.data) }
                }
            }
            
            // Generate metadata
            val metadata = createMetadata(book)
            
            // Create EPUB files
            createSynopsisPage(tempDir, book)
            createContentOpf(tempDir, book, metadata, epubChapters, options, coverExtension, coverMediaType, coverEmbedded)
            createTocNcx(tempDir, metadata, epubChapters)
            createNavDocument(tempDir, epubChapters)
            createChapterFiles(tempDir, epubChapters, options)
            
            // Package as ZIP
            val epubFile = packageAsEpub(tempDir, outputUri)
            
            // Cleanup temp directory
            cleanupTempDirectory(tempDir)
            
            Result.success(epubFile)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error("EPUB creation failed", e)
            Result.failure(e)
        }
    }
    
    private fun createTempDirectory(customPath: String? = null): Path {
        val basePath = customPath ?: FileSystem.SYSTEM_TEMPORARY_DIRECTORY.toString()
        val tempDir = "$basePath/epub_${randomUUID()}".toPath()
        if (!fileSystem.exists(tempDir)) {
            fileSystem.createDirectories(tempDir)
        }
        return tempDir
    }
    
    private fun createEpubStructure(baseDir: Path) {
        fileSystem.createDirectories(baseDir / "META-INF")
        fileSystem.createDirectories(baseDir / "OEBPS")
        fileSystem.createDirectories(baseDir / "OEBPS" / "Text")
        fileSystem.createDirectories(baseDir / "OEBPS" / "Styles")
        fileSystem.createDirectories(baseDir / "OEBPS" / "Images")
    }
    
    private fun createMimetypeFile(baseDir: Path) {
        fileSystem.sink(baseDir / "mimetype").buffer().use { it.writeUtf8("application/epub+zip") }
    }
    
    private fun createContainerXml(baseDir: Path) {
        val containerXml = """<?xml version="1.0" encoding="UTF-8"?>
<container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
    <rootfiles>
        <rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/>
    </rootfiles>
</container>"""
        fileSystem.sink(baseDir / "META-INF" / "container.xml").buffer().use { it.writeUtf8(containerXml) }
    }
    
    private fun createMetadata(book: Book): EpubMetadata {
        val currentDate = currentTimeToLong().formatIsoDate()
        return EpubMetadata(
            title = book.title,
            author = book.author.ifEmpty { "Unknown" },
            identifier = "urn:uuid:${randomUUID()}",
            date = currentDate,
            description = book.description.takeIf { it.isNotBlank() }
        )
    }
    
    private suspend fun processChapters(
        chapters: List<Chapter>, 
        options: ExportOptions,
        translationsMap: Map<Long, ireader.domain.models.entities.TranslatedChapter> = emptyMap()
    ): List<EpubChapter> {
        val preSorted = if (options.selectedChapters.isEmpty()) {
            chapters
        } else {
            chapters.filter { it.id in options.selectedChapters }
        }.sortedWith(ChapterSorting.comparatorFor(options.sortType, options.sortAscending))

        // Default descending has no meaningful comparator (compareBy{0}.reversed() is still identity),
        // so reverse the input order explicitly.
        val selectedChapters = if (options.sortType == ChapterExportSort.Default && !options.sortAscending) {
            preSorted.reversed()
        } else {
            preSorted
        }
        
        val result = mutableListOf<EpubChapter>()
        
        for ((index, chapter) in selectedChapters.withIndex()) {
            // Use translated content if available and requested
            val contentPages = withoutRepeatedTitle(
                if (options.useTranslatedContent && translationsMap.containsKey(chapter.id)) {
                    translationsMap[chapter.id]?.translatedContent ?: chapter.content
                } else {
                    chapter.content
                },
                chapter.name
            )

            val images = mutableListOf<EmbeddedImage>()
            var imageCounter = 0
            
            val contentParts = mutableListOf<String>()
            for (page in contentPages) {
                when (page) {
                    is Text -> contentParts.add(page.text)
                    is ImageUrl -> {
                        if (options.includeImages) {
                            imageCounter++
                            val fileName = "chapter${index}_img${imageCounter}"
                            try {
                                val imageBytes = remoteBytesFetcher.fetchBytes(page.url)
                                val (extension, mediaType) = detectImageFormat(imageBytes)
                                val actualFileName = "$fileName.$extension"
                                images.add(EmbeddedImage(actualFileName, mediaType, imageBytes))
                                contentParts.add("""<img src="../Images/$actualFileName" alt="Image"/>""")
                            } catch (e: kotlinx.coroutines.CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Log.warn { "Failed to download image from ${page.url}: ${e.message}" }
                            }
                        }
                    }
                    is ImageBase64 -> {
                        if (options.includeImages) {
                            imageCounter++
                            val fileName = "chapter${index}_img${imageCounter}"
                            try {
                                val imageBytes = page.data.decodeBase64()?.toByteArray() ?: ByteArray(0)
                                val (extension, mediaType) = detectImageFormat(imageBytes)
                                val actualFileName = "$fileName.$extension"
                                images.add(EmbeddedImage(actualFileName, mediaType, imageBytes))
                                contentParts.add("""<img src="../Images/$actualFileName" alt="Image"/>""")
                            } catch (e: kotlinx.coroutines.CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Log.warn { "Failed to decode base64 image: ${e.message}" }
                            }
                        }
                    }
                    else -> {}
                }
            }
            
            result.add(EpubChapter(
                id = "chapter${index}",
                title = chapter.name,
                content = contentParts.joinToString("\n\n"),
                order = index,
                fileName = "Text/chapter${index}.xhtml",
                images = images
            ))
        }
        
        return result
    }
    
    private fun createContentOpf(
        baseDir: Path,
        book: Book,
        metadata: EpubMetadata,
        chapters: List<EpubChapter>,
        options: ExportOptions,
        coverExtension: String = "jpg",
        coverMediaType: String = "image/jpeg",
        coverEmbedded: Boolean = false
    ) {
        val currentDate = currentTimeToLong().formatIsoDateTime()
        
        val contentOpf = buildString {
            appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
            appendLine("""<package version="3.0" xmlns="http://www.idpf.org/2007/opf" unique-identifier="BookId">""")
            
            // Metadata section - Enhanced for Google Books/Kindle compatibility
            appendLine("  <metadata xmlns:dc=\"http://purl.org/dc/elements/1.1/\" xmlns:opf=\"http://www.idpf.org/2007/opf\">")
            
            // Required metadata
            appendLine("    <dc:title>${metadata.title.escapeXml()}</dc:title>")
            appendLine("    <dc:creator opf:role=\"aut\">${metadata.author.escapeXml()}</dc:creator>")
            appendLine("    <dc:language>${metadata.language}</dc:language>")
            appendLine("    <dc:identifier id=\"BookId\">${metadata.identifier}</dc:identifier>")
            
            // Optional but recommended metadata
            appendLine("    <dc:publisher>${metadata.publisher}</dc:publisher>")
            appendLine("    <dc:date>${metadata.date}</dc:date>")
            
            // Description (important for Google Books)
            val description = metadata.description
            if (!description.isNullOrBlank()) {
                appendLine("    <dc:description>${description.escapeXml()}</dc:description>")
            } else {
                // Provide default description if none exists
                appendLine("    <dc:description>Exported from IReader</dc:description>")
            }
            
            // Generator (helps identify source)
            appendLine("    <meta property=\"dcterms:generator\">IReader EPUB Exporter</meta>")
            
            // Modified date (required for EPUB 3.0)
            appendLine("    <meta property=\"dcterms:modified\">$currentDate</meta>")
            
            // Cover meta tag for EPUB 2.0 compatibility (required by Google Books).
            // Only emit when the cover image was actually embedded so the
            // referenced manifest item always exists.
            if (coverEmbedded) {
                appendLine("    <meta name=\"cover\" content=\"cover-image\"/>")
            }
            
            appendLine("  </metadata>")
            
            // Manifest section
            appendLine("  <manifest>")
            appendLine("    <item id=\"nav\" href=\"nav.xhtml\" media-type=\"application/xhtml+xml\" properties=\"nav\"/>")
            appendLine("    <item id=\"ncx\" href=\"toc.ncx\" media-type=\"application/x-dtbncx+xml\"/>")
            appendLine("    <item id=\"style\" href=\"Styles/style.css\" media-type=\"text/css\"/>")
            appendLine("    <item id=\"synopsis-page\" href=\"Text/synopsis.xhtml\" media-type=\"application/xhtml+xml\"/>")
            chapters.forEach { chapter ->
                appendLine("    <item id=\"${chapter.id}\" href=\"${chapter.fileName}\" media-type=\"application/xhtml+xml\"/>")
            }
            if (coverEmbedded) {
                appendLine("    <item id=\"cover-image\" href=\"Images/cover.$coverExtension\" media-type=\"$coverMediaType\" properties=\"cover-image\"/>")
                appendLine("    <item id=\"cover-page\" href=\"Text/cover.xhtml\" media-type=\"application/xhtml+xml\"/>")
            }
            // Embed chapter images in manifest
            val allImages = chapters.flatMap { it.images }
            allImages.forEach { image ->
                appendLine("    <item id=\"${image.fileName}\" href=\"Images/${image.fileName}\" media-type=\"${image.mediaType}\"/>")
            }
            appendLine("  </manifest>")
            
            // Spine section
            appendLine("  <spine toc=\"ncx\">")
            // Cover page must open the reading order so Google Books / Kindle
            // display it as the book cover.
            if (coverEmbedded) {
                appendLine("    <itemref idref=\"cover-page\" linear=\"yes\"/>")
            }
            appendLine("    <itemref idref=\"synopsis-page\" linear=\"yes\"/>")
            appendLine("    <itemref idref=\"nav\"/>")
            chapters.forEach { chapter ->
                appendLine("    <itemref idref=\"${chapter.id}\"/>")
            }
            appendLine("  </spine>")
            
            appendLine("</package>")
        }
        
        fileSystem.sink(baseDir / "OEBPS" / "content.opf").buffer().use { it.writeUtf8(contentOpf) }
    }
    
    private fun createTocNcx(baseDir: Path, metadata: EpubMetadata, chapters: List<EpubChapter>) {
        val tocNcx = buildString {
            appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
            appendLine("""<!DOCTYPE ncx PUBLIC "-//NISO//DTD ncx 2005-1//EN" "http://www.daisy.org/z3986/2005/ncx-2005-1.dtd">""")
            appendLine("""<ncx xmlns="http://www.daisy.org/z3986/2005/ncx/" version="2005-1">""")
            appendLine("  <head>")
            appendLine("    <meta name=\"dtb:uid\" content=\"${metadata.identifier}\"/>")
            appendLine("    <meta name=\"dtb:depth\" content=\"1\"/>")
            appendLine("    <meta name=\"dtb:totalPageCount\" content=\"0\"/>")
            appendLine("    <meta name=\"dtb:maxPageNumber\" content=\"0\"/>")
            appendLine("  </head>")
            appendLine("  <docTitle>")
            appendLine("    <text>${metadata.title.escapeXml()}</text>")
            appendLine("  </docTitle>")
            appendLine("  <navMap>")
            appendLine("    <navPoint id=\"navPoint-synopsis\" playOrder=\"1\">")
            appendLine("      <navLabel>")
            appendLine("        <text>Synopsis</text>")
            appendLine("      </navLabel>")
            appendLine("      <content src=\"Text/synopsis.xhtml\"/>")
            appendLine("    </navPoint>")
            
            chapters.forEachIndexed { index, chapter ->
                appendLine("    <navPoint id=\"navPoint-${index + 2}\" playOrder=\"${index + 2}\">")
                appendLine("      <navLabel>")
                appendLine("        <text>${chapter.title.escapeXml()}</text>")
                appendLine("      </navLabel>")
                appendLine("      <content src=\"${chapter.fileName}\"/>")
                appendLine("    </navPoint>")
            }
            
            appendLine("  </navMap>")
            appendLine("</ncx>")
        }
        
        fileSystem.sink(baseDir / "OEBPS" / "toc.ncx").buffer().use { it.writeUtf8(tocNcx) }
    }
    
    private fun createNavDocument(baseDir: Path, chapters: List<EpubChapter>) {
        val navXhtml = buildString {
            appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
            appendLine("""<!DOCTYPE html>""")
            appendLine("""<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">""")
            appendLine("<head>")
            appendLine("  <meta charset=\"UTF-8\"/>")
            appendLine("  <title>Table of Contents</title>")
            appendLine("  <link rel=\"stylesheet\" type=\"text/css\" href=\"Styles/style.css\"/>")
            appendLine("</head>")
            appendLine("<body>")
            appendLine("  <nav epub:type=\"toc\" id=\"toc\">")
            appendLine("    <h1>Table of Contents</h1>")
            appendLine("    <ol>")
            appendLine("      <li><a href=\"Text/synopsis.xhtml\">Synopsis</a></li>")
            
            chapters.forEach { chapter ->
                appendLine("      <li><a href=\"${chapter.fileName}\">${chapter.title.escapeXml()}</a></li>")
            }
            
            appendLine("    </ol>")
            appendLine("  </nav>")
            appendLine("</body>")
            appendLine("</html>")
        }
        
        fileSystem.sink(baseDir / "OEBPS" / "nav.xhtml").buffer().use { it.writeUtf8(navXhtml) }
    }
    
    /**
     * Writes a dedicated cover page (OEBPS/Text/cover.xhtml) that references the
     * embedded cover image. Many readers (Google Play Books, several Kindle
     * ingestion paths) derive the displayed cover from a cover page at the front
     * of the reading order rather than from the `cover-image` manifest property
     * alone, so this page is wired in as the first spine entry.
     *
     * Must only be called after the cover image was successfully embedded so the
     * referenced image always exists.
     */
    private fun createCoverPage(baseDir: Path, coverExtension: String) {
        val coverXhtml = buildString {
            appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
            appendLine("""<!DOCTYPE html>""")
            appendLine("""<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">""")
            appendLine("<head>")
            appendLine("  <meta charset=\"UTF-8\"/>")
            appendLine("  <title>Cover</title>")
            appendLine("  <link rel=\"stylesheet\" type=\"text/css\" href=\"../Styles/style.css\"/>")
            appendLine("</head>")
            appendLine("<body>")
            appendLine("  <section epub:type=\"cover\" id=\"cover\">")
            appendLine("    <img src=\"../Images/cover.$coverExtension\" alt=\"Cover\"/>")
            appendLine("  </section>")
            appendLine("</body>")
            appendLine("</html>")
        }

        fileSystem.sink(baseDir / "OEBPS" / "Text" / "cover.xhtml").buffer().use { it.writeUtf8(coverXhtml) }
    }

    /**
     * Writes a dedicated synopsis & book info page (OEBPS/Text/synopsis.xhtml)
     * containing title, author, status, genres, and full description.
     */
    private fun createSynopsisPage(baseDir: Path, book: Book) {
        val synopsisXhtml = buildString {
            appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
            appendLine("""<!DOCTYPE html>""")
            appendLine("""<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">""")
            appendLine("<head>")
            appendLine("  <meta charset=\"UTF-8\"/>")
            appendLine("  <title>${book.title.escapeXml()}</title>")
            appendLine("  <link rel=\"stylesheet\" type=\"text/css\" href=\"../Styles/style.css\"/>")
            appendLine("</head>")
            appendLine("<body>")
            appendLine("  <section epub:type=\"frontmatter\" id=\"synopsis\">")
            appendLine("    <h1 class=\"book-title\">${book.title.escapeXml()}</h1>")
            appendLine("    <div class=\"book-info\">")
            appendLine("      <p class=\"book-author\"><strong>Author:</strong> ${book.author.ifEmpty { "Unknown" }.escapeXml()}</p>")
            val statusStr = when (book.status) {
                1L -> "Ongoing"
                2L -> "Completed"
                3L -> "Licensed"
                4L -> "Publishing Finished"
                5L -> "Cancelled"
                6L -> "On Hiatus"
                else -> null
            }
            if (statusStr != null) {
                appendLine("      <p class=\"book-status\"><strong>Status:</strong> $statusStr</p>")
            }
            if (book.genres.isNotEmpty()) {
                val genresStr = book.genres.joinToString(", ") { it.escapeXml() }
                appendLine("      <p class=\"book-genres\"><strong>Genres:</strong> $genresStr</p>")
            }
            appendLine("    </div>")
            appendLine("    <hr class=\"divider\"/>")
            appendLine("    <h2>Synopsis</h2>")
            appendLine("    <div class=\"book-description\">")
            val desc = book.description.ifBlank { "No description available." }
            val cleanedDesc = if (HtmlContentCleaner.isHtml(desc)) {
                HtmlContentCleaner.extractPlainText(desc)
            } else {
                desc
            }
            cleanedDesc.split("\n\n", "\n")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .forEach { paragraph ->
                    appendLine("      <p>${paragraph.escapeXml()}</p>")
                }
            appendLine("    </div>")
            appendLine("  </section>")
            appendLine("</body>")
            appendLine("</html>")
        }

        fileSystem.sink(baseDir / "OEBPS" / "Text" / "synopsis.xhtml").buffer().use { it.writeUtf8(synopsisXhtml) }
    }

    private fun createChapterFiles(
        baseDir: Path,
        chapters: List<EpubChapter>,
        options: ExportOptions
    ) {
        // First create CSS file
        createStylesheet(baseDir, options)
        
        chapters.forEach { chapter ->
            val xhtml = buildString {
                appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
                appendLine("""<!DOCTYPE html>""")
                appendLine("""<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">""")
                appendLine("<head>")
                appendLine("  <meta charset=\"UTF-8\"/>")
                appendLine("  <title>${chapter.title.escapeXml()}</title>")
                appendLine("  <link rel=\"stylesheet\" type=\"text/css\" href=\"../Styles/style.css\"/>")
                appendLine("</head>")
                appendLine("<body>")
                appendLine("  <section id=\"${chapter.id}\" epub:type=\"chapter\">")
                appendLine("    <h1>${chapter.title.escapeXml()}</h1>")
                
                // Process chapter content
                val processedContent = processChapterContent(chapter.content, options)
                appendLine(processedContent)
                
                appendLine("  </section>")
                appendLine("</body>")
                appendLine("</html>")
            }
            
            fileSystem.sink(baseDir / "OEBPS" / chapter.fileName).buffer().use { it.writeUtf8(xhtml) }
        }
    }
    
    private fun createStylesheet(baseDir: Path, options: ExportOptions) {
        val css = """
body {
    font-family: ${options.fontFamily};
    font-size: ${options.fontSize}px;
    line-height: 1.6;
    margin: 1em;
    text-align: justify;
}

h1 {
    font-size: ${options.fontSize * options.chapterHeadingSize}px;
    font-weight: bold;
    margin-top: 1em;
    margin-bottom: 0.5em;
    text-align: center;
}

h2 {
    font-size: ${options.fontSize * 1.3}px;
    font-weight: bold;
    margin-top: 1em;
    margin-bottom: 0.5em;
}

p {
    margin-bottom: ${options.paragraphSpacing}em;
    text-indent: 1.5em;
}

p:first-of-type {
    text-indent: 0;
}

.book-title {
    text-align: center;
    margin-bottom: 0.5em;
}

.book-info {
    margin: 1em 0;
}

.book-info p {
    margin-bottom: 0.3em;
    text-indent: 0;
}

.divider {
    border: none;
    border-top: 1px solid #ccc;
    margin: 1.5em 0;
}

.book-description p {
    margin-bottom: 0.8em;
}

section {
    page-break-after: always;
}

img {
    max-width: 100%;
    height: auto;
    display: block;
    margin: 1em auto;
}
""".trimIndent()
        
        fileSystem.sink(baseDir / "OEBPS" / "Styles" / "style.css").buffer().use { it.writeUtf8(css) }
    }
    
    private fun processChapterContent(content: String, options: ExportOptions): String {
        // Clean HTML content if needed, but preserve <img> tags
        val cleanedContent = if (HtmlContentCleaner.isHtml(content)) {
            HtmlContentCleaner.clean(content)
        } else {
            content
        }
        
        return paragraphsToXhtml(cleanedContent)
    }
    
    private fun packageAsEpub(sourceDir: Path, outputUri: String): String {
        Log.info { "packageAsEpub called with outputUri: $outputUri" }
        
        // Handle both file:// URIs and absolute paths
        val outputPath = if (outputUri.startsWith("file://")) {
            outputUri.removePrefix("file://")
                .replace("%20", " ") // Decode URL-encoded spaces
        } else if (outputUri.startsWith("content://")) {
            // Content URIs cannot be used as file paths
            throw IllegalArgumentException("Content URIs must be handled by the caller. Use a temp file path instead. Got: $outputUri")
        } else {
            outputUri
        }
        
        Log.info { "Resolved output path: $outputPath" }
        val outputFile = outputPath.toPath()
        
        // Ensure parent directory exists
        outputFile.parent?.let { parent ->
            if (!fileSystem.exists(parent)) {
                fileSystem.createDirectories(parent)
            }
        }
        
        // Use platform-specific ZIP creation
        val entries = collectZipEntries(sourceDir)
        val zipBytes = createEpubZipPlatform(entries)
        fileSystem.sink(outputFile).buffer().use { it.write(zipBytes) }
        
        return outputPath
    }
    
    private fun collectZipEntries(sourceDir: Path): List<EpubZipEntry> {
        val entries = mutableListOf<EpubZipEntry>()
        
        // Add mimetype first (uncompressed)
        val mimetypeContent = fileSystem.source(sourceDir / "mimetype").buffer().use { it.readByteArray() }
        entries.add(EpubZipEntry("mimetype", mimetypeContent, compressed = false))
        
        // Add META-INF directory
        collectDirectoryEntries(sourceDir / "META-INF", "META-INF", entries)
        
        // Add OEBPS directory
        collectDirectoryEntries(sourceDir / "OEBPS", "OEBPS", entries)
        
        return entries
    }
    
    private fun collectDirectoryEntries(dir: Path, basePath: String, entries: MutableList<EpubZipEntry>) {
        if (!fileSystem.exists(dir)) return
        
        fileSystem.list(dir).forEach { file ->
            val entryName = "$basePath/${file.name}"
            val metadata = fileSystem.metadata(file)
            if (metadata.isDirectory) {
                collectDirectoryEntries(file, entryName, entries)
            } else {
                val content = fileSystem.source(file).buffer().use { it.readByteArray() }
                entries.add(EpubZipEntry(entryName, content))
            }
        }
    }
    
    /**
     * Data class for ZIP entries
     */
    data class EpubZipEntry(
        val path: String,
        val content: ByteArray,
        val compressed: Boolean = true
    )
    
    /**
     * Downloads and embeds the cover image.
     * @return Pair of (extension, mediaType) if successful, null otherwise
     */
    private suspend fun downloadAndEmbedCover(baseDir: Path, coverUrl: String): Pair<String, String>? {
        try {
            Log.info { "Downloading cover image from: $coverUrl" }
            
            // Validate URL
            if (coverUrl.isBlank() || !coverUrl.startsWith("http", ignoreCase = true)) {
                Log.warn { "Invalid cover URL: $coverUrl" }
                return null
            }
            
            // Download the cover image
            val imageBytes = remoteBytesFetcher.fetchBytes(coverUrl)
            
            // Validate image size (max 10MB for compatibility)
            if (imageBytes.size > 10 * 1024 * 1024) {
                Log.warn { "Cover image too large: ${imageBytes.size} bytes, skipping" }
                return null
            }
            
            // Validate minimum size (at least 1KB)
            if (imageBytes.size < 1024) {
                Log.warn { "Cover image too small: ${imageBytes.size} bytes, might be invalid" }
            }
            
            // Determine file extension from actual image bytes (magic bytes)
            val (extension, mediaType) = detectImageFormat(imageBytes)
            
            // Save the cover image
            val coverFile = baseDir / "OEBPS" / "Images" / "cover.$extension"
            fileSystem.sink(coverFile).buffer().use { it.write(imageBytes) }
            
            Log.info { "Cover image downloaded successfully: ${imageBytes.size} bytes as $extension" }
            return extension to mediaType
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.warn { "Failed to download cover image from $coverUrl: ${e.message}" }
            // Don't fail the entire export if cover download fails
            // This ensures export works even with broken cover URLs
            return null
        }
    }
    
    private fun cleanupTempDirectory(tempDir: Path) {
        fileSystem.deleteRecursively(tempDir)
    }
    
    /**
     * Detect image format from byte array magic bytes.
     * Returns (extension, mimeType) tuple.
     */
    private fun detectImageFormat(data: ByteArray): Pair<String, String> {
        if (data.size < 4) return "jpg" to "image/jpeg"
        
        // JPEG: FF D8 FF
        if (data[0] == 0xFF.toByte() && data[1] == 0xD8.toByte() && data[2] == 0xFF.toByte()) {
            return "jpg" to "image/jpeg"
        }
        
        // PNG: 89 50 4E 47
        if (data[0] == 0x89.toByte() && data[1] == 0x50.toByte() && 
            data[2] == 0x4E.toByte() && data[3] == 0x47.toByte()) {
            return "png" to "image/png"
        }
        
        // GIF: 47 49 46 38
        if (data[0] == 0x47.toByte() && data[1] == 0x49.toByte() && 
            data[2] == 0x46.toByte() && data[3] == 0x38.toByte()) {
            return "gif" to "image/gif"
        }
        
        // WebP: RIFF....WEBP
        if (data.size >= 12 && 
            data[0] == 0x52.toByte() && data[1] == 0x49.toByte() && 
            data[2] == 0x46.toByte() && data[3] == 0x46.toByte() &&
            data[8] == 0x57.toByte() && data[9] == 0x45.toByte() &&
            data[10] == 0x42.toByte() && data[11] == 0x50.toByte()) {
            return "webp" to "image/webp"
        }
        
        // Default to JPEG
        return "jpg" to "image/jpeg"
    }
    
    companion object {
        private val NOT_ALPHANUMERIC = Regex("[^\\p{L}\\p{N}]")
        private val BLANK_LINE = Regex("\n\\s*\n")

        /**
         * Sources and EPUB imports usually start the text with the chapter title, which the
         * exporter already writes as the <h1>; drop that first text page so it isn't shown twice.
         */
        internal fun withoutRepeatedTitle(pages: List<Page>, title: String): List<Page> {
            val first = pages.indexOfFirst { it is Text && it.text.isNotBlank() }
            if (first < 0) return pages
            val key = title.replace(NOT_ALPHANUMERIC, "").lowercase()
            val firstKey = (pages[first] as Text).text.replace(NOT_ALPHANUMERIC, "").lowercase()
            return if (key.isNotEmpty() && firstKey == key) pages.filterIndexed { i, _ -> i != first } else pages
        }

        /**
         * Pages are joined with a blank line, so each block between blank lines is a paragraph.
         * Inside a plain-text block, single newlines are line breaks (poems, letters, system
         * windows) and stay in one <p>; HTML lines (<p>, <img>) are still emitted one per line.
         */
        internal fun paragraphsToXhtml(content: String): String {
            return content.split(BLANK_LINE).flatMap { block ->
                val lines = block.split("\n").map { it.trim() }.filter { it.isNotBlank() }
                when {
                    lines.isEmpty() -> emptyList()
                    lines.any { it.startsWith("<img", true) || it.startsWith("<p", true) } -> lines.map(::lineToXhtml)
                    else -> listOf("    <p>${lines.joinToString("<br/>") { it.escapeXml() }}</p>")
                }
            }.joinToString("\n")
        }

        private fun lineToXhtml(paragraph: String): String =
            if (paragraph.startsWith("<img", ignoreCase = true)) {
                val safeImg = if (paragraph.endsWith("/>")) paragraph else paragraph.removeSuffix(">") + "/>"
                "    $safeImg"
            } else if (paragraph.startsWith("<p", ignoreCase = true) && paragraph.endsWith("</p>", ignoreCase = true)) {
                val inner = paragraph.substringAfter(">").substringBeforeLast("</p>").trim()
                "    <p>${inner.escapeXml()}</p>"
            } else {
                "    <p>${paragraph.escapeXml()}</p>"
            }

        private fun String.escapeXml(): String {
            return this
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&#39;", "'")
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;")
        }
    }
}


/**
 * Platform-specific ZIP creation for EPUB files.
 * Implementations should handle proper ZIP format with mimetype uncompressed first.
 */
expect fun createEpubZipPlatform(entries: List<EpubBuilder.EpubZipEntry>): ByteArray
