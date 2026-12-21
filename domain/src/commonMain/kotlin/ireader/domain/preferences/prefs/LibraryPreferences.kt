package ireader.domain.preferences.prefs

import ireader.core.prefs.Preference
import ireader.core.prefs.PreferenceStore
import ireader.domain.models.entities.Category
import ireader.domain.models.library.LibraryFilter
import ireader.domain.models.library.LibrarySort
import ireader.domain.models.library.deserialize
import ireader.domain.models.library.deserializeList
import ireader.domain.models.library.serialize
import ireader.domain.models.updates.LibraryUpdateErrorRecord
import kotlinx.serialization.builtins.ListSerializer

class LibraryPreferences(private val preferenceStore: PreferenceStore) {

    fun sorting(): Preference<LibrarySort> {
        return preferenceStore.getObject(
            key = "sorting",
            defaultValue = LibrarySort.default,
            serializer = { it.serialize() },
            deserializer = { LibrarySort.deserialize(it) }
        )
    }

    fun filters(includeAll: Boolean = false): Preference<List<LibraryFilter>> {
        return preferenceStore.getObject(
            key = "filters",
            defaultValue = LibraryFilter.getDefault(includeAll),
            serializer = { it.serialize() },
            deserializer = { LibraryFilter.deserializeList(it, includeAll) }
        )
    }

    fun lastUsedCategory(): Preference<Long> {
        return preferenceStore.getLong("last_used_category", Category.ALL_ID)
    }

    fun defaultCategory(): Preference<Long> {
        return preferenceStore.getLong("default_category", Category.UNCATEGORIZED_ID)
    }

    fun categoryFlags(): Preference<Long> {
        return preferenceStore.getLong("category_flags", 0b0011L)
    }

    fun perCategorySettings(): Preference<Boolean> {
        return preferenceStore.getBoolean("per_category_settings", false)
    }

    fun goToLastChapterBadges(): Preference<Boolean> {
        return preferenceStore.getBoolean("last_chapter_badges", true)
    }

    fun downloadBadges(): Preference<Boolean> {
        return preferenceStore.getBoolean("download_badges", true)
    }

    fun unreadBadges(): Preference<Boolean> {
        return preferenceStore.getBoolean("unread_badges", true)
    }

    fun showCategoryTabs(): Preference<Boolean> {
        return preferenceStore.getBoolean("category_tabs", true)
    }

    fun showAllCategory(): Preference<Boolean> {
        return preferenceStore.getBoolean("show_all_category", true)
    }

    /** When enabled, the "All" tab only shows books that are not in any category. */
    fun hideCategorizedFromAll(): Preference<Boolean> {
        return preferenceStore.getBoolean("hide_categorized_from_all", false)
    }

    fun showCountInCategory(): Preference<Boolean> {
        return preferenceStore.getBoolean("show_count_in_category", true)
    }

    // An absent setting follows the current device. Existing explicit counts keep their original keys.
    fun columnsInPortrait() = preferenceStore.getInt("columns_portrait", AUTO_COLUMNS)
    fun columnsInLandscape() = preferenceStore.getInt("columns_landscape", AUTO_COLUMNS)
    fun columnsInPortraitCompact() = preferenceStore.getInt("columns_portrait_compact", AUTO_COLUMNS)

    fun gridColumns(landscape: Boolean, compact: Boolean = false): Preference<Int> = when {
        landscape -> columnsInLandscape()
        compact -> columnsInPortraitCompact().takeIf { it.isSet() } ?: columnsInPortrait()
        else -> columnsInPortrait()
    }

    // Badge preferences
    fun showDownloadedChaptersBadge(): Preference<Boolean> {
        return preferenceStore.getBoolean("show_downloaded_chapters_badge", true)
    }

    fun showUnreadChaptersBadge(): Preference<Boolean> {
        return preferenceStore.getBoolean("show_unread_chapters_badge", unreadBadges().get())
    }

    fun showLocalMangaBadge(): Preference<Boolean> {
        return preferenceStore.getBoolean("show_local_manga_badge", false)
    }

    fun showLanguageBadge(): Preference<Boolean> {
        return preferenceStore.getBoolean("show_language_badge", false)
    }

    fun showEmptyCategories(): Preference<Boolean> {
        return preferenceStore.getBoolean("show_empty_categories", true)
    }

    fun showSmartCategories(): Preference<Boolean> {
        return preferenceStore.getBoolean("show_smart_categories", false)
    }

    fun showArchivedBooks(): Preference<Boolean> {
        return preferenceStore.getBoolean("show_archived_books", false)
    }

    fun showResumeReadingCard(): Preference<Boolean> {
        return preferenceStore.getBoolean("show_resume_reading_card", false)
    }

    fun libraryUpdateErrors(): Preference<List<LibraryUpdateErrorRecord>> {
        return preferenceStore.getJsonObject(
            "library_update_errors",
            emptyList(),
            ListSerializer(LibraryUpdateErrorRecord.serializer())
        )
    }

    fun libraryUpdateNotifications(): Preference<Boolean> {
        return preferenceStore.getBoolean("library_update_notifications", true)
    }

    companion object {
        const val AUTO_COLUMNS = 0

        fun resolveColumns(saved: Int, largeScreen: Boolean): Int = when {
            saved > 0 -> saved
            largeScreen -> AUTO_COLUMNS
            else -> 2
        }
    }
}
