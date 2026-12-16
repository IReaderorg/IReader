package ireader.presentation.ui.book.viewmodel

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ireader.core.log.Log
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.CatalogInstalled
import ireader.domain.models.entities.CatalogLocal
import ireader.domain.models.entities.SourceComparison
import ireader.domain.models.entities.isObsolete
import ireader.domain.models.migration.MigrationFlags
import ireader.domain.usecases.source.MigrateToSourceUseCase
import ireader.i18n.UiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Delegate encapsulating source comparison, migration source loading, and migration progress
 * for [BookDetailViewModel].
 */
@Stable
class BookDetailSourceSwitchingDelegate(
    private val scope: CoroutineScope,
    private val bookProvider: () -> Book?,
    private val catalogsProvider: () -> List<CatalogLocal>,
    private val catalogLookup: (Long) -> CatalogLocal?,
    private val checkSourceAvailabilityAction: suspend (Long) -> Result<SourceComparison?>,
    private val migrateToSourceAction: (Long, Long, MigrationFlags) -> Flow<MigrateToSourceUseCase.MigrationProgress>,
    private val onCheckPaginationSupport: () -> Unit,
    private val onSnackBar: suspend (UiText) -> Unit,
) {
    val sourceSwitchingState = SourceSwitchingState()
    var showMigrationDialog by mutableStateOf(false)
    var availableMigrationSources by mutableStateOf<List<CatalogLocal>>(emptyList())

    fun checkSourceAvailability(bookId: Long) {
        scope.launch {
            try {
                val result = checkSourceAvailabilityAction(bookId)
                result.onSuccess { comparison ->
                    val betterSourceId = comparison?.betterSourceId
                    if (comparison != null && betterSourceId != null) {
                        sourceSwitchingState.sourceComparison = comparison
                        sourceSwitchingState.betterSourceName = catalogLookup(betterSourceId)?.name
                        sourceSwitchingState.showBanner = true
                    }
                }
                onCheckPaginationSupport()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error { "Error checking source availability: ${e.message}" }
            }
        }
    }

    fun loadMigrationSources() {
        scope.launch {
            try {
                val currentSourceId = bookProvider()?.sourceId
                availableMigrationSources = catalogsProvider().filter { catalog ->
                    val isNotCurrentSource = catalog.sourceId != currentSourceId
                    val hasSource = catalog.source != null
                    val isEnabled = when (catalog) {
                        is CatalogInstalled -> !catalog.isObsolete
                        else -> true
                    }
                    isNotCurrentSource && hasSource && isEnabled
                }
                showMigrationDialog = true

                if (availableMigrationSources.isEmpty()) {
                    onSnackBar(UiText.DynamicString("No alternative sources available"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("Error loading migration sources", e)
                onSnackBar(UiText.DynamicString("Failed to load sources: ${e.message}"))
            }
        }
    }

    fun startMigration(
        targetSourceId: Long,
        flags: MigrationFlags = MigrationFlags(),
    ) {
        val currentBook = bookProvider() ?: return
        val targetSourceName = catalogLookup(targetSourceId)?.name

        showMigrationDialog = false
        sourceSwitchingState.showMigrationDialog = true
        sourceSwitchingState.lastMigrationSourceId = targetSourceId
        sourceSwitchingState.lastMigrationFlags = flags

        scope.launch {
            try {
                migrateToSourceAction(currentBook.id, targetSourceId, flags).collect { progress ->
                    sourceSwitchingState.migrationProgress = progress
                    if (progress.isComplete && progress.error == null) {
                        delay(1500)
                        sourceSwitchingState.showMigrationDialog = false
                        sourceSwitchingState.resetAll()
                        onSnackBar(UiText.DynamicString("Successfully migrated to ${targetSourceName ?: "new source"}"))
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.error("Migration error", e)
                sourceSwitchingState.migrationProgress = MigrateToSourceUseCase.MigrationProgress(
                    currentStep = "Migration failed",
                    progress = 0f,
                    isComplete = true,
                    error = e.message ?: "Unknown error",
                    errorType = MigrateToSourceUseCase.MigrationErrorType.UNKNOWN_ERROR,
                    canRetry = true,
                )
            }
        }
    }

    fun retryMigration() {
        val sourceId = sourceSwitchingState.lastMigrationSourceId ?: return
        val flags = sourceSwitchingState.lastMigrationFlags ?: MigrationFlags()
        startMigration(sourceId, flags)
    }

    fun migrateToSource() {
        val comparison = sourceSwitchingState.sourceComparison ?: return
        val betterSourceId = comparison.betterSourceId ?: return

        sourceSwitchingState.showBanner = false
        startMigration(betterSourceId)
    }

    fun dismissSourceSwitchingBanner() {
        sourceSwitchingState.showBanner = false
    }
}
