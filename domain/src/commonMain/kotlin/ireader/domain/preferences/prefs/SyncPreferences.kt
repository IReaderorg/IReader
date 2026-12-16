package ireader.domain.preferences.prefs

import ireader.core.prefs.Preference
import ireader.core.prefs.PreferenceStore
import ireader.domain.models.sync.SyncProviderType
import ireader.domain.models.sync.SyncReaderSettings

/**
 * Unified preferences for all sync features (Google Drive, Supabase, Local Wi-Fi).
 */
class SyncPreferences(private val preferenceStore: PreferenceStore) {
    
    companion object {
        const val SELECTED_PROVIDER = "unified_sync_selected_provider"
        const val AUTO_SYNC_ON_LAUNCH = "unified_sync_auto_on_launch"
        const val AUTO_SYNC_ON_CHAPTER_FINISH = "unified_sync_auto_on_chapter_finish"
        const val SYNC_ON_WIFI_ONLY = "unified_sync_on_wifi_only"
        const val LAST_SYNC_TIMESTAMP = "unified_sync_last_timestamp"
        const val SYNC_ACT_AS_SERVER = "sync_act_as_server"
        const val SYNC_DEVICE_NAME = "sync_custom_device_name"
        const val SYNC_DEVICE_TYPE = "sync_custom_device_type"
        const val SYNC_SAVED_DEVICES = "sync_saved_devices_json"
        const val SYNC_TRANSFER_LIBRARY = "sync_transfer_library"
        const val SYNC_TRANSFER_PROGRESS = "sync_transfer_progress"
        const val SYNC_TRANSFER_DOWNLOADED_CHAPTERS = "sync_transfer_downloaded_chapters"
        const val SYNC_TRANSFER_SETTINGS = "sync_transfer_settings"

        // Granular Sync Content Options (Optional for self-hosted instances)
        const val SYNC_BOOKS_ENABLED = "sync_books_enabled"
        const val SYNC_CHAPTERS_ENABLED = "sync_chapters_enabled"
        const val SYNC_CHAPTER_CONTENT_ENABLED = "sync_chapter_content_enabled"
        const val SYNC_PROGRESS_ENABLED = "sync_progress_enabled"
        const val SYNC_HISTORY_ENABLED = "sync_history_enabled"

        // Custom Cloud / WebDAV / Nextcloud / TrueNAS
        const val CUSTOM_CLOUD_URL = "custom_cloud_url"
        const val CUSTOM_CLOUD_USERNAME = "custom_cloud_username"
        const val CUSTOM_CLOUD_PASSWORD = "custom_cloud_password"
        const val CUSTOM_CLOUD_SERVER_TYPE = "custom_cloud_server_type"
        const val CUSTOM_CLOUD_PATH = "custom_cloud_path"
    }

    /**
     * Active sync provider
     */
    fun selectedProvider(): Preference<String> {
        return preferenceStore.getString(SELECTED_PROVIDER, SyncProviderType.NONE.name)
    }

    fun getSelectedProviderType(): SyncProviderType {
        return try {
            SyncProviderType.valueOf(selectedProvider().get())
        } catch (_: Exception) {
            SyncProviderType.NONE
        }
    }

    fun setSelectedProviderType(type: SyncProviderType) {
        selectedProvider().set(type.name)
    }

    /**
     * Whether to automatically sync when the app starts
     */
    fun autoSyncOnLaunch(): Preference<Boolean> {
        return preferenceStore.getBoolean(AUTO_SYNC_ON_LAUNCH, false)
    }

    /**
     * Whether to automatically sync reading progress when finishing a chapter
     */
    fun autoSyncOnChapterFinish(): Preference<Boolean> {
        return preferenceStore.getBoolean(AUTO_SYNC_ON_CHAPTER_FINISH, false)
    }

    /**
     * Whether to sync only when connected to Wi-Fi
     */
    fun syncOnWifiOnly(): Preference<Boolean> {
        return preferenceStore.getBoolean(SYNC_ON_WIFI_ONLY, false)
    }

    /**
     * Timestamp of last successful synchronization
     */
    fun lastSyncTimestamp(): Preference<Long> {
        return preferenceStore.getLong(LAST_SYNC_TIMESTAMP, 0L)
    }

    /**
     * Manual server/client role selection for Local Wi-Fi sync.
     */
    fun actAsServer(): Preference<String> {
        return preferenceStore.getString(SYNC_ACT_AS_SERVER, "server")
    }
    
    fun isServer(): Boolean {
        return actAsServer().get() == "server"
    }

    // ========== Device Identity & Quick Share ==========

    /**
     * Custom name for this device broadcasted during Wi-Fi discovery.
     */
    fun deviceName(): Preference<String> {
        return preferenceStore.getString(SYNC_DEVICE_NAME, "")
    }

    /**
     * Custom device type override (e.g. PHONE, TABLET, DESKTOP, TV).
     */
    fun deviceType(): Preference<String> {
        return preferenceStore.getString(SYNC_DEVICE_TYPE, "")
    }

    /**
     * Serialized list of saved / trusted devices for fast reconnection ("Your Devices").
     */
    fun savedDevicesJson(): Preference<String> {
        return preferenceStore.getString(SYNC_SAVED_DEVICES, "[]")
    }

    /**
     * Whether to transfer library books and categories.
     */
    fun syncLibrary(): Preference<Boolean> {
        return preferenceStore.getBoolean(SYNC_TRANSFER_LIBRARY, true)
    }

    /**
     * Whether to transfer reading history, chapter progress, totals and streaks.
     */
    fun syncReadingProgress(): Preference<Boolean> {
        return preferenceStore.getBoolean(SYNC_TRANSFER_PROGRESS, true)
    }

    /**
     * Whether to transfer full offline downloaded chapter content.
     */
    fun syncDownloadedChapters(): Preference<Boolean> {
        return preferenceStore.getBoolean(SYNC_TRANSFER_DOWNLOADED_CHAPTERS, false)
    }

    /**
     * Whether to transfer reader and application settings.
     */
    fun syncSettings(): Preference<Boolean> {
        return preferenceStore.getBoolean(SYNC_TRANSFER_SETTINGS, false)
    }

    fun syncReaderSettingsEnabled() = preferenceStore.getBoolean("sync_reader_settings_enabled", false)

    fun syncTrackingEnabled() = preferenceStore.getBoolean("sync_tracking_enabled", false)

    internal fun readerSettings(): SyncReaderSettings = with(ReaderPreferences(preferenceStore)) {
        SyncReaderSettings(
            fontSize().get(), lineHeight().get(), paragraphDistance().get(),
            paragraphIndent().get(), immersiveMode().get()
        )
    }

    private fun readerBaseline() =
        preferenceStore.getString("sync_last_reader_settings_${getSelectedProviderType().name}", "")

    internal fun mergeReaderSettings(local: SyncReaderSettings, remote: SyncReaderSettings?): SyncReaderSettings {
        if (remote == null) return local
        val saved = readerBaseline().get()
        if (saved.isEmpty()) return remote
        val previous = json.decodeFromString<SyncReaderSettings>(saved)
        return SyncReaderSettings(
            if (local.fontSize != previous.fontSize) local.fontSize else remote.fontSize,
            if (local.lineHeight != previous.lineHeight) local.lineHeight else remote.lineHeight,
            if (local.paragraphDistance != previous.paragraphDistance) local.paragraphDistance else remote.paragraphDistance,
            if (local.paragraphIndent != previous.paragraphIndent) local.paragraphIndent else remote.paragraphIndent,
            if (local.immersiveMode != previous.immersiveMode) local.immersiveMode else remote.immersiveMode
        )
    }

    internal fun applyReaderSettings(settings: SyncReaderSettings) {
        with(ReaderPreferences(preferenceStore)) {
            fontSize().set(settings.fontSize)
            lineHeight().set(settings.lineHeight)
            paragraphDistance().set(settings.paragraphDistance)
            paragraphIndent().set(settings.paragraphIndent)
            immersiveMode().set(settings.immersiveMode)
        }
        readerBaseline().set(json.encodeToString(settings))
    }

    private val json = kotlinx.serialization.json.Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun getSavedDevices(): List<ireader.domain.models.sync.SavedDevice> {
        val jsonStr = savedDevicesJson().get()
        if (jsonStr.isBlank() || jsonStr == "[]") return emptyList()
        return try {
            json.decodeFromString(jsonStr)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveDevice(device: ireader.domain.models.sync.SavedDevice) {
        val current = getSavedDevices().toMutableList()
        val index = current.indexOfFirst { it.deviceId == device.deviceId }
        if (index >= 0) {
            current[index] = device
        } else {
            current.add(0, device)
        }
        val newJson = json.encodeToString(current)
        savedDevicesJson().set(newJson)
    }

    fun removeSavedDevice(deviceId: String) {
        val current = getSavedDevices().filterNot { it.deviceId == deviceId }
        val newJson = json.encodeToString(current)
        savedDevicesJson().set(newJson)
    }

    // ========== Granular Content Sync Preferences ==========

    /**
     * Whether to sync books (titles, covers, categories, status, favorite state).
     */
    fun syncBooksEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean(SYNC_BOOKS_ENABLED, true)
    }

    /**
     * Whether to sync chapters (metadata, numbers, read state, bookmarks, last read page).
     * Does NOT sync or transmit chapter text contents.
     */
    fun syncChaptersEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean(SYNC_CHAPTERS_ENABLED, true)
    }

    /**
     * Whether to sync full chapter text / body content for self-hosted backup.
     * Default: false (saves database storage quota and bandwidth; user must opt in).
     */
    fun syncChapterContentEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean(SYNC_CHAPTER_CONTENT_ENABLED, false)
    }

    /**
     * Whether to sync positions, history, cumulative reading totals and streaks.
     */
    fun syncProgressEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean(SYNC_PROGRESS_ENABLED, true)
    }

    /**
     * Whether to sync reading history timestamps.
     */
    fun syncHistoryEnabled(): Preference<Boolean> {
        return preferenceStore.getBoolean(SYNC_HISTORY_ENABLED, true)
    }

    // ========== Custom Cloud (Nextcloud / TrueNAS / WebDAV) Preferences ==========

    /**
     * WebDAV or Nextcloud server URL.
     * Example: https://cloud.example.com/remote.php/dav/files/myuser/ or https://truenas.local/webdav/
     */
    fun customCloudUrl(): Preference<String> {
        return preferenceStore.getString(CUSTOM_CLOUD_URL, "")
    }

    /**
     * Username for Custom Cloud / Nextcloud / TrueNAS authentication.
     */
    fun customCloudUsername(): Preference<String> {
        return preferenceStore.getString(CUSTOM_CLOUD_USERNAME, "")
    }

    /**
     * Password or App Password / Token for Custom Cloud authentication.
     */
    fun customCloudPassword(): Preference<String> {
        return preferenceStore.getString(CUSTOM_CLOUD_PASSWORD, "")
    }

    /**
     * Server type: "NEXTCLOUD", "TRUENAS", or "WEBDAV".
     */
    fun customCloudServerType(): Preference<String> {
        return preferenceStore.getString(CUSTOM_CLOUD_SERVER_TYPE, "NEXTCLOUD")
    }

    /**
     * Subdirectory path on the remote cloud for IReader manifests (default: "IReader").
     */
    fun customCloudPath(): Preference<String> {
        return preferenceStore.getString(CUSTOM_CLOUD_PATH, "IReader")
    }

    /**
     * Check if Custom Cloud has required credentials configured.
     */
    fun isCustomCloudConfigured(): Boolean {
        return customCloudUrl().get().trim().isNotBlank() &&
               customCloudUsername().get().trim().isNotBlank() &&
               customCloudPassword().get().trim().isNotBlank()
    }
}

