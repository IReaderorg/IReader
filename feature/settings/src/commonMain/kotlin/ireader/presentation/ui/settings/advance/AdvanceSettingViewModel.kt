package ireader.presentation.ui.settings.advance


import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import ireader.domain.data.repository.BookRepository
import ireader.domain.data.repository.ThemeRepository
import ireader.domain.models.entities.Category
import ireader.domain.preferences.models.getDefaultFont
import ireader.domain.preferences.prefs.AppPreferences
import ireader.domain.preferences.prefs.PlatformUiPreferences
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.storage.CacheManager
import ireader.domain.storage.StorageManager
import ireader.domain.usecases.category.CategoryUseCases
import ireader.domain.usecases.database.RepairDatabaseUseCase
import ireader.domain.usecases.epub.ImportEpub
import ireader.domain.usecases.pdf.ImportPdf
import ireader.domain.usecases.files.GetSimpleStorage
import ireader.domain.usecases.preferences.reader_preferences.ReaderPrefUseCases
import ireader.domain.utils.extensions.launchIO
import ireader.i18n.UiText
import ireader.i18n.resources.Res
import ireader.i18n.resources.success
import ireader.presentation.ui.core.viewmodel.BaseViewModel
import ireader.presentation.ui.settings.reader.SettingState
import kotlinx.coroutines.launch


class AdvanceSettingViewModel(
    val deleteUseCase: ireader.domain.usecases.local.DeleteUseCase,
    private val prefUseCases: ReaderPrefUseCases,
    val getSimpleStorage: GetSimpleStorage,
    val storageManager: StorageManager,
    val cacheManager: CacheManager,
    val importEpub: ImportEpub,
    val importPdf: ImportPdf,
    private val readerPreferences: ReaderPreferences,
    private val androidReaderPreferences: PlatformUiPreferences,
    private val themeRepository: ThemeRepository,
    // NEW: Clean architecture use cases
    private val categoryUseCases: CategoryUseCases,
    private val appPreferences: AppPreferences,
    private val repairDatabaseUseCase: RepairDatabaseUseCase,
    private val bookRepository: BookRepository,
    // Platform services - Clean architecture
    private val fileSystemService: ireader.domain.services.platform.FileSystemService,
    ) : BaseViewModel() {

    private val _state = mutableStateOf(SettingState())
    val state: State<SettingState> = _state

    fun deleteAllDatabase() {
        scope.launchIO {
            deleteUseCase.deleteAllBook()
            deleteUseCase.deleteAllChapters()
        }
    }

    fun deleteAllChapters() {
        scope.launchIO {
            deleteUseCase.deleteAllChapters()
        }
    }

    fun deleteDefaultSettings() {
        scope.launchIO {
            androidReaderPreferences.font().set(getDefaultFont())

            prefUseCases.fontHeightUseCase.save(25)
            prefUseCases.fontSizeStateUseCase.save(18)
            prefUseCases.paragraphDistanceUseCase.save(2)
            appPreferences.orientation().set(AppPreferences.PreferenceKeys.Orientation.Unspecified.ordinal)
            prefUseCases.paragraphIndentUseCase.save(8)
            prefUseCases.scrollModeUseCase.save(true)
            prefUseCases.scrollIndicatorUseCase.savePadding(0)
            readerPreferences.textWeight().set(400)
        }
    }
    
    /**
     * Repairs database issues by recreating views and validating structure
     */
    fun repairDatabase() {
        scope.launchIO {
            try {
                repairDatabaseUseCase.execute()
                showSnackBar(UiText.MStringResource(Res.string.success))
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                showSnackBar(UiText.DynamicString("Database repair failed: ${e.message ?: "Unknown error"}"))
            }
        }
    }

    /**
     * Reset categories to default base categories
     * Uses the new use case layer for proper cleanup and recreation
     */
    fun resetCategories() {
        scope.launch {
            try {
                // Get all existing categories
                val existingCategories = categoryUseCases.getCategories()
                
                // Delete all non-system categories
                existingCategories.forEach { category ->
                    if (!category.isSystemCategory) {
                        categoryUseCases.deleteCategory(category.id, moveToDefaultCategory = true)
                    }
                }
                
                // Recreate base categories
                Category.baseCategories.forEach { baseCategory ->
                    val result = categoryUseCases.createCategory(baseCategory.name)
                    result.onFailure { error ->
                        // Category might already exist, that's okay
                        if (error.message?.contains("already exists") != true) {
                            throw error
                        }
                    }
                }
                
                showSnackBar(UiText.MStringResource(Res.string.success))
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                showSnackBar(UiText.DynamicString("Failed to reset categories: ${e.message ?: "Unknown error"}"))
            }
        }
    }

    fun resetThemes() {
        scope.launchIO {
            themeRepository.deleteAll()
            showSnackBar(UiText.MStringResource(Res.string.success))
        }
    }

    /**
     * Repairs the book category assignments by ensuring all books have the default category
     */
    fun repairBookCategories() {
        scope.launchIO {
            try {
                bookRepository.repairCategoryAssignments()
                showSnackBar(UiText.MStringResource(Res.string.success))
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                showSnackBar(UiText.DynamicString("Failed to repair categories: ${e.message ?: "Unknown error"}"))
            }
        }
    }
    
    /**
     * Gets the cover cache size formatted as a human-readable string
     * 
     * @return Formatted cache size (e.g., "150.2 MB", "1.5 GB")
     */
    fun getCoverCacheSize(): String {
        return try {
            cacheManager.getCacheSize()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            "Error calculating size"
        }
    }
    
    /**
     * Clear image cache using the cache manager
     */
    fun clearImageCache() {
        cacheManager.clearImageCache()
    }
    
    /**
     * Check storage permissions
     */
    fun checkStoragePermission(): Boolean {
        return storageManager.hasStoragePermission()
    }
    
    /**
     * Pick export directory using platform service
     * Used for exporting data to a user-selected location
     */
    fun pickExportDirectory(onDirectorySelected: (ireader.domain.models.common.Uri) -> Unit) {
        scope.launch {
            when (val result = fileSystemService.pickDirectory(
                title = "Select Export Directory"
            )) {
                is ireader.domain.services.common.ServiceResult.Success -> {
                    onDirectorySelected(result.data)
                    showSnackBar(UiText.DynamicString("Export directory selected"))
                }
                is ireader.domain.services.common.ServiceResult.Error -> {
                    showSnackBar(UiText.DynamicString("Directory selection cancelled"))
                }
                else -> {}
            }
        }
    }
}
