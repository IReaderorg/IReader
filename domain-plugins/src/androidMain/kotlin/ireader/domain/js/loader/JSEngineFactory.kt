package ireader.domain.js.loader

import android.os.Build
import ireader.core.log.Log
import ireader.domain.js.bridge.ChapterPage
import ireader.domain.js.bridge.FetchOptions
import ireader.domain.js.bridge.JSBridgeService
import ireader.domain.js.bridge.LNReaderPlugin
import ireader.domain.js.bridge.PluginChapter
import ireader.domain.js.bridge.PluginNovel
import ireader.domain.js.bridge.PluginNovelDetails
import ireader.domain.js.engine.NoJSEngineException
import ireader.domain.plugins.PluginClassLoader
import ireader.domain.plugins.PluginManager
import ireader.domain.plugins.PluginStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.lang.reflect.Method
import java.util.concurrent.Executors

/**
 * Android implementation using J2V8 loaded from plugin.
 */
actual fun createEngine(bridgeService: JSBridgeService): JSEngine {
    if (J2V8EngineHelper.isJ2V8Ready()) {
        return J2V8ReflectionEngine(bridgeService)
    }
    
    if (J2V8EngineHelper.tryInitializeJ2V8()) {
        return J2V8ReflectionEngine(bridgeService)
    }
    
    return StubJSEngine("J2V8 JavaScript Engine")
}

/**
 * Helper object to manage J2V8 plugin integration.
 */
object J2V8EngineHelper : KoinComponent {
    private const val J2V8_PLUGIN_ID = "io.github.ireaderorg.plugins.j2v8-engine"
    
    private var j2v8Ready = false
    private var initAttempted = false
    private var nativeLibPermanentlyBroken = false
    private var j2v8ClassLoader: ClassLoader? = null
    
    // Cached method references for performance
    private var cachedV8Class: Class<*>? = null
    private var cachedCreateRuntimeMethod: Method? = null
    private var cachedExecuteVoidScriptMethod: Method? = null
    private var cachedExecuteStringScriptMethod: Method? = null
    private var cachedReleaseMethod: Method? = null
    
    private val pluginManager: PluginManager by inject()
    
    fun isJ2V8Ready(): Boolean = j2v8Ready
    fun isJ2V8Loaded(): Boolean = j2v8Ready
    fun getJ2V8ClassLoader(): ClassLoader? = j2v8ClassLoader
    
    // Provide cached method references
    fun getV8Class(): Class<*>? = cachedV8Class
    fun getCreateRuntimeMethod(): Method? = cachedCreateRuntimeMethod
    fun getExecuteVoidScriptMethod(): Method? = cachedExecuteVoidScriptMethod
    fun getExecuteStringScriptMethod(): Method? = cachedExecuteStringScriptMethod
    fun getReleaseMethod(): Method? = cachedReleaseMethod
    
    @Synchronized
    fun tryInitializeJ2V8(): Boolean {
        if (j2v8Ready) return true

        val pluginClassLoader = PluginClassLoader.getClassLoader(J2V8_PLUGIN_ID)
        if (pluginClassLoader == null) {
            Log.info { "J2V8EngineHelper: Plugin ClassLoader not available yet" }
            return false
        }

        // Only short-circuit permanently when the native library is definitively
        // incompatible (e.g. 16KB page size on Android 15+). Transient failures
        // (class not yet loaded, one-off reflection error) should remain retryable
        // so the engine can recover once the plugin finishes loading.
        if (initAttempted && nativeLibPermanentlyBroken) return false

        Log.info { "J2V8EngineHelper: Initializing J2V8..." }

        try {
            // Load and cache V8 class and methods
            val v8Class = pluginClassLoader.loadClass("com.eclipsesource.v8.V8")
            cachedV8Class = v8Class
            cachedCreateRuntimeMethod = v8Class.getMethod("createV8Runtime")
            cachedExecuteVoidScriptMethod = v8Class.getMethod("executeVoidScript", String::class.java)
            cachedExecuteStringScriptMethod = v8Class.getMethod("executeStringScript", String::class.java)
            cachedReleaseMethod = v8Class.getMethod("release")

            // Test creating a runtime
            val runtime = cachedCreateRuntimeMethod?.invoke(null)
            cachedReleaseMethod?.invoke(runtime)

            j2v8ClassLoader = pluginClassLoader
            j2v8Ready = true
            initAttempted = true
            nativeLibPermanentlyBroken = false
            Log.info { "J2V8EngineHelper: J2V8 initialized successfully!" }
            return true

        } catch (e: Exception) {
            val cause = e.cause ?: e
            val isPageSizeError = cause.message?.contains("page size") == true ||
                cause.message?.contains("alignment") == true ||
                cause is UnsatisfiedLinkError
            if (isPageSizeError && Build.VERSION.SDK_INT >= 35) {
                // Native lib can never work on this device — don't keep retrying.
                nativeLibPermanentlyBroken = true
                initAttempted = true
                Log.error { "J2V8EngineHelper: Native library incompatible with Android ${Build.VERSION.SDK_INT} (16KB page size). The J2V8 plugin must be rebuilt with 16KB page alignment support (-Wl,-z,max-page-size=16384)." }
            } else {
                // Transient failure — leave the retry door open for next time.
                initAttempted = true
                Log.error { "J2V8EngineHelper: Failed to initialize: ${cause.message}" }
            }
            return false
        }
    }

    fun reset() {
        initAttempted = false
        nativeLibPermanentlyBroken = false
        j2v8Ready = false
        j2v8ClassLoader = null
        cachedV8Class = null
        cachedCreateRuntimeMethod = null
        cachedExecuteVoidScriptMethod = null
        cachedExecuteStringScriptMethod = null
        cachedReleaseMethod = null
    }
    
    fun isJ2V8PluginAvailable(): Boolean {
        if (PluginClassLoader.getClassLoader(J2V8_PLUGIN_ID) != null) return true
        val plugins = pluginManager.pluginsFlow.value
        val j2v8Plugin = plugins.find { it.id == J2V8_PLUGIN_ID }
        return j2v8Plugin != null && j2v8Plugin.status == PluginStatus.ENABLED
    }
    
    fun onJ2V8PluginAvailable() {
        if (!j2v8Ready) {
            Log.info { "J2V8EngineHelper: Plugin became available, resetting" }
            reset()
        }
    }
}

private object V8ThreadFactory {
    private var threadCounter = 0

    /**
     * Create a new single-thread dispatcher for a V8 engine.
     * Each engine gets its own dedicated thread to ensure thread safety.
     */
    fun createDispatcher(): kotlinx.coroutines.CoroutineDispatcher {
        val threadId = threadCounter++
        val executor = Executors.newSingleThreadExecutor { r ->
            Thread(r, "V8-Engine-$threadId").apply { isDaemon = true }
        }
        return executor.asCoroutineDispatcher()
    }
}

/**
 * Optimized J2V8 engine implementation.
 * 
 * Performance optimizations:
 * 1. Uses shared thread pool instead of per-engine threads
 * 2. Caches method references in J2V8EngineHelper
 * 3. Caches adapter code (parsed once)
 * 4. Extracts metadata during load to avoid repeated V8 calls
 * 5. Uses faster promise polling (1ms instead of 10ms)
 */
private class J2V8ReflectionEngine(
    private val bridgeService: JSBridgeService
) : JSEngine {
    
    private var v8Runtime: Any? = null
    private var isEngineLoaded = false
    private val mutex = Mutex()
    
    // Each engine gets its own dedicated thread - V8 requires single-thread access
    private val v8Dispatcher = V8ThreadFactory.createDispatcher()
    
    // Use cached method references from helper
    private val executeVoidScriptMethod = J2V8EngineHelper.getExecuteVoidScriptMethod()
    private val executeStringScriptMethod = J2V8EngineHelper.getExecuteStringScriptMethod()
    private val createRuntimeMethod = J2V8EngineHelper.getCreateRuntimeMethod()
    private val releaseMethod = J2V8EngineHelper.getReleaseMethod()
    
    override suspend fun loadPlugin(jsCode: String, pluginId: String): LNReaderPlugin = withContext(v8Dispatcher) {
        mutex.withLock {
            try {
                // Close existing engine if any
                v8Runtime?.let { 
                    try { releaseMethod?.invoke(it) } catch (e: Exception) {}
                }
                
                // Create new V8 runtime
                val runtime = createRuntimeMethod?.invoke(null)
                    ?: throw ireader.domain.js.engine.PluginLoadException("Failed to create V8 runtime")
                v8Runtime = runtime
                
                // Load cached adapter code
                executeVoidScriptMethod?.invoke(runtime, JSAdapterCode.androidCode)
                
                // Setup bridge for fetch
                setupBridge(runtime)
                
                // Initialize module system + require() shim (must come after fetch bridge)
                executeVoidScriptMethod?.invoke(runtime, RequireShimJs.CODE)
                executeVoidScriptMethod?.invoke(runtime, "var exports = {}; var module = { exports: exports };")
                
                // Load the plugin code
                executeVoidScriptMethod?.invoke(runtime, jsCode)
                
                // Wrap the plugin and extract metadata in one call
                val metadataScript = """
                    globalThis.__wrappedPlugin = wrapPlugin(exports.default || exports);
                    JSON.stringify({
                        id: __wrappedPlugin.getId(),
                        name: __wrappedPlugin.getName(),
                        site: __wrappedPlugin.getSite(),
                        version: __wrappedPlugin.getVersion(),
                        lang: __wrappedPlugin.getLang(),
                        icon: __wrappedPlugin.getIcon()
                    });
                """.trimIndent()
                
                val metadataJson = executeStringScriptMethod?.invoke(runtime, metadataScript) as? String
                
                isEngineLoaded = true
                
                // Create wrapper with pre-extracted metadata and same dispatcher
                J2V8PluginWrapper(this@J2V8ReflectionEngine, pluginId, bridgeService, metadataJson, v8Dispatcher)
                
            } catch (e: Exception) {
                Log.error { "J2V8ReflectionEngine: Failed to load plugin: ${e.message}" }
                close()
                val cause = e.cause ?: e
                throw ireader.domain.js.engine.PluginLoadException("Failed to load plugin: $pluginId - ${cause.message}", cause)
            }
        }
    }
    
    private fun setupBridge(runtime: Any) {
        executeVoidScriptMethod?.invoke(runtime, """
            // Helper function to normalize URLs (fix double slashes)
            function normalizeUrl(url) {
                if (!url) return url;
                // Fix double slashes in path (but not in protocol)
                // First, separate protocol
                var protoIdx = url.indexOf('://');
                if (protoIdx !== -1) {
                    var proto = url.substring(0, protoIdx + 3);
                    var rest = url.substring(protoIdx + 3);
                    // Replace multiple consecutive slashes with single slash in the rest
                    while (rest.indexOf('//') !== -1) {
                        rest = rest.split('//').join('/');
                    }
                    return proto + rest;
                }
                return url;
            }
            
            globalThis.fetch = function(url, options) {
                var requestUrl = normalizeUrl(String(url || ''));
                console.log('[JSBridge] fetch called with url=' + requestUrl);
                return new Promise(function(resolve, reject) {
                    // Convert Headers object to plain object if needed
                    var headersObj = {};
                    if (options && options.headers) {
                        if (options.headers instanceof Headers) {
                            // Headers polyfill stores in .headers property
                            headersObj = options.headers.headers || {};
                        } else if (typeof options.headers === 'object') {
                            headersObj = options.headers;
                        }
                    }
                    
                    // Convert body to string if needed
                    var bodyStr = null;
                    if (options && options.body) {
                        if (typeof options.body === 'string') {
                            bodyStr = options.body;
                        } else if (options.body instanceof FormData) {
                            // Convert FormData to URL-encoded string
                            var parts = [];
                            var data = options.body._data || {};
                            for (var key in data) {
                                if (data.hasOwnProperty(key)) {
                                    var values = data[key];
                                    for (var i = 0; i < values.length; i++) {
                                        parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(values[i]));
                                    }
                                }
                            }
                            bodyStr = parts.join('&');
                            // Set content-type header for form data
                            if (!headersObj['content-type'] && !headersObj['Content-Type']) {
                                headersObj['Content-Type'] = 'application/x-www-form-urlencoded';
                            }
                        } else {
                            bodyStr = String(options.body);
                        }
                    }
                    
                    if (!globalThis.__fetchQueue) globalThis.__fetchQueue = [];
                    if (!globalThis.__pendingFetches) globalThis.__pendingFetches = {};
                    if (typeof globalThis.__fetchIdCounter === 'undefined') globalThis.__fetchIdCounter = 0;

                    var fetchId = ++globalThis.__fetchIdCounter;
                    globalThis.__pendingFetches[fetchId] = {
                        resolve: resolve,
                        reject: reject
                    };
                    globalThis.__fetchQueue.push({
                        id: fetchId,
                        url: requestUrl,
                        method: (options && options.method) || 'GET',
                        headers: headersObj,
                        body: bodyStr,
                        requestUrl: requestUrl
                    });
                    globalThis.__fetchReady = true;
                });
            };
            globalThis.fetchApi = globalThis.fetch;
        """.trimIndent())
    }
    
    fun evaluateStringScript(script: String): String? {
        return try {
            executeStringScriptMethod?.invoke(v8Runtime, script) as? String
        } catch (e: Exception) {
            null
        }
    }
    
    fun evaluateVoidScript(script: String) {
        try {
            executeVoidScriptMethod?.invoke(v8Runtime, script)
        } catch (e: Exception) {
            Log.warn { "J2V8: evaluateVoidScript error: ${e.cause?.message ?: e.message}" }
        }
    }
    
    override fun close() {
        try {
            v8Runtime?.let { releaseMethod?.invoke(it) }
        } catch (e: Exception) {}
        v8Runtime = null
        isEngineLoaded = false
    }
    
    override fun isLoaded(): Boolean = isEngineLoaded
}

/**
 * Optimized plugin wrapper with cached metadata.
 */
private class J2V8PluginWrapper(
    private val engine: J2V8ReflectionEngine,
    private val pluginId: String,
    private val bridgeService: JSBridgeService,
    metadataJson: String?,
    private val v8Dispatcher: kotlinx.coroutines.CoroutineDispatcher
) : LNReaderPlugin {

    private val mutex = Mutex()
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
    
    // Cache metadata extracted during load
    private val cachedId: String
    private val cachedName: String
    private val cachedSite: String
    private val cachedVersion: String
    private val cachedLang: String
    private val cachedIcon: String
    
    init {
        // Parse metadata from JSON extracted during load
        val metadata = metadataJson?.let {
            try {
                json.parseToJsonElement(it).jsonObject
            } catch (e: Exception) { null }
        }
        
        cachedId = metadata?.get("id")?.jsonPrimitive?.content ?: pluginId
        cachedName = metadata?.get("name")?.jsonPrimitive?.content ?: "Unknown"
        cachedSite = metadata?.get("site")?.jsonPrimitive?.content ?: ""
        cachedVersion = metadata?.get("version")?.jsonPrimitive?.content ?: "1.0.0"
        cachedLang = metadata?.get("lang")?.jsonPrimitive?.content ?: "en"
        cachedIcon = metadata?.get("icon")?.jsonPrimitive?.content ?: ""
    }

    // Return cached values - no V8 calls needed
    override suspend fun getId(): String = cachedId
    override suspend fun getName(): String = cachedName
    override suspend fun getSite(): String = cachedSite
    override suspend fun getVersion(): String = cachedVersion
    override suspend fun getLang(): String = cachedLang
    override suspend fun getIcon(): String = cachedIcon

    override suspend fun searchNovels(query: String, page: Int): List<PluginNovel> = withContext(v8Dispatcher) {
        mutex.withLock {
            try {
                val resultJson = awaitPromise("__wrappedPlugin.searchNovels('${query.replace("'", "\\'")}', $page)")
                parseNovelList(resultJson)
            } catch (e: Exception) {
                Log.error { "J2V8PluginWrapper: Error in searchNovels: ${e.message}" }
                emptyList()
            }
        }
    }

    override suspend fun popularNovels(page: Int, filters: Map<String, Any>): List<PluginNovel> = withContext(v8Dispatcher) {
        mutex.withLock {
            try {
                Log.error { "[J2V8-Kotlin] ========== POPULAR NOVELS START ==========" }
                Log.error { "[J2V8-Kotlin] popularNovels called: page=$page, plugin=$cachedName" }
                val resultJson = awaitPromise("__wrappedPlugin.popularNovels($page)")
                val novels = parseNovelList(resultJson)
                Log.error { "[J2V8-Kotlin] POPULAR returned ${novels.size} novels" }
                if (novels.isNotEmpty()) {
                    val first3 = novels.take(3).mapIndexed { i, n -> "${i+1}. ${n.name}" }.joinToString(", ")
                    Log.error { "[J2V8-Kotlin] POPULAR First 3: $first3" }
                }
                Log.error { "[J2V8-Kotlin] ========== POPULAR NOVELS END ==========" }
                novels
            } catch (e: Exception) {
                Log.error { "J2V8PluginWrapper: Error in popularNovels: ${e.message}" }
                emptyList()
            }
        }
    }

    override suspend fun latestNovels(page: Int): List<PluginNovel> = withContext(v8Dispatcher) {
        mutex.withLock {
            try {
                Log.error { "[J2V8-Kotlin] ========== LATEST NOVELS START ==========" }
                Log.error { "[J2V8-Kotlin] latestNovels called: page=$page, plugin=$cachedName" }
                val resultJson = awaitPromise("__wrappedPlugin.latestNovels($page)")
                val novels = parseNovelList(resultJson)
                Log.error { "[J2V8-Kotlin] LATEST returned ${novels.size} novels" }
                if (novels.isNotEmpty()) {
                    val first3 = novels.take(3).mapIndexed { i, n -> "${i+1}. ${n.name}" }.joinToString(", ")
                    Log.error { "[J2V8-Kotlin] LATEST First 3: $first3" }
                }
                Log.error { "[J2V8-Kotlin] ========== LATEST NOVELS END ==========" }
                novels
            } catch (e: Exception) {
                Log.error { "J2V8PluginWrapper: Error in latestNovels: ${e.message}" }
                emptyList()
            }
        }
    }

    override suspend fun getNovelDetails(url: String): PluginNovelDetails = withContext(v8Dispatcher) {
        mutex.withLock {
            try {
                val resultJson = awaitPromise("__wrappedPlugin.getNovelDetails('${url.replace("'", "\\'")}')")
                parseNovelDetails(resultJson)
            } catch (e: Exception) {
                Log.error { "J2V8PluginWrapper: Error in getNovelDetails: ${e.message}" }
                PluginNovelDetails("", url, "", null, null, emptyList(), null)
            }
        }
    }

    override suspend fun getChapters(url: String): List<PluginChapter> = withContext(v8Dispatcher) {
        mutex.withLock {
            try {
                val resultJson = awaitPromise("__wrappedPlugin.getChapters('${url.replace("'", "\\'")}')")
                parseChapterList(resultJson)
            } catch (e: Exception) {
                Log.error { "J2V8PluginWrapper: Error in getChapters: ${e.message}" }
                emptyList()
            }
        }
    }
    
    override suspend fun getChaptersPage(url: String, page: Int): ChapterPage = withContext(v8Dispatcher) {
        mutex.withLock {
            try {
                val resultJson = awaitPromise("__wrappedPlugin.getChaptersPage('${url.replace("'", "\\'")}', $page)")
                parseChapterPage(resultJson)
            } catch (e: Exception) {
                Log.error { "J2V8PluginWrapper: Error in getChaptersPage: ${e.message}" }
                ChapterPage(emptyList(), 1, page)
            }
        }
    }
    
    override suspend fun getChapterPageCount(url: String): Int = withContext(v8Dispatcher) {
        mutex.withLock {
            try {
                val result = awaitPromise("__wrappedPlugin.getChapterPageCount('${url.replace("'", "\\'")}')")
                result.toIntOrNull() ?: 1
            } catch (e: Exception) {
                Log.error { "J2V8PluginWrapper: Error in getChapterPageCount: ${e.message}" }
                1
            }
        }
    }

    override suspend fun getChapterContent(url: String): String = withContext(v8Dispatcher) {
        mutex.withLock {
            try {
                awaitPromise("__wrappedPlugin.getChapterContent('${url.replace("'", "\\'")}')")
            } catch (e: Exception) {
                Log.error { "J2V8PluginWrapper: Error in getChapterContent: ${e.message}" }
                ""
            }
        }
    }

    override fun getFilters(): Map<String, Any> = emptyMap()

    /**
     * Optimized promise awaiting with faster polling.
     */
    private suspend fun awaitPromise(jsExpression: String): String {
        val promiseId = System.nanoTime()

        engine.evaluateVoidScript("""
            (async function() {
                try {
                    const result = await ($jsExpression);
                    globalThis.__pr_$promiseId = JSON.stringify(result);
                    globalThis.__ps_$promiseId = 1;
                } catch (e) {
                    globalThis.__pe_$promiseId = e.message || String(e);
                    globalThis.__ps_$promiseId = 2;
                }
            })();
        """.trimIndent())

        val startTime = System.currentTimeMillis()
        val timeout = 30000L

        while (System.currentTimeMillis() - startTime < timeout) {
            // Process any pending fetch requests
            processPendingFetch()

            val status = engine.evaluateStringScript("String(globalThis.__ps_$promiseId || 0)")

            when (status) {
                "1" -> {
                    val result = engine.evaluateStringScript("globalThis.__pr_$promiseId") ?: ""
                    engine.evaluateVoidScript("delete globalThis.__pr_$promiseId; delete globalThis.__ps_$promiseId;")
                    return result
                }
                "2" -> {
                    val error = engine.evaluateStringScript("globalThis.__pe_$promiseId") ?: "Unknown error"
                    engine.evaluateVoidScript("delete globalThis.__pe_$promiseId; delete globalThis.__ps_$promiseId;")
                    throw Exception("Promise rejected: $error")
                }
            }

            delay(1) // Faster polling
        }

        engine.evaluateVoidScript("delete globalThis.__pr_$promiseId; delete globalThis.__ps_$promiseId; delete globalThis.__pe_$promiseId;")
        throw Exception("Promise timeout after ${timeout}ms")
    }

    private suspend fun processPendingFetch() {
        try {
            while (true) {
                val fetchReadyStr = engine.evaluateStringScript("String(globalThis.__fetchReady || false)")
                if (fetchReadyStr != "true") break

                val fetchJson = engine.evaluateStringScript("""
                    (function() {
                        if (!globalThis.__fetchQueue || globalThis.__fetchQueue.length === 0) {
                            globalThis.__fetchReady = false;
                            return null;
                        }
                        var item = globalThis.__fetchQueue.shift();
                        if (globalThis.__fetchQueue.length === 0) {
                            globalThis.__fetchReady = false;
                        }
                        return JSON.stringify(item);
                    })()
                """.trimIndent()) ?: break

                val fetchData = json.parseToJsonElement(fetchJson).jsonObject
                val fetchId = fetchData["id"]?.jsonPrimitive?.content?.toIntOrNull() ?: break
                val url = fetchData["url"]?.jsonPrimitive?.content ?: break
                val method = fetchData["method"]?.jsonPrimitive?.content ?: "GET"
                
                // Extract headers
                val headersObj = fetchData["headers"]?.jsonObject
                val headers = headersObj?.mapValues { it.value.jsonPrimitive.content } ?: emptyMap()
                
                // Extract body for POST requests
                val body = fetchData["body"]?.jsonPrimitive?.content

                val response = withContext(Dispatchers.IO) {
                    bridgeService.fetch(url, FetchOptions(method = method, headers = headers, body = body))
                }

                // Store response and resolve promise for this specific fetchId
                val responseBodyVar = "__rb_${System.nanoTime()}"
                engine.evaluateVoidScript("globalThis.$responseBodyVar = ${Json.encodeToString(JsonPrimitive.serializer(), JsonPrimitive(response.text))};")

                val responseUrl = response.url ?: url
                val responseHeadersJson = JsonObject(response.headers.mapValues { JsonPrimitive(it.value) }).toString()
                engine.evaluateVoidScript("""
                    (function() {
                        var pending = globalThis.__pendingFetches ? globalThis.__pendingFetches[$fetchId] : null;
                        if (pending && pending.resolve) {
                            var bodyText = globalThis.$responseBodyVar;
                            delete globalThis.$responseBodyVar;
                            delete globalThis.__pendingFetches[$fetchId];
                            var headersObj = $responseHeadersJson;
                            var headers = typeof Headers !== 'undefined' ? new Headers(headersObj) : {
                                get: function(k) { return headersObj[k] || headersObj[k.toLowerCase()] || null; }
                            };
                            pending.resolve({
                                ok: ${response.status in 200..299},
                                status: ${response.status},
                                url: '${responseUrl.replace("'", "\\'")}',
                                headers: headers,
                                text: function() { return Promise.resolve(bodyText); },
                                json: function() { return Promise.resolve(JSON.parse(bodyText)); }
                            });
                        }
                    })();
                """.trimIndent())
            }
        } catch (e: Exception) {
            Log.error { "J2V8PluginWrapper: Error processing fetch: ${e.message}" }
        }
    }

    private fun parseNovelList(jsonStr: String): List<PluginNovel> =
        JSPluginJsonParser.parseNovelList(json, jsonStr)

    private fun parseNovelDetails(jsonStr: String): PluginNovelDetails =
        JSPluginJsonParser.parseNovelDetails(json, jsonStr)

    private fun parseChapterList(jsonStr: String): List<PluginChapter> =
        JSPluginJsonParser.parseChapterList(json, jsonStr)

    private fun parseChapterPage(jsonStr: String): ChapterPage =
        JSPluginJsonParser.parseChapterPage(json, jsonStr)
}
