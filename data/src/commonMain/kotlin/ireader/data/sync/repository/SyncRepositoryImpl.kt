package ireader.data.sync.repository

import ireader.core.log.Log
import ireader.data.sync.ConcurrencyManager
import ireader.data.sync.datasource.DiscoveryDataSource
import ireader.data.sync.datasource.SyncLocalDataSource
import ireader.data.sync.datasource.TransferDataSource
import ireader.domain.models.sync.*
import ireader.domain.repositories.Connection
import ireader.domain.repositories.SyncRepository
import ireader.domain.repositories.SyncResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.withContext
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Implementation of SyncRepository.
 * 
 * Orchestrates device discovery, connection management, and data synchronization
 * between devices using the provided data sources.
 *
 * @property discoveryDataSource Handles device discovery on local network
 * @property transferDataSource Handles data transfer between devices
 * @property localDataSource Handles local database operations
 * @property platformConfig Platform-specific configuration for device ID
 * @property libraryController Controller to notify when books are synced
 */
@OptIn(ExperimentalUuidApi::class)
class SyncRepositoryImpl(
    private val discoveryDataSource: DiscoveryDataSource,
    private val transferDataSource: TransferDataSource,
    private val localDataSource: SyncLocalDataSource,
    private val platformConfig: ireader.domain.config.PlatformConfig,
    private val syncPreferences: ireader.domain.preferences.prefs.SyncPreferences,
    private val libraryController: ireader.domain.services.library.LibraryController? = null,
    private val deviceInfoService: ireader.domain.services.platform.DeviceInfoService? = null
) : SyncRepository {
    
    // Repository scope for Flow lifecycle management (Task 10.1.3)
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    
    // Phase 10.4: Concurrency manager for parallel operations
    private val concurrencyManager = ConcurrencyManager(maxConcurrentTransfers = 3)
    
    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    @kotlin.concurrent.Volatile
    private var isCancelled = false
    
    // Shared Flow for discovered devices to prevent duplicate subscriptions (Task 10.1.3)
    private val _discoveredDevices = discoveryDataSource
        .observeDiscoveredDevices()
        .shareIn(
            scope = repositoryScope,
            started = SharingStarted.WhileSubscribed(5000), // Keep alive 5s after last subscriber
            replay = 1 // Replay last value to new subscribers
        )
    
    /**
     * Dynamically resolve current device info reflecting custom name or hardware platform model.
     */
    fun getCurrentDeviceInfo(): DeviceInfo {
        val deviceId = platformConfig.getDeviceId()
        val customName = syncPreferences.deviceName().get().trim()
        val deviceName = if (customName.isNotBlank()) {
            customName
        } else {
            val model = deviceInfoService?.getDeviceModel()?.trim()
            if (!model.isNullOrBlank()) model else "IReader Device"
        }
        val customTypeStr = syncPreferences.deviceType().get().trim()
        val deviceType = if (customTypeStr.isNotBlank()) {
            DeviceType.fromString(customTypeStr)
        } else {
            mapPlatformDeviceType()
        }
        val appVersion = getAppVersion()

        return DeviceInfo(
            deviceId = deviceId,
            deviceName = deviceName,
            deviceType = deviceType,
            appVersion = appVersion,
            ipAddress = "0.0.0.0",
            port = 8963,
            lastSeen = ireader.core.util.currentTimeMillis()
        )
    }

    private fun mapPlatformDeviceType(): DeviceType {
        return when (deviceInfoService?.getDeviceType()) {
            ireader.domain.services.platform.DeviceType.TABLET -> DeviceType.TABLET
            ireader.domain.services.platform.DeviceType.PHONE -> DeviceType.PHONE
            ireader.domain.services.platform.DeviceType.DESKTOP -> DeviceType.DESKTOP
            ireader.domain.services.platform.DeviceType.TV -> DeviceType.TV
            else -> DeviceType.PHONE
        }
    }
    
    /**
     * Get the app version.
     * Uses BuildConfig if available, otherwise returns default.
     */
    private fun getAppVersion(): String {
        return try {
            // Try to get version from BuildConfig
            // This will be different for each platform
            "2.0.14" // From ProjectConfig
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            "1.0.0"
        }
    }
    
    // ========== Discovery Operations ==========
    
    override suspend fun startDiscovery(): Result<Unit> {
        return try {
            val currentDeviceInfo = getCurrentDeviceInfo()
            Log.info { "[SyncRepository] ========== START DISCOVERY ==========" }
            Log.debug { "[SyncRepository] Broadcasting device info:" }
            Log.debug { "[SyncRepository]   Device ID: ${currentDeviceInfo.deviceId}" }
            Log.debug { "[SyncRepository]   Device Name: ${currentDeviceInfo.deviceName}" }
            Log.debug { "[SyncRepository]   Device Type: ${currentDeviceInfo.deviceType}" }
            Log.debug { "[SyncRepository]   IP: ${currentDeviceInfo.ipAddress}:${currentDeviceInfo.port}" }
            
            // Start broadcasting this device's presence
            discoveryDataSource.startBroadcasting(currentDeviceInfo).getOrThrow()
            Log.info { "[SyncRepository] Broadcasting started successfully" }
            
            // Start discovering other devices
            discoveryDataSource.startDiscovery().getOrThrow()
            Log.info { "[SyncRepository] Discovery started successfully" }
            
            _syncStatus.value = SyncStatus.Discovering
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error(e, "[SyncRepository] ERROR: Failed to start discovery: ${e.message}")
            Result.failure(e)
        }
    }
    
    override suspend fun stopDiscovery(): Result<Unit> {
        return try {
            Log.info { "[SyncRepository] ========== STOP DISCOVERY ==========" }
            
            // Stop broadcasting
            discoveryDataSource.stopBroadcasting().getOrThrow()
            Log.debug { "[SyncRepository] Broadcasting stopped" }
            
            // Stop discovering
            discoveryDataSource.stopDiscovery().getOrThrow()
            Log.debug { "[SyncRepository] Discovery stopped" }
            
            _syncStatus.value = SyncStatus.Idle
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error(e, "[SyncRepository] ERROR: Failed to stop discovery: ${e.message}")
            Result.failure(e)
        }
    }
    
    override fun observeDiscoveredDevices(): Flow<List<DiscoveredDevice>> {
        // Return shared Flow to prevent duplicate subscriptions (Task 10.1.3)
        return _discoveredDevices
    }
    
    override suspend fun getDeviceInfo(deviceId: String): Result<DeviceInfo> {
        return try {
            // Get current list of discovered devices
            val discoveredDevices = discoveryDataSource.observeDiscoveredDevices().first()
            
            // Find the device in the list
            val discoveredDevice = discoveredDevices.find { it.deviceInfo.deviceId == deviceId }
                ?: return Result.failure(Exception("Device not found: $deviceId"))
            
            // Return the DeviceInfo from the discovered device
            Result.success(discoveredDevice.deviceInfo)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ========== Connection Operations ==========
    
    override suspend fun connectToDevice(device: DeviceInfo): Result<Connection> {
        // Phase 10.4.1: Use IO dispatcher for network operations
        return withContext(ireader.domain.utils.extensions.ioDispatcher) {
            try {
                Log.info { "[SyncRepository] ========== CONNECT TO DEVICE ==========" }
                _syncStatus.value = SyncStatus.Connecting(device.deviceName)
                
                // Determine role based on user manual selection
                val shouldBeServer = syncPreferences.isServer()
                
                // Debug logging
                val currentInfo = getCurrentDeviceInfo()
                Log.debug { "[SyncRepository] User selection: ${if (shouldBeServer) "SERVER" else "CLIENT"} mode" }
                Log.debug { "[SyncRepository] Current device ID: ${currentInfo.deviceId}" }
                Log.debug { "[SyncRepository] Remote device ID: ${device.deviceId}" }
                Log.debug { "[SyncRepository] Should be server: $shouldBeServer" }
                Log.debug { "[SyncRepository] Remote device: ${device.deviceName} at ${device.ipAddress}:${device.port}" }
                
                if (shouldBeServer) {
                    // This device acts as SERVER
                    Log.info { "[SyncRepository] ========== ROLE: SERVER ==========" }
                    Log.debug { "[SyncRepository] Starting server on port 8963" }
                    // Start server first and wait for client to connect
                    val serverPort = 8963 // Use fixed port for server
                    val startResult = transferDataSource.startServer(serverPort)
                    
                    if (startResult.isFailure) {
                        Log.error { "[SyncRepository] ERROR: Failed to start server: ${startResult.exceptionOrNull()?.message}" }
                        throw startResult.exceptionOrNull() ?: Exception("Failed to start server")
                    }
                    
                    Log.debug { "[SyncRepository] Server started successfully, waiting for client connection..." }
                    
                    // Wait for actual client connection with timeout
                    var retryCount = 0
                    val maxRetries = 30 // 30 seconds total timeout
                    var connected = false
                    
                    while (retryCount < maxRetries && !connected) {
                        delay(1000L) // Check every second
                        
                        // Check if client has actually connected
                        connected = transferDataSource.hasActiveConnection()
                        
                        if (!connected) {
                            retryCount++
                            if (retryCount % 5 == 0) {
                                Log.debug { "[SyncRepository] Still waiting for client... (${retryCount}s elapsed)" }
                            }
                        }
                    }
                    
                    if (!connected) {
                        // Clean up server if client didn't connect
                        Log.error { "[SyncRepository] ERROR: Client failed to connect after ${maxRetries} seconds" }
                        Log.debug { "[SyncRepository] Stopping server..." }
                        transferDataSource.stopServer()
                        throw Exception("Client failed to connect after ${maxRetries} seconds. Ensure both devices are on the same network and the other device has started sync.")
                    }
                    
                    Log.info { "[SyncRepository] ✓ Client connected successfully!" }
                } else {
                    // This device acts as CLIENT
                    Log.info { "[SyncRepository] ========== ROLE: CLIENT ==========" }
                    Log.debug { "[SyncRepository] Connecting to server at ${device.ipAddress}:${device.port}" }
                    // Connect to the server with retry logic
                    var retryCount = 0
                    val maxRetries = 10
                    var lastError: Exception? = null
                    var connected = false
                    
                    while (retryCount < maxRetries && !connected) {
                        try {
                            // Wait before attempting connection (give server time to start)
                            delay(2000L) // Wait 2 seconds between attempts
                            
                            Log.debug { "[SyncRepository] Connection attempt ${retryCount + 1}/$maxRetries to ${device.ipAddress}:${device.port}" }
                            val connectResult = transferDataSource.connectToDevice(device)
                            
                            if (connectResult.isFailure) {
                                throw connectResult.exceptionOrNull() ?: Exception("Connection failed")
                            }
                            
                            Log.debug { "[SyncRepository] WebSocket connection initiated, verifying session..." }
                            
                            // Verify connection is actually established
                            // Give WebSocket more time to establish and set session
                            delay(1000L) // Increased from 500ms to 1000ms
                            connected = transferDataSource.hasActiveConnection()
                            
                            if (connected) {
                                Log.info { "[SyncRepository] ✓ Connected successfully!" }
                                break // Connection successful
                            } else {
                                Log.warn { "[SyncRepository] WARNING: Connection established but no active session, retrying..." }
                                // Don't increment retry count for this case, just retry
                            }
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.debug { "[SyncRepository] Connection attempt failed: ${e.message}" }
                            lastError = e
                            retryCount++
                            
                            if (retryCount >= maxRetries) {
                                Log.error { "[SyncRepository] ERROR: All connection attempts exhausted" }
                                throw Exception("Failed to connect after $maxRetries attempts: ${e.message}. Ensure the other device has started sync and is acting as server.", e)
                            }
                        }
                    }
                    
                    if (!connected) {
                        Log.error { "[SyncRepository] ERROR: Failed to establish connection after all retries" }
                        throw Exception("Failed to establish connection after $maxRetries attempts. ${lastError?.message ?: "Unknown error"}")
                    }
                }
                
                val connection = Connection(
                    deviceId = device.deviceId,
                    deviceName = device.deviceName
                )
                
                Log.info { "[SyncRepository] ✓ Connection established successfully" }
                Log.debug { "[SyncRepository] Connection details: ${device.deviceName} (${device.deviceId})" }
                
                _syncStatus.value = SyncStatus.Idle
                Result.success(connection)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error(e, "[SyncRepository] ========== CONNECTION FAILED ==========")
                Log.error(e, "[SyncRepository] ERROR: ${e.message}")
                
                _syncStatus.value = SyncStatus.Failed(
                    device.deviceName,
                    SyncError.ConnectionFailed(e.message ?: "Unknown error")
                )
                Result.failure(e)
            }
        }
    }
    
    override suspend fun disconnectFromDevice(connection: Connection): Result<Unit> {
        // Phase 10.4.1: Use IO dispatcher for network operations
        return withContext(ireader.domain.utils.extensions.ioDispatcher) {
            try {
                // Determine role based on user preference or device ID comparison
                val shouldBeServer = syncPreferences.isServer()
                
                if (shouldBeServer) {
                    // This device was SERVER - stop the server
                    transferDataSource.stopServer().getOrThrow()
                } else {
                    // This device was CLIENT - disconnect from server
                    transferDataSource.disconnectFromDevice().getOrThrow()
                }
                
                _syncStatus.value = SyncStatus.Idle
                Result.success(Unit)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                // Log error but still mark as disconnected
                _syncStatus.value = SyncStatus.Idle
                Result.failure(e)
            }
        }
    }
    
    // ========== Sync Operations ==========
    
    override suspend fun exchangeManifests(connection: Connection): Result<Pair<SyncManifest, SyncManifest>> {
        return try {
            Log.info { "[SyncRepository] ========== EXCHANGE MANIFESTS ==========" }
            
            // Build local manifest from local data
            val localManifest = buildLocalManifest()
            Log.debug { "[SyncRepository] Local manifest built: ${localManifest.items.size} items" }
            
            // Determine role based on user manual selection
            val shouldBeServer = syncPreferences.isServer()
            val currentInfo = getCurrentDeviceInfo()
            Log.debug { "[SyncRepository] User selection: ${if (shouldBeServer) "SERVER" else "CLIENT"} mode" }
            Log.debug { "[SyncRepository] Role determination: currentDeviceId=${currentInfo.deviceId}, remoteDeviceId=${connection.deviceId}, shouldBeServer=$shouldBeServer" }
            
            val remoteManifest = if (shouldBeServer) {
                // SERVER: Receive client manifest first, then send ours
                Log.debug { "[SyncRepository] Server: Waiting for client manifest..." }
                val clientManifest = transferDataSource.receiveManifest().getOrThrow()
                Log.debug { "[SyncRepository] Server: Received client manifest with ${clientManifest.items.size} items" }
                
                Log.debug { "[SyncRepository] Server: Sending our manifest..." }
                transferDataSource.sendManifest(localManifest).getOrThrow()
                Log.debug { "[SyncRepository] Server: Manifest sent" }
                
                clientManifest
            } else {
                // CLIENT: Send our manifest first, then receive server's
                Log.debug { "[SyncRepository] Client: Sending our manifest..." }
                transferDataSource.sendManifest(localManifest).getOrThrow()
                Log.debug { "[SyncRepository] Client: Manifest sent" }
                
                Log.debug { "[SyncRepository] Client: Waiting for server manifest..." }
                val serverManifest = transferDataSource.receiveManifest().getOrThrow()
                Log.debug { "[SyncRepository] Client: Received server manifest with ${serverManifest.items.size} items" }
                
                serverManifest
            }
            
            Log.info { "[SyncRepository] ========== MANIFESTS EXCHANGED ==========" }
            Log.debug { "[SyncRepository] Local: ${localManifest.items.size} items" }
            Log.debug { "[SyncRepository] Remote: ${remoteManifest.items.size} items" }
            
            Result.success(Pair(localManifest, remoteManifest))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error(e, "[SyncRepository] ERROR: Failed to exchange manifests: ${e.message}")
            Result.failure(e)
        }
    }
    
    override suspend fun performSync(
        connection: Connection,
        localManifest: SyncManifest,
        remoteManifest: SyncManifest
    ): Result<SyncResult> {
        return try {
            Log.info { "[SyncRepository] ========== PERFORM SYNC ==========" }
            Log.debug { "[SyncRepository] Syncing with: ${connection.deviceName} (${connection.deviceId})" }
            Log.debug { "[SyncRepository] Local manifest: ${localManifest.items.size} items" }
            Log.debug { "[SyncRepository] Remote manifest: ${remoteManifest.items.size} items" }
            
            if (isCancelled) {
                isCancelled = false
                Log.warn { "[SyncRepository] Sync was cancelled" }
                return Result.failure(Exception("Sync cancelled"))
            }
            
            // Phase 10.4.3: Use mutex for thread-safe status updates
            concurrencyManager.withMutex {
                _syncStatus.value = SyncStatus.Syncing(
                    deviceName = connection.deviceName,
                    progress = 0.0f,
                    currentItem = "Starting sync"
                )
            }
            
            val startTime = ireader.core.util.currentTimeMillis()
            
            // Phase 10.4.1: Use Default dispatcher for CPU-intensive manifest comparison
            val (itemsToSend, itemsToReceive) = withContext(Dispatchers.Default) {
                Log.debug { "[SyncRepository] Calculating items to sync..." }
                // Phase 10.4.2: Calculate items in parallel
                val itemsToSendDeferred = async {
                    calculateItemsToSend(localManifest, remoteManifest)
                }
                val itemsToReceiveDeferred = async {
                    calculateItemsToReceive(localManifest, remoteManifest)
                }
                
                Pair(itemsToSendDeferred.await(), itemsToReceiveDeferred.await())
            }
            
            Log.debug { "[SyncRepository] Items to send: ${itemsToSend.size}" }
            Log.debug { "[SyncRepository] Items to receive: ${itemsToReceive.size}" }
            
            val totalItems = itemsToSend.size + itemsToReceive.size
            var itemsSynced = 0
            
            // Phase 10.4.2: Send and receive in parallel using coroutineScope
            itemsSynced = coroutineScope {
                val sendJob = async(ireader.domain.utils.extensions.ioDispatcher) {
                    if (itemsToSend.isNotEmpty()) {
                        Log.debug { "[SyncRepository] Sending ${itemsToSend.size} items..." }
                        
                        // Update progress: preparing to send
                        concurrencyManager.withMutex {
                            _syncStatus.value = SyncStatus.Syncing(
                                deviceName = connection.deviceName,
                                progress = 0.1f,
                                currentItem = "Preparing data to send",
                                currentIndex = 0,
                                totalItems = totalItems
                            )
                        }
                        
                        concurrencyManager.withConcurrencyControl {
                            val dataToSend = buildSyncData(itemsToSend)
                            Log.debug { "[SyncRepository] Built sync data: ${dataToSend.books.size} books, ${dataToSend.chapters.size} chapters, ${dataToSend.history.size} history" }
                            
                            // Update progress: sending data
                            concurrencyManager.withMutex {
                                _syncStatus.value = SyncStatus.Syncing(
                                    deviceName = connection.deviceName,
                                    progress = 0.3f,
                                    currentItem = "Sending ${itemsToSend.size} items",
                                    currentIndex = 0,
                                    totalItems = totalItems
                                )
                            }
                            
                            val sendResult = transferDataSource.sendData(dataToSend)
                            if (sendResult.isFailure) {
                                Log.error { "[SyncRepository] ERROR: Failed to send data: ${sendResult.exceptionOrNull()?.message}" }
                                throw sendResult.exceptionOrNull() ?: Exception("Failed to send data")
                            }
                            
                            Log.info { "[SyncRepository] ✓ Data sent successfully" }
                            
                            // Update progress: send complete
                            concurrencyManager.withMutex {
                                _syncStatus.value = SyncStatus.Syncing(
                                    deviceName = connection.deviceName,
                                    progress = 0.5f,
                                    currentItem = "Sent ${itemsToSend.size} items",
                                    currentIndex = itemsToSend.size,
                                    totalItems = totalItems
                                )
                            }
                            
                            itemsToSend.size
                        }
                    } else {
                        Log.debug { "[SyncRepository] No items to send" }
                        0
                    }
                }
                
                val receiveJob = async(ireader.domain.utils.extensions.ioDispatcher) {
                    if (itemsToReceive.isNotEmpty()) {
                        Log.debug { "[SyncRepository] Receiving ${itemsToReceive.size} items..." }
                        
                        // Update progress: preparing to receive
                        concurrencyManager.withMutex {
                            _syncStatus.value = SyncStatus.Syncing(
                                deviceName = connection.deviceName,
                                progress = 0.5f,
                                currentItem = "Receiving data",
                                currentIndex = itemsToSend.size,
                                totalItems = totalItems
                            )
                        }
                        
                        concurrencyManager.withConcurrencyControl {
                            val receiveResult = transferDataSource.receiveData()
                            if (receiveResult.isFailure) {
                                Log.error { "[SyncRepository] ERROR: Failed to receive data: ${receiveResult.exceptionOrNull()?.message}" }
                                throw receiveResult.exceptionOrNull() ?: Exception("Failed to receive data")
                            }
                            
                            val receivedData = receiveResult.getOrThrow()
                            Log.debug { "[SyncRepository] ✓ Data received: ${receivedData.books.size} books, ${receivedData.chapters.size} chapters, ${receivedData.history.size} history" }
                            
                            // Update progress: applying received data
                            concurrencyManager.withMutex {
                                _syncStatus.value = SyncStatus.Syncing(
                                    deviceName = connection.deviceName,
                                    progress = 0.7f,
                                    currentItem = "Applying ${itemsToReceive.size} items",
                                    currentIndex = itemsToSend.size,
                                    totalItems = totalItems
                                )
                            }
                            
                            Log.debug { "[SyncRepository] Applying received data..." }
                            val applyResult = applySync(receivedData)
                            if (applyResult.isFailure) {
                                Log.error { "[SyncRepository] ERROR: Failed to apply sync: ${applyResult.exceptionOrNull()?.message}" }
                                throw applyResult.exceptionOrNull() ?: Exception("Failed to apply sync")
                            }
                            
                            Log.info { "[SyncRepository] ✓ Data applied successfully" }
                            
                            // Update progress: receive complete
                            concurrencyManager.withMutex {
                                _syncStatus.value = SyncStatus.Syncing(
                                    deviceName = connection.deviceName,
                                    progress = 0.9f,
                                    currentItem = "Applied ${itemsToReceive.size} items",
                                    currentIndex = totalItems,
                                    totalItems = totalItems
                                )
                            }
                            
                            itemsToReceive.size
                        }
                    } else {
                        Log.debug { "[SyncRepository] No items to receive" }
                        0
                    }
                }
                
                // Wait for both operations to complete
                val sent = sendJob.await()
                val received = receiveJob.await()
                Log.debug { "[SyncRepository] Sync operations completed: sent=$sent, received=$received" }
                sent + received
            }
            
            mergeReadingTotals(remoteManifest)
            val duration = ireader.core.util.currentTimeMillis() - startTime
            
            // Phase 10.4.1: Use IO dispatcher for database update
            withContext(ireader.domain.utils.extensions.ioDispatcher) {
                Log.debug { "[SyncRepository] Updating last sync time..." }
                updateLastSyncTime(connection.deviceId, ireader.core.util.currentTimeMillis()).getOrThrow()
            }
            
            val syncResult = SyncResult(
                deviceId = connection.deviceId,
                itemsSynced = itemsSynced,
                duration = duration
            )
            
            Log.info { "[SyncRepository] ========== SYNC COMPLETED ==========" }
            Log.info { "[SyncRepository] Items synced: $itemsSynced" }
            Log.info { "[SyncRepository] Duration: ${duration}ms" }
            
            // Phase 10.4.3: Thread-safe status update
            concurrencyManager.withMutex {
                _syncStatus.value = SyncStatus.Completed(
                    deviceName = connection.deviceName,
                    syncedItems = itemsSynced,
                    duration = duration
                )
            }
            
            Result.success(syncResult)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error(e, "[SyncRepository] ========== SYNC FAILED ==========")
            Log.error(e, "[SyncRepository] ERROR: ${e.message}")
            
            // Phase 10.4.3: Thread-safe status update
            concurrencyManager.withMutex {
                _syncStatus.value = SyncStatus.Failed(
                    connection.deviceName,
                    SyncError.TransferFailed(e.message ?: "Unknown error")
                )
            }
            Result.failure(e)
        }
    }
    
    // Totals can change even when neither peer has chapter updates to send.
    private suspend fun mergeReadingTotals(manifest: SyncManifest) {
        val stats = manifest.readingStats ?: return
        if (syncPreferences.syncReadingProgress().get()) localDataSource.mergeReadingStats(stats)
    }

    // ========== Status Operations ==========
    
    override fun observeSyncStatus(): Flow<SyncStatus> {
        return _syncStatus.asStateFlow()
    }
    
    override suspend fun cancelSync(): Result<Unit> {
        // Phase 10.4.3: Thread-safe cancellation
        concurrencyManager.withMutex {
            isCancelled = true
            _syncStatus.value = SyncStatus.Idle
        }
        return Result.success(Unit)
    }
    
    // ========== Local Data Operations ==========
    
    override suspend fun getBooksToSync(): Result<List<BookSyncData>> {
        // Phase 10.4.1: Use IO dispatcher for database operations
        return withContext(ireader.domain.utils.extensions.ioDispatcher) {
            try {
                val books = localDataSource.getBooks()
                Result.success(books)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    override suspend fun getChaptersToSync(): Result<List<ChapterSyncData>> {
        // Phase 10.4.1: Use IO dispatcher for database operations
        return withContext(ireader.domain.utils.extensions.ioDispatcher) {
            try {
                val chapters = localDataSource.getChapters()
                Result.success(chapters)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    override suspend fun getHistoryToSync(): Result<List<HistorySyncData>> {
        // Phase 10.4.1: Use IO dispatcher for database operations
        return withContext(ireader.domain.utils.extensions.ioDispatcher) {
            try {
                val history = localDataSource.getHistory()
                Result.success(history)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    override suspend fun applySync(data: SyncData): Result<Unit> {
        return try {
            Log.debug { "[SyncRepository] Applying sync data: ${data.books.size} books, ${data.chapters.size} chapters, ${data.history.size} history" }
            
            var booksApplied = false
            
            // Apply books first
            if (data.books.isNotEmpty()) {
                try {
                    localDataSource.applyBooks(data.books)
                    booksApplied = true
                    Log.debug { "[SyncRepository] ✓ Books applied successfully" }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.error(e, "[SyncRepository] ERROR applying books: ${e.message}")
                    throw e
                }
            }
            
            // Apply chapters second (after books exist)
            if (data.chapters.isNotEmpty()) {
                try {
                    localDataSource.applyChapters(data.chapters)
                    Log.debug { "[SyncRepository] ✓ Chapters applied successfully" }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.error(e, "[SyncRepository] ERROR applying chapters: ${e.message}")
                    throw e
                }
            }
            
            // Apply history last (after chapters exist)
            if (data.history.isNotEmpty() && syncPreferences.syncReadingProgress().get()) {
                try {
                    localDataSource.applyHistory(data.history)
                    Log.debug { "[SyncRepository] ✓ History applied successfully" }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.error(e, "[SyncRepository] ERROR applying history: ${e.message}")
                    throw e
                }
            }
            
            // Notify LibraryController to refresh if books were added/updated
            if (booksApplied) {
                libraryController?.dispatch(ireader.domain.services.library.LibraryCommand.RefreshLibrary)
                Log.debug { "[SyncRepository] ✓ LibraryController notified to refresh" }
            }
            
            Log.info { "[SyncRepository] ✓ All sync data applied successfully" }
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error(e, "[SyncRepository] ERROR in applySync: ${e.message}")
            Result.failure(e)
        }
    }
    
    // ========== Metadata Operations ==========
    
    override suspend fun getLastSyncTime(deviceId: String): Result<Long?> {
        // Phase 10.4.1: Use IO dispatcher for database operations
        return withContext(ireader.domain.utils.extensions.ioDispatcher) {
            try {
                val metadata = localDataSource.getSyncMetadata(deviceId)
                Result.success(metadata?.lastSyncTime)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    override suspend fun updateLastSyncTime(deviceId: String, timestamp: Long): Result<Unit> {
        // Phase 10.4.1: Use IO dispatcher for database operations
        return withContext(ireader.domain.utils.extensions.ioDispatcher) {
            try {
                val existingMetadata = localDataSource.getSyncMetadata(deviceId)
                
                val metadata = if (existingMetadata != null) {
                    existingMetadata.copy(
                        lastSyncTime = timestamp,
                        updatedAt = ireader.core.util.currentTimeMillis()
                    )
                } else {
                    ireader.data.sync.datasource.SyncMetadataEntity(
                        deviceId = deviceId,
                        deviceName = "Unknown Device",
                        deviceType = "UNKNOWN",
                        lastSyncTime = timestamp,
                        createdAt = ireader.core.util.currentTimeMillis(),
                        updatedAt = ireader.core.util.currentTimeMillis()
                    )
                }
                
                localDataSource.upsertSyncMetadata(metadata)
                Result.success(Unit)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    // ========== Private Helper Methods ==========
    
    private suspend fun buildLocalManifest(): SyncManifest {
        val items = mutableListOf<SyncManifestItem>()
        val syncBooks = syncPreferences.syncLibrary().get()
        val syncProgress = syncPreferences.syncReadingProgress().get()
        val syncChapters = syncPreferences.syncDownloadedChapters().get()
        
        // Add books to manifest if library sync is enabled
        if (syncBooks) {
            val books = localDataSource.getBooks()
            books.forEach { book ->
                items.add(
                    SyncManifestItem(
                        itemId = book.globalId,
                        itemType = SyncItemType.BOOK,
                        hash = calculateItemHash(book),
                        lastModified = book.updatedAt
                    )
                )
            }
        }
        
        // Add chapters to manifest
        val chapters = localDataSource.getChapters(includeDownloadedContent = syncChapters)
        chapters.forEach { chapter ->
            items.add(
                SyncManifestItem(
                    itemId = chapter.globalId,
                    itemType = SyncItemType.CHAPTER,
                    hash = calculateItemHash(chapter),
                    lastModified = chapter.dateFetch
                )
            )
        }
        
        // Add history to manifest if reading progress sync is enabled
        if (syncProgress) {
            val history = localDataSource.getHistory()
            history.forEach { hist ->
                items.add(
                    SyncManifestItem(
                        itemId = hist.chapterGlobalId,
                        itemType = SyncItemType.HISTORY,
                        hash = calculateItemHash(hist),
                        lastModified = hist.lastRead
                    )
                )
            }
        }
        
        val currentInfo = getCurrentDeviceInfo()
        return SyncManifest(
            deviceId = currentInfo.deviceId,
            timestamp = ireader.core.util.currentTimeMillis(),
            items = items,
            readingStats = if (syncProgress) localDataSource.mergeReadingStats(null) else null
        )
    }
    
    private fun calculateItemsToSend(
        localManifest: SyncManifest,
        remoteManifest: SyncManifest
    ): List<SyncManifestItem> {
        val remoteItemsById = remoteManifest.items.associateBy { it.itemType to it.itemId }
        
        return localManifest.items.filter { localItem ->
            val remoteItem = remoteItemsById[localItem.itemType to localItem.itemId]
            if (remoteItem == null) {
                !localItem.isDeleted
            } else if (remoteItem.isDeleted) {
                val remoteDeletedAt = remoteItem.deletedAt ?: remoteItem.lastModified
                localItem.lastModified > remoteDeletedAt
            } else {
                remoteItem.hash != localItem.hash && localItem.lastModified > remoteItem.lastModified
            }
        }
    }
    
    private fun calculateItemsToReceive(
        localManifest: SyncManifest,
        remoteManifest: SyncManifest
    ): List<SyncManifestItem> {
        val localItemsById = localManifest.items.associateBy { it.itemType to it.itemId }
        
        return remoteManifest.items.filter { remoteItem ->
            val localItem = localItemsById[remoteItem.itemType to remoteItem.itemId]
            if (localItem == null) {
                !remoteItem.isDeleted
            } else if (localItem.isDeleted) {
                val localDeletedAt = localItem.deletedAt ?: localItem.lastModified
                remoteItem.lastModified > localDeletedAt
            } else {
                localItem.hash != remoteItem.hash && remoteItem.lastModified > localItem.lastModified
            }
        }
    }
    
    private suspend fun buildSyncData(items: List<SyncManifestItem>): SyncData {
        val books = mutableListOf<BookSyncData>()
        val chapters = mutableListOf<ChapterSyncData>()
        val history = mutableListOf<HistorySyncData>()
        val syncChapters = syncPreferences.syncDownloadedChapters().get()
        
        // Get all local data
        val allBooks = localDataSource.getBooks()
        val allChapters = localDataSource.getChapters(includeDownloadedContent = syncChapters)
        val allHistory = if (syncPreferences.syncReadingProgress().get()) localDataSource.getHistory() else emptyList()
        
        Log.debug { "[SyncRepository] buildSyncData: Total local data: ${allBooks.size} books, ${allChapters.size} chapters, ${allHistory.size} history" }
        
        // Filter based on items to send
        // Chapters and their reading history share the same URL but transfer independently.
        val itemIds = items.map { it.itemType to it.itemId }.toSet()
        Log.debug { "[SyncRepository] buildSyncData: Items to send: ${itemIds.size} items" }
        
        // Add chapters that match the items list
        val selectedChapters = allChapters.filter { chapter ->
            (SyncItemType.CHAPTER to chapter.globalId) in itemIds
        }
        chapters.addAll(selectedChapters)
        Log.debug { "[SyncRepository] buildSyncData: Selected ${selectedChapters.size} chapters" }
        
        // Collect parent book IDs from selected chapters
        val parentBookIds = selectedChapters.map { it.bookGlobalId }.toSet()
        Log.debug { "[SyncRepository] buildSyncData: Found ${parentBookIds.size} unique parent books for chapters" }
        
        // Add books that match the items list OR are parents of selected chapters
        val selectedBooks = allBooks.filter { book ->
            val isInManifest = (SyncItemType.BOOK to book.globalId) in itemIds
            val isParentOfChapter = parentBookIds.contains(book.globalId)
            isInManifest || isParentOfChapter
        }
        books.addAll(selectedBooks)
        
        Log.info { "[SyncRepository] buildSyncData: Including ${books.size} books" }
        
        // Log first few books for debugging
        books.take(3).forEach { book ->
            Log.debug { "[SyncRepository]   Book: ${book.title} (${book.globalId})" }
        }
        
        // Add history that matches the items list
        history.addAll(
            allHistory.filter { hist ->
                (SyncItemType.HISTORY to hist.chapterGlobalId) in itemIds
            }
        )
        
        Log.info { "[SyncRepository] buildSyncData: Final counts - ${books.size} books, ${chapters.size} chapters, ${history.size} history" }
        
        val currentInfo = getCurrentDeviceInfo()
        return SyncData(
            books = books,
            chapters = chapters,
            history = history,
            metadata = SyncMetadata(
                deviceId = currentInfo.deviceId,
                timestamp = ireader.core.util.currentTimeMillis(),
                version = 1,
                checksum = calculateChecksum(books, chapters, history)
            )
        )
    }
    
    private fun calculateChecksum(
        books: List<BookSyncData>,
        chapters: List<ChapterSyncData>,
        history: List<HistorySyncData>
    ): String {
        // Simple checksum calculation
        // In real implementation, would use SHA-256
        val content = "${books.size}-${chapters.size}-${history.size}"
        return content.hashCode().toString()
    }
    
    private fun calculateItemHash(book: BookSyncData): String {
        return "${book.globalId}-${book.updatedAt}".hashCode().toString()
    }
    
    private fun calculateItemHash(chapter: ChapterSyncData): String {
        return "${chapter.globalId}-${chapter.dateFetch}".hashCode().toString()
    }
    
    private fun calculateItemHash(history: HistorySyncData): String {
        return "${history.chapterGlobalId}-${history.lastRead}".hashCode().toString()
    }
}
