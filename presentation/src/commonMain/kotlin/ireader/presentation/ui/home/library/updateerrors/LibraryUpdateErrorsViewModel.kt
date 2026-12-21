@file:Suppress("PackageNaming")
package ireader.presentation.ui.home.library.updateerrors

import ireader.domain.services.library_update_service.LibraryUpdateErrorStore
import ireader.presentation.ui.core.viewmodel.BaseViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class LibraryUpdateErrorsViewModel(
    private val errorStore: LibraryUpdateErrorStore,
) : BaseViewModel() {
    val errors = errorStore.errors().changes()
        .stateIn(scope, SharingStarted.WhileSubscribed(5000), errorStore.getAll())

    fun clearAll() = errorStore.clearAll()
    fun remove(bookIds: List<Long>) = errorStore.remove(bookIds)
}
