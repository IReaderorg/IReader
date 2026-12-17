package ireader.domain.preferences

import ireader.domain.preferences.prefs.LibraryPreferences
import kotlin.test.Test
import kotlin.test.assertEquals

class BookGridPreferencesTest {
    @Test
    fun unreadBadgeHonorsLegacyChoiceUntilChangedInTheUnifiedControl() {
        val preferences = LibraryPreferences(FakePreferenceStore())
        preferences.unreadBadges().set(false)
        assertEquals(false, preferences.showUnreadChaptersBadge().get())
        preferences.showUnreadChaptersBadge().set(true)
        assertEquals(true, preferences.showUnreadChaptersBadge().get())
        preferences.unreadBadges().set(true)
        preferences.showUnreadChaptersBadge().set(false)
        assertEquals(false, preferences.showUnreadChaptersBadge().get())
    }

    @Test
    fun aFreshLibraryAndCatalogUseTheSameAutomaticColumnCount() {
        val preferences = LibraryPreferences(FakePreferenceStore())
        val settings = listOf(
            preferences.columnsInPortrait(),
            preferences.columnsInLandscape(),
            preferences.columnsInPortraitCompact(),
        )
        for (setting in settings) {
            assertEquals(0, setting.get(), "An unset ${setting.key()} should follow the device")
        }
    }

    @Test
    fun automaticColumnsFollowDeviceSizeWithoutReplacingManualPreferences() {
        val store = FakePreferenceStore()
        val preferences = LibraryPreferences(store)
        assertEquals(2, LibraryPreferences.resolveColumns(preferences.columnsInPortrait().get(), largeScreen = false))
        assertEquals(2, LibraryPreferences.resolveColumns(preferences.columnsInLandscape().get(), largeScreen = false))
        assertEquals(
            LibraryPreferences.AUTO_COLUMNS,
            LibraryPreferences.resolveColumns(preferences.columnsInLandscape().get(), largeScreen = true),
        )
        val compact = preferences.columnsInPortraitCompact().get()
        assertEquals(LibraryPreferences.AUTO_COLUMNS, LibraryPreferences.resolveColumns(compact, largeScreen = true))

        preferences.columnsInPortrait().set(4)
        preferences.columnsInLandscape().set(6)
        val reopened = LibraryPreferences(store)
        assertEquals(4, reopened.gridColumns(landscape = false, compact = true).get())
        reopened.columnsInPortraitCompact().set(5)
        assertEquals(5, reopened.gridColumns(landscape = false, compact = true).get())
        assertEquals(4, reopened.gridColumns(landscape = false).get())
        val desktopCount = reopened.gridColumns(landscape = true, compact = true).get()
        assertEquals(6, LibraryPreferences.resolveColumns(desktopCount, largeScreen = true))
    }
}
