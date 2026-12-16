package ireader.domain.js.loader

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

/**
 * Desktop implementation using GraalVM Polyglot loaded from plugin.
 */
actual fun createEngine(bridgeService: JSBridgeService): JSEngine {
    if (GraalVMEngineHelper.isGraalVMReady()) {
        return GraalVMReflectionEngine(bridgeService)
    }
    
    if (GraalVMEngineHelper.tryInitializeGraalVM()) {
        return GraalVMReflectionEngine(bridgeService)
    }
    
    return StubJSEngine("GraalVM JavaScript Engine")
}

/**
 * Helper object to manage GraalVM plugin integration.
 */
object GraalVMEngineHelper : KoinComponent {
    private const val GRAALVM_PLUGIN_ID = "io.github.ireaderorg.plugins.graalvm-engine"

    
    private var graalvmReady = false
    private var initAttempted = false
    private var graalvmClassLoader: ClassLoader? = null
    
    // Cached class and method references for performance
    private var cachedContextClass: Class<*>? = null
    private var cachedContextBuilderClass: Class<*>? = null
    private var cachedValueClass: Class<*>? = null
    private var cachedCreateMethod: Method? = null
    private var cachedNewBuilderMethod: Method? = null
    private var cachedBuildMethod: Method? = null
    private var cachedEvalMethod: Method? = null
    private var cachedCloseMethod: Method? = null
    private var cachedAsStringMethod: Method? = null
    private var cachedAllowAllAccessMethod: Method? = null
    
    private val pluginManager: PluginManager by inject()
    
    fun isGraalVMReady(): Boolean = graalvmReady
    fun isGraalVMLoaded(): Boolean = graalvmReady
    fun getGraalVMClassLoader(): ClassLoader? = graalvmClassLoader
    
    // Provide cached references
    fun getContextClass(): Class<*>? = cachedContextClass
    fun getValueClass(): Class<*>? = cachedValueClass
    fun getNewBuilderMethod(): Method? = cachedNewBuilderMethod
    fun getAllowAllAccessMethod(): Method? = cachedAllowAllAccessMethod
    fun getBuildMethod(): Method? = cachedBuildMethod
    fun getEvalMethod(): Method? = cachedEvalMethod
    fun getCloseMethod(): Method? = cachedCloseMethod
    fun getAsStringMethod(): Method? = cachedAsStringMethod
    
    @Synchronized
    fun tryInitializeGraalVM(): Boolean {
        if (graalvmReady) return true
        
        val pluginClassLoader = PluginClassLoader.getClassLoader(GRAALVM_PLUGIN_ID)
        if (pluginClassLoader == null) {
            Log.info { "GraalVMEngineHelper: Plugin ClassLoader not available yet" }
            return false
        }
        
        // Allow retry if we have a new classloader (plugin was reinstalled)
        if (initAttempted && graalvmClassLoader == pluginClassLoader) {
            Log.debug { "GraalVMEngineHelper: Already attempted with this classloader" }
            return false
        }
        
        Log.info { "GraalVMEngineHelper: Initializing GraalVM..." }
        
        try {
            // Load GraalVM Polyglot classes via reflection
            val contextClass = pluginClassLoader.loadClass("org.graalvm.polyglot.Context")
            val valueClass = pluginClassLoader.loadClass("org.graalvm.polyglot.Value")
            
            cachedContextClass = contextClass
            cachedValueClass = valueClass
            
            // Get Context.newBuilder("js") method
            cachedNewBuilderMethod = contextClass.getMethod("newBuilder", Array<String>::class.java)
            
            // Get Builder class and methods
            val builderClass = pluginClassLoader.loadClass("org.graalvm.polyglot.Context\$Builder")
            cachedContextBuilderClass = builderClass
            cachedAllowAllAccessMethod = builderClass.getMethod("allowAllAccess", Boolean::class.java)
            cachedBuildMethod = builderClass.getMethod("build")
            
            // Get Context methods
            cachedEvalMethod = contextClass.getMethod("eval", String::class.java, CharSequence::class.java)
            cachedCloseMethod = contextClass.getMethod("close")
            
            // Get Value methods
            cachedAsStringMethod = valueClass.getMethod("asString")
            
            // Test creating a context with ICU disabled to avoid NoClassDefFoundError
            val builder = cachedNewBuilderMethod?.invoke(null, arrayOf("js"))
            var configuredBuilder = cachedAllowAllAccessMethod?.invoke(builder, true)
            
            // Try to disable ICU-based Intl and set UTC timezone
            try {
                val optionMethod = configuredBuilder?.javaClass?.getMethod("option", String::class.java, String::class.java)
                configuredBuilder = optionMethod?.invoke(configuredBuilder, "js.intl-402", "false")
                configuredBuilder = optionMethod?.invoke(configuredBuilder, "js.timezone", "UTC")
            } catch (e: Exception) {
                Log.debug { "GraalVMEngineHelper: Could not set js.intl-402 option: ${e.message}" }
            }
            
            val context = cachedBuildMethod?.invoke(configuredBuilder)
            cachedCloseMethod?.invoke(context)
            
            graalvmClassLoader = pluginClassLoader
            graalvmReady = true
            initAttempted = true
            Log.info { "GraalVMEngineHelper: GraalVM initialized successfully!" }
            return true
            
        } catch (e: Exception) {
            Log.error { "GraalVMEngineHelper: Failed to initialize: ${e.message}" }
            Log.error { "GraalVMEngineHelper: Exception type: ${e.javaClass.name}" }
            if (e.cause != null) {
                Log.error { "GraalVMEngineHelper: Cause: ${e.cause?.message}" }
            }
            ireader.core.log.Log.error(e, "Unexpected error")
            initAttempted = true
            graalvmClassLoader = pluginClassLoader // Remember which classloader failed
            return false
        }
    }
    
    fun reset() {
        initAttempted = false
        graalvmReady = false
        graalvmClassLoader = null
        cachedContextClass = null
        cachedContextBuilderClass = null
        cachedValueClass = null
        cachedCreateMethod = null
        cachedNewBuilderMethod = null
        cachedBuildMethod = null
        cachedEvalMethod = null
        cachedCloseMethod = null
        cachedAsStringMethod = null
        cachedAllowAllAccessMethod = null
    }
    
    fun isGraalVMPluginAvailable(): Boolean {
        if (PluginClassLoader.getClassLoader(GRAALVM_PLUGIN_ID) != null) return true
        val plugins = pluginManager.pluginsFlow.value
        val graalvmPlugin = plugins.find { it.id == GRAALVM_PLUGIN_ID }
        return graalvmPlugin != null && graalvmPlugin.status == PluginStatus.ENABLED
    }
    
    fun onGraalVMPluginAvailable() {
        if (!graalvmReady) {
            Log.info { "GraalVMEngineHelper: Plugin became available, resetting" }
            reset()
        }
    }
}

/**
 * GraalVM Polyglot engine implementation using reflection.
 * 
 * Uses GraalVM's Polyglot API loaded from the plugin's classloader.
 */
private class GraalVMReflectionEngine(
    private val bridgeService: JSBridgeService
) : JSEngine {
    
    private var context: Any? = null
    private var isEngineLoaded = false
    private val mutex = Mutex()
    
    // Use cached method references from helper
    private val newBuilderMethod = GraalVMEngineHelper.getNewBuilderMethod()
    private val allowAllAccessMethod = GraalVMEngineHelper.getAllowAllAccessMethod()
    private val buildMethod = GraalVMEngineHelper.getBuildMethod()
    private val evalMethod = GraalVMEngineHelper.getEvalMethod()
    private val closeMethod = GraalVMEngineHelper.getCloseMethod()
    private val asStringMethod = GraalVMEngineHelper.getAsStringMethod()
    
    override suspend fun loadPlugin(jsCode: String, pluginId: String): LNReaderPlugin = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                // Close existing context if any
                context?.let { 
                    try { closeMethod?.invoke(it) } catch (e: Exception) {}
                }
                
                Log.info { "GraalVMReflectionEngine: Creating context for plugin: $pluginId" }
                
                // Create new GraalVM Context with JS language
                val builder = newBuilderMethod?.invoke(null, arrayOf("js"))
                    ?: throw ireader.domain.js.engine.PluginLoadException("Failed to create Context builder")
                
                // Configure builder to suppress warnings and allow all access
                var configuredBuilder = allowAllAccessMethod?.invoke(builder, true)
                
                // Try to set options
                try {
                    val optionMethod = configuredBuilder?.javaClass?.getMethod("option", String::class.java, String::class.java)
                    // Suppress interpreter-only warning
                    configuredBuilder = optionMethod?.invoke(configuredBuilder, "engine.WarnInterpreterOnly", "false")
                    // Disable ICU-based Intl to avoid NoClassDefFoundError for ICU classes
                    // Note: js.intl-402 is the correct option name (not js.ecma-402)
                    configuredBuilder = optionMethod?.invoke(configuredBuilder, "js.intl-402", "false")
                    // Use UTC timezone to avoid ICU TimeZone dependency
                    configuredBuilder = optionMethod?.invoke(configuredBuilder, "js.timezone", "UTC")
                } catch (e: Exception) {
                    Log.debug { "GraalVM: Could not set options: ${e.message}" }
                }
                
                val builderWithAccess = configuredBuilder
                
                val ctx = buildMethod?.invoke(builderWithAccess)
                    ?: throw ireader.domain.js.engine.PluginLoadException("Failed to build Context")
                context = ctx
                
                Log.info { "GraalVMReflectionEngine: Context created, loading adapter code..." }
                
                // Load cached adapter code
                try {
                    evalMethod?.invoke(ctx, "js", JSAdapterCode.desktopCode)
                } catch (e: Exception) {
                    val cause = if (e is java.lang.reflect.InvocationTargetException) e.targetException else e
                    Log.error { "GraalVM: Failed to load adapter code: ${cause.message}" }
                    throw cause
                }
                
                // Setup bridge for fetch
                setupBridge(ctx)
                
                // Initialize module system + require() shim (must come after fetch bridge)
                try {
                    evalMethod?.invoke(ctx, "js", RequireShimJs.CODE)
                } catch (e: Exception) {
                    val cause = if (e is java.lang.reflect.InvocationTargetException) e.targetException else e
                    Log.error { "GraalVM: Failed to load require() shim: ${cause.message}" }
                    throw cause
                }
                evalMethod?.invoke(ctx, "js", "var exports = {}; var module = { exports: exports };")
                
                Log.info { "GraalVMReflectionEngine: Loading plugin code (${jsCode.length} chars)..." }
                
                // Load the plugin code
                try {
                    evalMethod?.invoke(ctx, "js", jsCode)
                } catch (e: Exception) {
                    val cause = if (e is java.lang.reflect.InvocationTargetException) e.targetException else e
                    Log.error { "GraalVM: Failed to load plugin code: ${cause.message}" }
                    ireader.core.log.Log.error(cause, "Unexpected error")
                    throw cause
                }
                
                Log.info { "GraalVMReflectionEngine: Plugin code loaded, extracting metadata..." }
                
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
                
                val metadataValue = try {
                    evalMethod?.invoke(ctx, "js", metadataScript)
                } catch (e: Exception) {
                    val cause = if (e is java.lang.reflect.InvocationTargetException) e.targetException else e
                    Log.error { "GraalVM: Failed to extract metadata: ${cause.message}" }
                    ireader.core.log.Log.error(cause, "Unexpected error")
                    throw cause
                }
                
                val metadataJson = try {
                    asStringMethod?.invoke(metadataValue) as? String
                } catch (e: Exception) {
                    Log.warn { "GraalVM: Could not convert metadata to string: ${e.message}" }
                    null
                }
                
                Log.info { "GraalVMReflectionEngine: Plugin loaded successfully, metadata: $metadataJson" }
                
                isEngineLoaded = true
                
                // Create wrapper with pre-extracted metadata
                GraalVMPluginWrapper(this@GraalVMReflectionEngine, pluginId, bridgeService, metadataJson)
                
            } catch (e: Exception) {
                val actualError = if (e is java.lang.reflect.InvocationTargetException) e.targetException else e
                Log.error { "GraalVMReflectionEngine: Failed to load plugin $pluginId: ${actualError.javaClass.name}: ${actualError.message}" }
                ireader.core.log.Log.error(actualError, "Unexpected error")
                close()
                throw ireader.domain.js.engine.PluginLoadException(
                    "Failed to load plugin: $pluginId - ${actualError.message ?: actualError.javaClass.name}", 
                    actualError
                )
            }
        }
    }
    
    private fun setupBridge(ctx: Any) {
        evalMethod?.invoke(ctx, "js", """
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
            val value = evalMethod?.invoke(context, "js", script)
            asStringMethod?.invoke(value) as? String
        } catch (e: Exception) {
            val cause = if (e is java.lang.reflect.InvocationTargetException) e.targetException else e
            Log.warn { "GraalVM: evaluateStringScript error: ${cause.message}" }
            null
        }
    }
    
    fun evaluateVoidScript(script: String) {
        try {
            evalMethod?.invoke(context, "js", script)
        } catch (e: Exception) {
            val cause = if (e is java.lang.reflect.InvocationTargetException) e.targetException else e
            val errorMsg = cause.message ?: cause.toString()
            
            // Check if this is an ICU-related error
            if (errorMsg.contains("icu", ignoreCase = true) || 
                errorMsg.contains("TimeZone", ignoreCase = true) ||
                errorMsg.contains("NoClassDefFoundError", ignoreCase = true)) {
                Log.warn { "GraalVM: ICU-related error in evaluateVoidScript, script may have used Date/Intl features: $errorMsg" }
                // Don't rethrow - the polyfills should handle this gracefully
            } else {
                Log.warn { "GraalVM: evaluateVoidScript error: $errorMsg" }
            }
        }
    }
    
    override fun close() {
        try {
            context?.let { closeMethod?.invoke(it) }
        } catch (e: Exception) {}
        context = null
        isEngineLoaded = false
    }
    
    override fun isLoaded(): Boolean = isEngineLoaded
}


/**
 * GraalVM plugin wrapper with cached metadata.
 */
private class GraalVMPluginWrapper(
    private val engine: GraalVMReflectionEngine,
    private val pluginId: String,
    private val bridgeService: JSBridgeService,
    metadataJson: String?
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

    // Return cached values - no GraalVM calls needed
    override suspend fun getId(): String = cachedId
    override suspend fun getName(): String = cachedName
    override suspend fun getSite(): String = cachedSite
    override suspend fun getVersion(): String = cachedVersion
    override suspend fun getLang(): String = cachedLang
    override suspend fun getIcon(): String = cachedIcon

    override suspend fun searchNovels(query: String, page: Int): List<PluginNovel> = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                val resultJson = awaitPromise("__wrappedPlugin.searchNovels('${query.replace("'", "\\'")}', $page)")
                parseNovelList(resultJson)
            } catch (e: Exception) {
                Log.error { "GraalVMPluginWrapper: Error in searchNovels: ${e.message}" }
                emptyList()
            }
        }
    }

    override suspend fun popularNovels(page: Int, filters: Map<String, Any>): List<PluginNovel> = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                Log.error { "[GraalVM-Kotlin] ========== POPULAR NOVELS START ==========" }
                Log.error { "[GraalVM-Kotlin] popularNovels called: page=$page, plugin=$cachedName" }
                val resultJson = awaitPromise("__wrappedPlugin.popularNovels($page)")
                val novels = parseNovelList(resultJson)
                Log.error { "[GraalVM-Kotlin] POPULAR returned ${novels.size} novels" }
                if (novels.isNotEmpty()) {
                    val first3 = novels.take(3).mapIndexed { i, n -> "${i+1}. ${n.name}" }.joinToString(", ")
                    Log.error { "[GraalVM-Kotlin] POPULAR First 3: $first3" }
                }
                Log.error { "[GraalVM-Kotlin] ========== POPULAR NOVELS END ==========" }
                novels
            } catch (e: Exception) {
                Log.error { "GraalVMPluginWrapper: Error in popularNovels: ${e.message}" }
                emptyList()
            }
        }
    }

    override suspend fun latestNovels(page: Int): List<PluginNovel> = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                Log.error { "[GraalVM-Kotlin] ========== LATEST NOVELS START ==========" }
                Log.error { "[GraalVM-Kotlin] latestNovels called: page=$page, plugin=$cachedName" }
                val resultJson = awaitPromise("__wrappedPlugin.latestNovels($page)")
                val novels = parseNovelList(resultJson)
                Log.error { "[GraalVM-Kotlin] LATEST returned ${novels.size} novels" }
                if (novels.isNotEmpty()) {
                    val first3 = novels.take(3).mapIndexed { i, n -> "${i+1}. ${n.name}" }.joinToString(", ")
                    Log.error { "[GraalVM-Kotlin] LATEST First 3: $first3" }
                }
                Log.error { "[GraalVM-Kotlin] ========== LATEST NOVELS END ==========" }
                novels
            } catch (e: Exception) {
                Log.error { "GraalVMPluginWrapper: Error in latestNovels: ${e.message}" }
                emptyList()
            }
        }
    }

    override suspend fun getNovelDetails(url: String): PluginNovelDetails = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                val resultJson = awaitPromise("__wrappedPlugin.getNovelDetails('${url.replace("'", "\\'")}')")
                parseNovelDetails(resultJson)
            } catch (e: Exception) {
                Log.error { "GraalVMPluginWrapper: Error in getNovelDetails: ${e.message}" }
                PluginNovelDetails("", url, "", null, null, emptyList(), null)
            }
        }
    }

    override suspend fun getChapters(url: String): List<PluginChapter> = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                val resultJson = awaitPromise("__wrappedPlugin.getChapters('${url.replace("'", "\\'")}')")
                parseChapterList(resultJson)
            } catch (e: Exception) {
                Log.error { "GraalVMPluginWrapper: Error in getChapters: ${e.message}" }
                emptyList()
            }
        }
    }
    
    override suspend fun getChaptersPage(url: String, page: Int): ChapterPage = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                val resultJson = awaitPromise("__wrappedPlugin.getChaptersPage('${url.replace("'", "\\'")}', $page)")
                parseChapterPage(resultJson)
            } catch (e: Exception) {
                Log.error { "GraalVMPluginWrapper: Error in getChaptersPage: ${e.message}" }
                ChapterPage(emptyList(), 1, page)
            }
        }
    }
    
    override suspend fun getChapterPageCount(url: String): Int = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                val result = awaitPromise("__wrappedPlugin.getChapterPageCount('${url.replace("'", "\\'")}')")
                result.toIntOrNull() ?: 1
            } catch (e: Exception) {
                Log.error { "GraalVMPluginWrapper: Error in getChapterPageCount: ${e.message}" }
                1
            }
        }
    }

    override suspend fun getChapterContent(url: String): String = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                awaitPromise("__wrappedPlugin.getChapterContent('${url.replace("'", "\\'")}')")
            } catch (e: Exception) {
                Log.error { "GraalVMPluginWrapper: Error in getChapterContent: ${e.message}" }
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
            
            // Flush JS console logs to Kotlin
            flushJsConsoleLogs()

            val status = engine.evaluateStringScript("String(globalThis.__ps_$promiseId || 0)")

            when (status) {
                "1" -> {
                    val result = engine.evaluateStringScript("globalThis.__pr_$promiseId") ?: ""
                    engine.evaluateVoidScript("delete globalThis.__pr_$promiseId; delete globalThis.__ps_$promiseId;")
                    flushJsConsoleLogs() // Final flush
                    return result
                }
                "2" -> {
                    val error = engine.evaluateStringScript("globalThis.__pe_$promiseId") ?: "Unknown error"
                    engine.evaluateVoidScript("delete globalThis.__pe_$promiseId; delete globalThis.__ps_$promiseId;")
                    flushJsConsoleLogs() // Final flush
                    throw Exception("Promise rejected: $error")
                }
            }

            delay(1) // Faster polling
        }

        engine.evaluateVoidScript("delete globalThis.__pr_$promiseId; delete globalThis.__ps_$promiseId; delete globalThis.__pe_$promiseId;")
        flushJsConsoleLogs() // Final flush on timeout
        throw Exception("Promise timeout after ${timeout}ms")
    }
    
    /**
     * Flush JS console logs to Kotlin Log
     */
    private fun flushJsConsoleLogs() {
        try {
            val logsJson = engine.evaluateStringScript("JSON.stringify(globalThis.__consoleLogs || [])")
            if (logsJson != null && logsJson != "[]") {
                val logs = json.parseToJsonElement(logsJson).jsonArray
                for (log in logs) {
                    val msg = log.jsonPrimitive.content
                    Log.info { msg }
                }
                engine.evaluateVoidScript("globalThis.__consoleLogs = [];")
            }
        } catch (e: Exception) {
            // Ignore errors in log flushing
        }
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
                val requestUrl = fetchData["requestUrl"]?.jsonPrimitive?.content ?: url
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
            Log.error { "GraalVMPluginWrapper: Error processing fetch: ${e.message}" }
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
