package ireader.presentation.imageloader

import coil3.Extras
import coil3.ImageLoader
import coil3.decode.DataSource
import coil3.decode.ImageSource
import coil3.disk.DiskCache
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.SourceFetchResult
import coil3.getOrDefault
import coil3.request.Options
import io.ktor.client.engine.okhttp.OkHttpEngine
import ireader.core.io.VirtualFile
import ireader.core.log.Log
import ireader.core.source.HttpSource
import ireader.domain.catalogs.CatalogStore
import ireader.domain.image.CoverCache
import ireader.domain.models.BookCover
import ireader.domain.models.entities.Book
import ireader.presentation.imageloader.coil.imageloader.BookCoverKeyer
import okhttp3.CacheControl
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.internal.closeQuietly
import okio.FileSystem
import okio.Path.Companion.toPath
import okio.Source

/**
 * A [Fetcher] that fetches cover image for [Manga] object.
 *
 * It uses [Manga.thumbnailUrl] if custom cover is not set by the user.
 * Disk caching for library items is handled by [CoverCache], otherwise
 * handled by Coil's [DiskCache].
 *
 * Available request parameter:
 * - [USE_CUSTOM_COVER_KEY]: Use custom cover if set by user, default is true
 */
class BookCoverFetcher(
    private val url: String?,
    private val isLibraryManga: Boolean,
    private val options: Options,
    private val bookCover: BookCover,
    private val coverCache: CoverCache,
    private val diskCacheKeyLazy: Lazy<String>,
    private val sourceLazy: Lazy<HttpSource?>,
    private val callFactoryLazy: Lazy<Call.Factory>,
    private val diskCacheLazy: Lazy<DiskCache>,
) : Fetcher {

    private val diskCacheKey: String
        get() = diskCacheKeyLazy.value

    override suspend fun fetch(): FetchResult {
        // Use custom cover if exists
        val useCustomCover = options.extras.getOrDefault(USE_CUSTOM_COVER_KEY)
        if (useCustomCover) {
            val customCoverFile = coverCache.getCustomCoverFile(bookCover)
            if (customCoverFile.exists()) {
                return fileLoader(customCoverFile)
            }
        }

        // diskCacheKey is thumbnail_url
        if (url == null) error("No cover specified")
        return when (getResourceType(url)) {
            Type.File -> {
                // Load from local file path (file:// URL or absolute path)
                val path = if (url.startsWith("file://")) {
                    url.substringAfter("file://")
                } else {
                    url
                }
                filePathLoader(path)
            }
            Type.URI -> fileUriLoader(url)
            Type.URL -> httpLoader()
            null -> error("Invalid image")
        }
    }
    
    private suspend fun filePathLoader(path: String): FetchResult {
        val file = java.io.File(path)
        if (!file.exists()) {
            error("File not found: $path")
        }
        val okioPath = path.toPath()
        return SourceFetchResult(
            source = ImageSource(
                file = okioPath,
                fileSystem = FileSystem.SYSTEM,
                diskCacheKey = diskCacheKey
            ),
            mimeType = "image/*",
            dataSource = DataSource.DISK,
        )
    }

    private suspend fun fileLoader(file: VirtualFile): FetchResult {
        val okioPath = file.path.toPath()
        return SourceFetchResult(
            source = ImageSource(
                file = okioPath,
                fileSystem = FileSystem.SYSTEM,
                diskCacheKey = diskCacheKey
            ),
            mimeType = "image/*",
            dataSource = DataSource.DISK,
        )
    }

    /**
     * Load image from URI on desktop.
     * Desktop doesn't have content:// URIs like Android, but we can handle file:// URIs
     * and convert them to file paths.
     */
    private suspend fun fileUriLoader(uri: String): FetchResult {
        // On desktop, content:// URIs don't exist
        // If somehow a content:// URI is passed, try to extract a usable path
        val path = when {
            uri.startsWith("content://") -> {
                // Desktop doesn't support Android content providers
                // Log warning and try to extract any path component
                Log.warn { "Content URI not supported on desktop: $uri" }
                uri.substringAfterLast("/")
            }
            uri.startsWith("file://") -> uri.substringAfter("file://")
            else -> uri
        }
        
        // Try to load as a file path
        val file = java.io.File(path)
        if (file.exists()) {
            return filePathLoader(path)
        }
        
        error("Cannot load URI on desktop: $uri (resolved path: $path does not exist)")
    }

    private suspend fun httpLoader(): FetchResult {
        val libraryCoverCacheFile = if (isLibraryManga) {
            coverCache.getCoverFile(bookCover)
        } else {
            null
        }
        if (libraryCoverCacheFile?.exists() == true && options.diskCachePolicy.readEnabled) {
            return fileLoader(libraryCoverCacheFile)
        }

        var snapshot = readFromDiskCache()
        try {
            if (snapshot != null) {
                val snapshotCoverCache = moveSnapshotToCoverCache(snapshot, libraryCoverCacheFile)
                if (snapshotCoverCache != null) {
                    return fileLoader(snapshotCoverCache)
                }

                return SourceFetchResult(
                    source = snapshot.toImageSource(),
                    mimeType = "image/*",
                    dataSource = DataSource.DISK,
                )
            }

            val response = executeNetworkRequest()
            val responseBody = checkNotNull(response.body) { "Null response source" }
            try {
                val responseCoverCache = writeResponseToCoverCache(response, libraryCoverCacheFile)
                if (responseCoverCache != null) {
                    return fileLoader(responseCoverCache)
                }

                snapshot = writeToDiskCache(response)
                if (snapshot != null) {
                    return SourceFetchResult(
                        source = snapshot.toImageSource(),
                        mimeType = "image/*",
                        dataSource = DataSource.NETWORK,
                    )
                }

                return SourceFetchResult(
                    source = ImageSource(source = responseBody.source(), fileSystem = FileSystem.SYSTEM),
                    mimeType = "image/*",
                    dataSource = if (response.cacheResponse != null) DataSource.DISK else DataSource.NETWORK,
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                responseBody.close()
                throw e
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            snapshot?.close()
            throw e
        }
    }

    private fun getOkHttpClient(): Call.Factory {
        val source = sourceLazy.value
        if (source != null) {
            val engine = source.client.engine
            if (engine is OkHttpEngine) {
                return engine.config.preconfigured ?: OkHttpClient()
            }
        }
        return callFactoryLazy.value
    }

    private suspend fun executeNetworkRequest(): Response {
        val client = getOkHttpClient()
        val response = client.newCall(newRequest()).await()
        if (!response.isSuccessful && response.code != 304) {
            response.body.closeQuietly()
            throw HttpException(response)
        }

        return response
    }

    private fun DefaultHeader(): okhttp3.Headers {
        return okhttp3.Headers.Builder().build()
    }

    private fun newRequest(): Request {
        val coverUrl = checkNotNull(url) { "Book cover URL must not be null" }
        val request = Request.Builder().apply {
            url(coverUrl)
            val sourceHeaders = sourceLazy.value?.getCoverRequest(coverUrl)
                ?.second?.build()?.convertToOkHttpRequest()?.headers ?: DefaultHeader()
            headers(sourceHeaders)
        }

        when {
            options.networkCachePolicy.readEnabled -> {
                request.cacheControl(CACHE_CONTROL_NO_STORE)
            }
            else -> {
                request.cacheControl(CACHE_CONTROL_NO_NETWORK_NO_CACHE)
            }
        }

        return request.build()
    }

    private suspend fun moveSnapshotToCoverCache(snapshot: DiskCache.Snapshot, cacheFile: VirtualFile?): VirtualFile? {
        if (cacheFile == null) return null
        return try {
            diskCacheLazy.value.run {
                fileSystem.source(snapshot.data).use { input ->
                    writeSourceToCoverCache(input, cacheFile)
                }
                remove(diskCacheKey)
            }
            cacheFile.takeIf { it.exists() }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Failed to write snapshot data to cover cache ${cacheFile.name}" }
            null
        }
    }

    private suspend fun writeResponseToCoverCache(response: Response, cacheFile: VirtualFile?): VirtualFile? {
        if (cacheFile == null || !options.diskCachePolicy.writeEnabled) return null
        return try {
            response.peekBody(Long.MAX_VALUE).source().use { input ->
                writeSourceToCoverCache(input, cacheFile)
            }
            cacheFile.takeIf { it.exists() }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Failed to write response data to cover cache ${cacheFile.name}" }
            null
        }
    }

    private suspend fun writeSourceToCoverCache(input: Source, cacheFile: VirtualFile) {
        cacheFile.parent?.mkdirs()
        cacheFile.delete()
        try {
            val outputStream = cacheFile.outputStream(append = false)
            val buffer = okio.Buffer()
            
            while (true) {
                val bytesRead = input.read(buffer, 8192L)
                if (bytesRead == -1L) break
                val bytes = buffer.readByteArray()
                outputStream.write(bytes)
            }
            
            outputStream.flush()
            outputStream.close()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            cacheFile.delete()
            throw e
        }
    }

    private fun readFromDiskCache(): DiskCache.Snapshot? {
        return if (options.diskCachePolicy.readEnabled) {
            diskCacheLazy.value.openSnapshot(diskCacheKey)
        } else {
            null
        }
    }

    private fun writeToDiskCache(response: Response): DiskCache.Snapshot? {
        val editor = diskCacheLazy.value.openEditor(diskCacheKey) ?: return null
        try {
            diskCacheLazy.value.fileSystem.write(editor.data) {
                response.body.source().readAll(this)
            }

            return editor.commitAndOpenSnapshot()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            try {
                editor.abort()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (ignored: Exception) {
            }
            throw e
        }
    }

    private fun DiskCache.Snapshot.toImageSource(): ImageSource {
        return ImageSource(
            file = data,
            fileSystem = FileSystem.SYSTEM,
            diskCacheKey = diskCacheKey,
            closeable = this,
        )
    }

    private fun getResourceType(cover: String?): Type? {
        return when {
            cover.isNullOrEmpty() -> null
            cover.startsWith("http", true) || cover.startsWith("Custom-", true) -> Type.URL
            cover.startsWith("/") || cover.startsWith("file://") -> Type.File
            cover.startsWith("content") -> Type.URI
            else -> null
        }
    }

    private enum class Type {
        File,
        URI,
        URL,
    }

    class BookCoverFactory(
        private val callFactoryLazy: Lazy<Call.Factory>,
        private val diskCacheLazy: Lazy<DiskCache>,
        private val catalogStore: CatalogStore,
        private val coverCache: CoverCache,
    ) : Fetcher.Factory<BookCover> {

        override fun create(data: BookCover, options: Options, imageLoader: ImageLoader): Fetcher {
            return BookCoverFetcher(
                url = data.cover,
                isLibraryManga = data.favorite,
                options = options,
                bookCover = data,
                coverCache = coverCache,
                diskCacheKeyLazy = lazy { BookCoverKeyer().key(data, options) },
                sourceLazy = lazy { catalogStore.get(data.sourceId)?.source as? HttpSource },
                callFactoryLazy = callFactoryLazy,
                diskCacheLazy = diskCacheLazy,
            )
        }
    }

    class BookFactory(
        private val callFactoryLazy: Lazy<Call.Factory>,
        private val diskCacheLazy: Lazy<DiskCache>,
        private val catalogStore: CatalogStore,
        private val coverCache: CoverCache,
    ) : Fetcher.Factory<Book> {

        override fun create(data: Book, options: Options, imageLoader: ImageLoader): Fetcher {
            return BookCoverFetcher(
                url = data.cover,
                isLibraryManga = data.favorite,
                options = options,
                bookCover = BookCover.from(data),
                coverCache = coverCache,
                diskCacheKeyLazy = lazy { BookCoverKeyer().key(BookCover.from(data), options) },
                sourceLazy = lazy { catalogStore.get(data.sourceId)?.source as? HttpSource },
                callFactoryLazy = callFactoryLazy,
                diskCacheLazy = diskCacheLazy,
            )
        }
    }

    companion object {
        val USE_CUSTOM_COVER_KEY = Extras.Key(true)

        private val CACHE_CONTROL_NO_STORE = CacheControl.Builder().noStore().build()
        private val CACHE_CONTROL_NO_NETWORK_NO_CACHE = CacheControl.Builder().noCache().onlyIfCached().build()
    }
}
