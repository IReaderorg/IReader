@file:Suppress("PackageNaming")
package ireader.domain.services.library_update_service

import ireader.core.prefs.Preference
import ireader.domain.models.updates.LibraryUpdateErrorRecord
import ireader.domain.preferences.prefs.LibraryPreferences

class LibraryUpdateErrorStore(
    private val libraryPreferences: LibraryPreferences,
) {
    fun errors(): Preference<List<LibraryUpdateErrorRecord>> = libraryPreferences.libraryUpdateErrors()

    fun getAll(): List<LibraryUpdateErrorRecord> = errors().get()

    fun clearAll() {
        errors().set(emptyList())
    }

    fun remove(bookIds: List<Long>) {
        if (bookIds.isEmpty()) return
        val current = errors().get()
        errors().set(current.filterNot { it.bookId in bookIds.toSet() })
    }

    fun replaceAll(records: List<LibraryUpdateErrorRecord>) {
        errors().set(records.sortedByDescending { it.timestamp })
    }

    fun recordError(record: LibraryUpdateErrorRecord) {
        val current = errors().get().filterNot { it.bookId == record.bookId }
        errors().set((listOf(record) + current).sortedByDescending { it.timestamp })
    }
}
