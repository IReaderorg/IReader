package ireader.domain.catalogs

import ireader.core.log.Log
import ireader.core.source.LocalCatalogSource
import ireader.core.util.SynchronizedMap
import ireader.core.util.createICoroutineScope
import ireader.core.util.replace
import ireader.core.util.synchronizedMapOf
import ireader.core.util.synchronizedSetOf
import ireader.domain.catalogs.service.CatalogInstallationChange
import ireader.domain.catalogs.service.CatalogInstallationChanges
import ireader.domain.catalogs.service.CatalogLoader
import ireader.domain.catalogs.service.CatalogRemoteRepository
import ireader.domain.models.entities.CatalogBundled
import ireader.domain.models.entities.CatalogInstalled
import ireader.domain.models.entities.CatalogLocal
import ireader.domain.models.entities.CatalogRemote
import ireader.domain.utils.extensions.currentTimeToLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.plus
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

/**
 * Optimized CatalogStore with improved performance for catalog and JS plugin loading.
 * 
 * Performance optimizations:
 * 1. Parallel plugin loading with configurable concurrency
 * 2. Batched UI updates to reduce recomposition
 * 3. Lazy initialization of non-critical data
 * 4. Efficient lookup maps using ConcurrentHashMap
 * 5. Debounced flow emissions to prevent UI thrashing
 * 6. Priority-based loading for frequently used plugins
 */
@OptIn(FlowPreview::class)
class CatalogStore(
    private val loader: CatalogLoader,
    catalogPreferences: CatalogPreferences,
    private val catalogRemoteRepository: CatalogRemoteRepository,
    private val installationChanges: CatalogInstallationChanges,
    private val localCatalogSource: LocalCatalogSource,
    private val userSourceLoader: ireader.domain.usersource.catalog.UserSourceCatalogLoader,
) {
    companion object {
        /** Maximum concurrent plugin loads to balance speed vs memory */
        private const val MAX_CONCURRENT_LOADS = 4
        
        /** Batch size for UI updates during bulk loading */
        private const val BATCH_UPDATE_SIZE = 5
        
        /** Debounce time for flow emissions (ms) */
        private const val FLOW_DEBOUNCE_MS = 100L
    }

    // A broken plugin must not take the app down: without a handler, any throwable escaping
    // an install/uninstall job reached the thread's uncaught-exception handler and crashed
    private val scope = createICoroutineScope() + CoroutineExceptionHandler { _, e ->
        Log.error("CatalogStore: background catalog job failed", e)
    }
    
    // Thread-safe tracking sets using KMP SynchronizedSet
    private val stubSourceIds: MutableSet<Long> = synchronizedSetOf()
    private val loadingSourceIds: MutableSet<Long> = synchronizedSetOf()
    
    // Lock-free atomic map references for O(1) lookup without race conditions
    @kotlin.concurrent.Volatile
    private var catalogsBySourceMap: Map<Long, CatalogLocal> = emptyMap()
    
    @kotlin.concurrent.Volatile
    private var catalogsByPkgName: Map<String, CatalogLocal> = emptyMap()
    
    // Semaphore to limit concurrent plugin loading
    private val loadingSemaphore = Semaphore(MAX_CONCURRENT_LOADS)
    
    // Channel for batched catalog updates
    private val catalogUpdateChannel = Channel<CatalogUpdate>(Channel.BUFFERED)
    
    // Flow states
    private val loadingSourcesFlow = MutableStateFlow<Set<Long>>(emptySet())
    private val catalogsFlow = MutableStateFlow<List<CatalogLocal>>(emptyList())
    private val _isInitialized = MutableStateFlow(false)

    var catalogs = emptyList<CatalogLocal>()
        private set(value) {
            field = value
            // Update lookup maps efficiently
            updateLookupMaps(value)
            // Update derived data
            updatableCatalogs = value.asSequence()
                .filterIsInstance<CatalogInstalled>()
                .filter { it.hasUpdate }
                .toList()
            catalogsFlow.value = value
        }

    var updatableCatalogs = emptyList<CatalogInstalled>()
        private set

    private var remoteCatalogs = emptyList<CatalogRemote>()
    
    // Atomic remote catalog lookup map
    @kotlin.concurrent.Volatile
    private var remoteCatalogsByPkgName: Map<String, CatalogRemote> = emptyMap()

    // Deprecated: Use catalogsBySourceMap instead
    private var catalogsBySource = emptyMap<Long, CatalogLocal>()

    private val pinnedCatalogsPreference = catalogPreferences.pinnedCatalogs()
    
    // Cached pinned catalog IDs to avoid repeated preference reads
    @kotlin.concurrent.Volatile
    private var cachedPinnedIds: Set<String> = emptySet()

    private val lock = Mutex()

    // Lazy initialization flag - prevents blocking startup
    @kotlin.concurrent.Volatile
    private var initializationStarted = false
    
    init {
        // Start batch update processor and persistent listeners once
        startBatchUpdateProcessor()
        
        scope.launch {
            // Listen for installation changes
            launch {
                installationChanges.flow.collect { change ->
                    handleInstallationChange(change)
                }
            }
            
            // Listen for remote catalog updates with debouncing
            launch {
                catalogRemoteRepository.getRemoteCatalogsFlow()
                    .debounce(FLOW_DEBOUNCE_MS)
                    .distinctUntilChanged()
                    .collect { remotes ->
                        updateRemoteCatalogs(remotes)
                    }
            }
        }
    }
    
    /** Cancel persistent observers. Join the returned job before closing the catalog database. */
    fun release(): Job = scope.coroutineContext.job.also { it.cancel() }

    /**
     * Retry loading JS plugins.
     * Call this after the J2V8 plugin becomes available.
     */
    /**
     * Last load error per JS plugin id, so the UI can explain why a source is
     * missing/pending instead of showing it as silently broken.
     */
    fun getJSPluginLoadErrors(): Map<String, String> {
        val asyncLoader = loader as? ireader.domain.catalogs.service.AsyncPluginLoader ?: return emptyMap()
        return asyncLoader.getJSPluginLoadErrors()
    }

    fun retryJSPluginLoading() {
        val asyncLoader = loader as? ireader.domain.catalogs.service.AsyncPluginLoader ?: return
        
        scope.launch {
            try {
                Log.info("CatalogStore: Retrying JS plugin loading...")
                
                // Reset the JS engine (platform-specific)
                onJ2V8PluginAvailable()
                
                // Reset the JS engine missing state
                _jsEngineMissing.value = false
                _pendingJSPluginsCount.value = 0
                
                // Reload JS plugins
                asyncLoader.loadJSPluginsAsync { catalog ->
                    scope.launch {
                        val isPinned = catalog.sourceId.toString() in cachedPinnedIds
                        val updated = catalog.copy(isPinned = isPinned)
                        catalogUpdateChannel.send(CatalogUpdate.Add(updated))
                    }
                }
                
                // Update state after loading
                _jsEngineMissing.value = asyncLoader.isJSEngineMissing()
                _pendingJSPluginsCount.value = asyncLoader.getPendingJSPluginsCount()
                
                if (!_jsEngineMissing.value) {
                    Log.info("CatalogStore: JS plugins loaded successfully!")
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("CatalogStore: Failed to retry JS plugin loading", e)
            }
        }
    }
    
    /**
     * Trigger lazy initialization - call this when catalogs are first needed.
     * This is safe to call multiple times - only the first call will initialize.
     */
    fun ensureInitialized() {
        if (_isInitialized.value || initializationStarted) return
        
        scope.launch {
            lock.withLock {
                if (initializationStarted) return@withLock
                initializationStarted = true
                
                try {
                    // Cache pinned IDs
                    cachedPinnedIds = pinnedCatalogsPreference.get()
                    initializeCatalogs()
                } catch (e: CancellationException) {
                    initializationStarted = false
                    throw e
                } catch (e: Throwable) {
                    Log.error("CatalogStore: Initialization failed", e)
                    if (!_isInitialized.value) initializationStarted = false
                }
            }
        }
    }
    
    /**
     * Initialize catalogs with optimized loading strategy.
     * 
     * Loading order for fast startup:
     * 1. Load stub sources IMMEDIATELY (shows sources in UI right away)
     * 2. Load engine plugins in background
     * 3. Replace stubs with actual sources as they load
     */
    private suspend fun initializeCatalogs() {
        withContext(Dispatchers.Default) {
            val startTime = currentTimeToLong()
            
            // Cache pinned IDs once
            cachedPinnedIds = pinnedCatalogsPreference.get()
            
            // STEP 1: Load all catalogs INCLUDING stub sources IMMEDIATELY
            // This shows sources in UI right away (stubs are not clickable but visible)
            val processedCatalogs = processLoadedCatalogs(loader.loadAll()).toMutableList()
            
            // Load user-defined sources
            try {
                val userSourceCatalogs = userSourceLoader.getEnabledCatalogs()
                processedCatalogs.addAll(userSourceCatalogs)
                Log.debug { "CatalogStore: Loaded ${userSourceCatalogs.size} user sources" }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("CatalogStore: Failed to load user sources", e)
            }
            
            // Update UI immediately with stubs
            catalogs = processedCatalogs
            _isInitialized.value = true
            
            // Mark stub sources as loading
            val stubIds = stubSourceIds.toSet()
            if (stubIds.isNotEmpty()) {
                loadingSourceIds.addAll(stubIds)
                loadingSourcesFlow.value = loadingSourceIds.toSet()
                Log.info("CatalogStore: Showing ${stubIds.size} stub sources while loading actual plugins...")
            }
            
            val loadTime = currentTimeToLong() - startTime
            Log.debug { "CatalogStore: Initial load completed in ${loadTime}ms (${processedCatalogs.size} catalogs, ${stubIds.size} stubs)" }
            
            // STEP 2: Load engine plugins in background AFTER showing stubs
            val asyncLoader = loader as? ireader.domain.catalogs.service.AsyncPluginLoader
            if (asyncLoader != null && stubIds.isNotEmpty()) {
                Log.info("CatalogStore: Loading engine plugins in background...")
                asyncLoader.loadEnginePlugins()
            }
            
            // STEP 3: Start background plugin loading to replace stubs
            startBackgroundPluginLoading()
        }
    }
    
    private fun processLoadedCatalogs(loaded: List<CatalogLocal>): List<CatalogLocal> {
        val seenIds = mutableSetOf<Long>()
        return loaded.mapNotNull { catalog ->
            try {
                val id = catalog.sourceId
                if (id in seenIds) null else processCatalog(catalog).also { seenIds.add(id) }
            } catch (e: Error) {
                Log.error("CatalogStore: Skipping incompatible catalog", e)
                null
            }
        }
    }

    /** Process a single catalog, tracking stubs and applying pinned state. */
    private fun processCatalog(catalog: CatalogLocal): CatalogLocal {
        // Track stub sources
        if (catalog is ireader.domain.models.entities.JSPluginCatalog &&
            catalog.source is ireader.domain.js.loader.JSPluginStubSource) {
            stubSourceIds.add(catalog.sourceId)
        }
        
        // Apply pinned state
        return if (catalog.sourceId.toString() in cachedPinnedIds) {
            catalog.copy(isPinned = true)
        } else {
            catalog
        }
    }
    
    /**
     * Update lookup maps efficiently with atomic reference swap.
     */
    private fun updateLookupMaps(catalogList: List<CatalogLocal>) {
        val bySource = HashMap<Long, CatalogLocal>(catalogList.size)
        val byPkg = HashMap<String, CatalogLocal>(catalogList.size)
        
        catalogList.forEach { catalog ->
            bySource[catalog.sourceId] = catalog
            
            when (catalog) {
                is CatalogInstalled -> byPkg[catalog.pkgName] = catalog
                is ireader.domain.models.entities.JSPluginCatalog -> 
                    byPkg[catalog.pkgName] = catalog
                else -> {}
            }
        }
        
        // Single atomic reference swap - readers never see empty or partial maps
        catalogsBySourceMap = bySource
        catalogsByPkgName = byPkg
        catalogsBySource = bySource
    }
    
    /**
     * Start the batch update processor for efficient UI updates.
     */
    private fun startBatchUpdateProcessor() {
        scope.launch {
            val pendingUpdates = mutableListOf<CatalogUpdate>()
            
            for (update in catalogUpdateChannel) {
                pendingUpdates.add(update)
                
                if (pendingUpdates.size >= BATCH_UPDATE_SIZE || catalogUpdateChannel.isEmpty) {
                    processBatchUpdates(pendingUpdates.toList())
                    pendingUpdates.clear()
                }
            }
        }
    }
    
    /**
     * Process a batch of catalog updates efficiently.
     */
    private suspend fun processBatchUpdates(updates: List<CatalogUpdate>) {
        if (updates.isEmpty()) return
        
        lock.withLock {
            val currentCatalogs = catalogs.toMutableList()
            
            updates.forEach { update ->
                when (update) {
                    is CatalogUpdate.Add -> {
                        val existingIndex = currentCatalogs.indexOfFirst { it.sourceId == update.catalog.sourceId }
                        if (existingIndex >= 0) {
                            currentCatalogs[existingIndex] = update.catalog
                        } else {
                            currentCatalogs.add(update.catalog)
                        }
                    }
                    is CatalogUpdate.Remove -> {
                        currentCatalogs.removeAll { it.sourceId == update.sourceId }
                    }
                    is CatalogUpdate.Replace -> {
                        val index = currentCatalogs.indexOfFirst { it.sourceId == update.catalog.sourceId }
                        if (index >= 0) {
                            currentCatalogs[index] = update.catalog
                        }
                    }
                }
            }
            
            catalogs = currentCatalogs
        }
    }

    fun get(sourceId: Long?): CatalogLocal? {
        if (sourceId == null) return null
        if (sourceId == -200L) {
            return CatalogBundled(source = localCatalogSource)
        }
        // Ensure initialized on first access
        ensureInitialized()
        // Use efficient map lookup instead of list search
        return catalogsBySourceMap[sourceId]
    }
    
    /**
     * Refreshes user-defined sources in the catalog store.
     * Call this when user sources are added, updated, or deleted.
     */
    suspend fun refreshUserSources() {
        if (!_isInitialized.value) return
        
        lock.withLock {
            val currentCatalogs = catalogs.toMutableList()
            
            // Remove existing user source catalogs
            currentCatalogs.removeAll { it is ireader.domain.models.entities.UserSourceCatalog }
            
            // Add updated user source catalogs
            try {
                val userSourceCatalogs = userSourceLoader.getEnabledCatalogs()
                currentCatalogs.addAll(userSourceCatalogs)
                Log.debug { "CatalogStore: Refreshed ${userSourceCatalogs.size} user sources" }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("CatalogStore: Failed to refresh user sources", e)
            }
            
            catalogs = currentCatalogs
        }
    }
    
    /**
     * Get catalog by package name - O(1) lookup.
     */
    fun getByPkgName(pkgName: String): CatalogLocal? {
        ensureInitialized()
        return catalogsByPkgName[pkgName]
    }

    fun getCatalogsFlow(): Flow<List<CatalogLocal>> {
        ensureInitialized()
        return catalogsFlow
    }
    
    /**
     * Get initialization state flow.
     */
    fun isInitializedFlow(): Flow<Boolean> = _isInitialized

    suspend fun togglePinnedCatalog(sourceId: Long) {
        withContext(Dispatchers.Default) {
            lock.withLock {
                val catalog = catalogsBySourceMap[sourceId] ?: return@withContext
                val position = catalogs.indexOfFirst { it.sourceId == sourceId }
                if (position < 0) return@withContext

                val key = sourceId.toString()
                val newPinnedState = !catalog.isPinned
                
                // Update preference
                cachedPinnedIds = if (newPinnedState) {
                    cachedPinnedIds + key
                } else {
                    cachedPinnedIds - key
                }
                pinnedCatalogsPreference.set(cachedPinnedIds)
                
                // Update catalog
                catalogs = catalogs.replace(position, catalog.copy(isPinned = newPinnedState))
            }
        }
    }
    
    /**
     * Handle installation changes efficiently.
     */
    private fun handleInstallationChange(change: CatalogInstallationChange) {
        when (change) {
            is CatalogInstallationChange.SystemInstall -> onInstalled(change.pkgName, false)
            is CatalogInstallationChange.SystemUninstall -> onUninstalled(change.pkgName, false)
            is CatalogInstallationChange.LocalInstall -> onInstalled(change.pkgName, true)
            is CatalogInstallationChange.LocalUninstall -> onUninstalled(change.pkgName, true)
        }
    }

    private val installJobs = synchronizedMapOf<String, Job>()
    
    private fun onInstalled(pkgName: String, isLocalInstall: Boolean) {
        // Cancel any previous pending install for the same package
        installJobs[pkgName]?.cancel()
        
        // Debounce: wait a bit for all install events to arrive
        installJobs[pkgName] = scope.launch(Dispatchers.Default) {
            kotlinx.coroutines.delay(500)
            
            loadingSemaphore.withPermit {
                lock.withLock {
                    // Clear the DEX cache before loading to ensure fresh code is used
                    loader.clearCatalogCache(pkgName)

                    val catalog = if (isLocalInstall) {
                        loader.loadLocalCatalog(pkgName)
                    } else {
                        loader.loadSystemCatalog(pkgName)
                    }?.let { loadedCatalog ->
                        val isPinned = loadedCatalog.sourceId.toString() in cachedPinnedIds
                        val hasUpdate = checkHasUpdate(loadedCatalog)
                        if (isPinned || hasUpdate) {
                            loadedCatalog.copy(isPinned = isPinned, hasUpdate = hasUpdate)
                        } else {
                            loadedCatalog
                        }
                    }

                    if (catalog == null) {
                        val previous = catalogsByPkgName[pkgName]
                        val sameInstallType = (isLocalInstall && previous is CatalogInstalled.Locally) ||
                            (!isLocalInstall && previous is CatalogInstalled.SystemWide)
                        if (sameInstallType && previous != null) {
                            catalogUpdateChannel.send(CatalogUpdate.Remove(previous.sourceId))
                        } else if (isLocalInstall) {
                            loadSingleJSPlugin(pkgName)
                        }
                        return@launch
                    }

                    catalogUpdateChannel.send(CatalogUpdate.Add(catalog))
                }
            }
        }
    }
    
    /**
     * Load a single JS plugin by package name.
     * This is much more efficient than loading ALL plugins for each installation event.
     *
     * If the JS engine is unavailable (e.g. J2V8 can't load on Android 15+ due to 16KB page
     * size), the loader returns a *pending* catalog built from the plugin's metadata so the
     * source still appears in the list instead of leaving a stub source spinning forever.
     */
    private suspend fun loadSingleJSPlugin(pkgName: String) {
        try {
            val asyncLoader = loader as? ireader.domain.catalogs.service.AsyncPluginLoader ?: run {
                Log.warn { "CatalogStore: Cannot load single JS plugin - loader not an AsyncPluginLoader" }
                return
            }

            val catalog = asyncLoader.loadSingleJSPlugin(pkgName)
            if (catalog != null) {
                val isPinned = catalog.sourceId.toString() in cachedPinnedIds
                val hasUpdate = checkHasUpdate(catalog)
                val updated = catalog.copy(isPinned = isPinned, hasUpdate = hasUpdate)
                catalogUpdateChannel.send(CatalogUpdate.Add(updated))
                stubSourceIds.remove(catalog.sourceId)
                loadingSourceIds.remove(catalog.sourceId)
                loadingSourcesFlow.value = loadingSourceIds.toSet()
                Log.info("CatalogStore: Loaded single JS plugin $pkgName")
            } else {
                // Plugin file not found or metadata couldn't be extracted.
                // Remove any stale stub/loading entry for this package so the UI doesn't spin.
                val stale = catalogsByPkgName[pkgName]
                if (stale != null) {
                    stubSourceIds.remove(stale.sourceId)
                    loadingSourceIds.remove(stale.sourceId)
                    loadingSourcesFlow.value = loadingSourceIds.toSet()
                }
                Log.warn { "CatalogStore: JS plugin $pkgName returned null from loader" }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error("CatalogStore: Failed to load single JS plugin $pkgName", e)
            // On failure, make sure we don't leave a perpetual loading indicator.
            val stale = catalogsByPkgName[pkgName]
            if (stale != null) {
                loadingSourceIds.remove(stale.sourceId)
                loadingSourcesFlow.value = loadingSourceIds.toSet()
            }
        }
    }

    private fun onUninstalled(pkgName: String, isLocalInstall: Boolean) {
        scope.launch(Dispatchers.Default) {
            lock.withLock {
                val installedCatalog = catalogsByPkgName[pkgName] ?: return@launch

                val shouldRemove = when {
                    installedCatalog is CatalogInstalled.Locally && isLocalInstall -> true
                    installedCatalog is CatalogInstalled.SystemWide && !isLocalInstall -> true
                    installedCatalog !is CatalogInstalled.Locally &&
                            installedCatalog !is CatalogInstalled.SystemWide -> true
                    else -> false
                }

                if (shouldRemove) {
                    catalogUpdateChannel.send(CatalogUpdate.Remove(installedCatalog.sourceId))
                }
            }
        }
    }
    
    /**
     * Update remote catalogs and check for updates efficiently.
     */
    private suspend fun updateRemoteCatalogs(remotes: List<CatalogRemote>) {
        remoteCatalogs = remotes
        
        // Update lookup map atomically
        val byPkg = HashMap<String, CatalogRemote>(remotes.size)
        remotes.forEach { byPkg[it.pkgName] = it }
        remoteCatalogsByPkgName = byPkg
        
        // Check for updates in parallel
        lock.withLock {
            val updatedCatalogs = catalogs.map { catalog ->
                if (catalog is CatalogInstalled) {
                    val hasUpdate = checkHasUpdate(catalog)
                    if (catalog.hasUpdate != hasUpdate) {
                        catalog.copy(hasUpdate = hasUpdate)
                    } else {
                        catalog
                    }
                } else {
                    catalog
                }
            }
            
            if (updatedCatalogs != catalogs) {
                catalogs = updatedCatalogs
            }
        }
    }

    private fun checkHasUpdate(catalog: CatalogInstalled): Boolean {
        val remoteCatalog = remoteCatalogsByPkgName[catalog.pkgName] ?: return false
        return remoteCatalog.versionCode > catalog.versionCode
    }
    
    private fun checkHasUpdate(catalog: CatalogLocal): Boolean {
        return when (catalog) {
            is CatalogInstalled -> checkHasUpdate(catalog)
            else -> false
        }
    }

    private fun CatalogLocal.copy(
        isPinned: Boolean = this.isPinned,
        hasUpdate: Boolean = this.hasUpdate,
    ): CatalogLocal {
        return when (this) {
            is CatalogBundled -> copy(isPinned = isPinned)
            is CatalogInstalled.Locally -> copy(isPinned = isPinned, hasUpdate = hasUpdate)
            is CatalogInstalled.SystemWide -> copy(isPinned = isPinned, hasUpdate = hasUpdate)
            is ireader.domain.models.entities.JSPluginCatalog -> copy(isPinned = isPinned, hasUpdate = hasUpdate)
            is ireader.domain.models.entities.UserSourceCatalog -> copy(isPinned = isPinned)
            else -> this
        }
    }

    /**
     * Replace a stub source with the actual loaded source.
     */
    suspend fun replaceStubSource(catalog: ireader.domain.models.entities.JSPluginCatalog) {
        withContext(Dispatchers.Default) {
            lock.withLock {
                val existingCatalog = catalogsBySourceMap[catalog.sourceId] ?: return@withContext
                val isPinned = existingCatalog.isPinned
                val hasUpdate = if (existingCatalog is CatalogInstalled) {
                    existingCatalog.hasUpdate
                } else false

                val updatedCatalog = catalog.copy(isPinned = isPinned, hasUpdate = hasUpdate)
                catalogUpdateChannel.send(CatalogUpdate.Replace(updatedCatalog))
                stubSourceIds.remove(catalog.sourceId)
            }
        }
    }

    fun isStubSource(sourceId: Long): Boolean = sourceId in stubSourceIds

    fun isLoadingSource(sourceId: Long): Boolean = sourceId in loadingSourceIds

    fun getLoadingSourcesFlow(): Flow<Set<Long>> = loadingSourcesFlow

    /**
     * Force reload a single catalog by package name.
     * Clears the DEX cache and reloads the catalog, useful for testing source changes.
     * 
     * @param pkgName The package name of the catalog to reload
     * @return The reloaded catalog, or null if not found
     */
    suspend fun reloadCatalog(pkgName: String): CatalogLocal? {
        return withContext(Dispatchers.Default) {
            lock.withLock {
                Log.info("CatalogStore: Reloading catalog $pkgName")
                
                // Clear the DEX cache for this specific catalog
                loader.clearCatalogCache(pkgName)
                
                // Try to load as local catalog first
                var catalog: CatalogLocal? = loader.loadLocalCatalog(pkgName)
                
                // If not found locally, try system-wide
                if (catalog == null) {
                    catalog = loader.loadSystemCatalog(pkgName)
                }
                
                if (catalog != null) {
                    // Process and update the catalog
                    val processed = processCatalog(catalog)
                    catalogUpdateChannel.send(CatalogUpdate.Add(processed))
                    Log.info("CatalogStore: Catalog $pkgName reloaded successfully")
                    processed
                } else {
                    Log.warn { "CatalogStore: Catalog $pkgName not found for reload" }
                    null
                }
            }
        }
    }

    /**
     * Force reload all catalogs.
     */
    suspend fun reloadCatalogs() {
        withContext(Dispatchers.Default) {
            lock.withLock {
                stubSourceIds.clear()
                cachedPinnedIds = pinnedCatalogsPreference.get()
                
                // Clear all cached catalogs' DEX cache before reloading
                // This ensures fresh code is loaded for all reinstalled sources
                catalogs.filterIsInstance<CatalogInstalled>().forEach { catalog ->
                    loader.clearCatalogCache(catalog.pkgName)
                }
                
                val loadedCatalogs = processLoadedCatalogs(loader.loadAll())

                catalogs = loadedCatalogs
                startBackgroundPluginLoading()
            }
        }
    }

    /**
     * Start background loading of actual plugins with parallel execution.
     */
    private fun startBackgroundPluginLoading() {
        val asyncLoader = loader as? ireader.domain.catalogs.service.AsyncPluginLoader ?: return
        
        scope.launch {
            try {
                val stubsToLoad = stubSourceIds.toSet()
                
                if (stubsToLoad.isNotEmpty()) {
                    loadingSourceIds.addAll(stubsToLoad)
                    loadingSourcesFlow.value = loadingSourceIds.toSet()
                    
                    // Load plugins with callback
                    asyncLoader.loadJSPluginsAsync { catalog ->
                        scope.launch {
                            replaceStubSource(catalog)
                            loadingSourceIds.remove(catalog.sourceId)
                            loadingSourcesFlow.value = loadingSourceIds.toSet()
                        }
                    }
                } else {
                    // First run - add plugins as they load
                    asyncLoader.loadJSPluginsAsync { catalog ->
                        scope.launch {
                            val isPinned = catalog.sourceId.toString() in cachedPinnedIds
                            val updated = catalog.copy(isPinned = isPinned)
                            catalogUpdateChannel.send(CatalogUpdate.Add(updated))
                        }
                    }
                }
                
                // Check if JS engine is missing after loading attempt
                _jsEngineMissing.value = asyncLoader.isJSEngineMissing()
                _pendingJSPluginsCount.value = asyncLoader.getPendingJSPluginsCount()
                
                if (_jsEngineMissing.value && _pendingJSPluginsCount.value > 0) {
                    Log.info("CatalogStore: ${_pendingJSPluginsCount.value} JS plugins require JS engine installation")
                    autoRetryJSPluginLoading()
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("CatalogStore: Failed to load plugins in background", e)
            }
        }
    }

    // Guard so only one auto-retry loop runs at a time
    @kotlin.concurrent.Volatile
    private var autoRetryRunning = false

    /**
     * Auto-retry loading JS plugins while the engine plugin is still starting up.
     * Fixes the startup race where JS sources load before the engine plugin's
     * classloader is registered, leaving all sources stuck as "pending".
     * ponytail: fixed 5x3s backoff; upgrade to event-driven via PluginManager.pluginsFlow if needed.
     */
    private fun autoRetryJSPluginLoading() {
        if (autoRetryRunning) return
        autoRetryRunning = true
        scope.launch {
            try {
                repeat(5) { attempt ->
                    kotlinx.coroutines.delay(3000)
                    if (!_jsEngineMissing.value || _pendingJSPluginsCount.value == 0) return@launch
                    Log.info("CatalogStore: Auto-retrying JS plugin loading (attempt ${attempt + 1})")
                    retryJSPluginLoading()
                }
            } finally {
                autoRetryRunning = false
            }
        }
    }
    
    // Flow to track if JS engine is missing
    private val _jsEngineMissing = MutableStateFlow(false)
    val jsEngineMissing: kotlinx.coroutines.flow.StateFlow<Boolean> = _jsEngineMissing
    
    // Flow to track pending JS plugins count
    private val _pendingJSPluginsCount = MutableStateFlow(0)
    val pendingJSPluginsCount: kotlinx.coroutines.flow.StateFlow<Int> = _pendingJSPluginsCount
    
    /**
     * Check if JS engine is missing (plugins installed but can't be loaded).
     */
    fun isJSEngineMissing(): Boolean {
        val asyncLoader = loader as? ireader.domain.catalogs.service.AsyncPluginLoader
        return asyncLoader?.isJSEngineMissing() == true
    }
    
    /**
     * Get the number of JS plugins pending due to missing engine.
     */
    fun getPendingJSPluginsCount(): Int {
        val asyncLoader = loader as? ireader.domain.catalogs.service.AsyncPluginLoader
        return asyncLoader?.getPendingJSPluginsCount() ?: 0
    }
}

/**
 * Sealed class for catalog update operations.
 */
private sealed class CatalogUpdate {
    data class Add(val catalog: CatalogLocal) : CatalogUpdate()
    data class Remove(val sourceId: Long) : CatalogUpdate()
    data class Replace(val catalog: CatalogLocal) : CatalogUpdate()
}


/**
 * Platform-specific notification that J2V8 plugin is available.
 * On Android, this resets the J2V8EngineHelper to allow retry.
 * On Desktop, this is a no-op (GraalVM is used instead).
 */
expect fun onJ2V8PluginAvailable()
