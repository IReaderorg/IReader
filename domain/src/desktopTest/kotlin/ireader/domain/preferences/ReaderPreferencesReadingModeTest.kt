package ireader.domain.preferences

import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.preferences.prefs.ReadingMode
import kotlin.test.Test
import kotlin.test.assertEquals

class ReaderPreferencesReadingModeTest {
    @Test
    fun listeningInheritsReaderFullscreenUntilTheUserChangesThePlayerSetting() {
        val store = FakePreferenceStore()
        val preferences = ReaderPreferences(store)
        assertEquals(false, preferences.ttsImmersiveMode().get())

        preferences.immersiveMode().set(true)
        assertEquals(true, preferences.ttsImmersiveMode().get())
        preferences.ttsImmersiveMode().set(false)

        assertEquals(false, ReaderPreferences(store).ttsImmersiveMode().get())
        assertEquals(true, preferences.immersiveMode().get())
    }

    @Test
    fun leavingTtsPausesByDefaultAndRemembersBackgroundListening() {
        val store = FakePreferenceStore()
        val preferences = ReaderPreferences(store)
        assertEquals(true, preferences.ttsPauseOnExit().get())

        preferences.ttsPauseOnExit().set(false)

        assertEquals(false, ReaderPreferences(store).ttsPauseOnExit().get())
    }

    @Test
    fun readerAppearanceDefaultsAreOptInAndPersist() {
        val store = FakePreferenceStore()
        val prefs = ReaderPreferences(store)
        assertEquals("", prefs.backgroundImageId().get())
        assertEquals(false, prefs.textShadow().get())
        prefs.backgroundImageId().set("123")
        prefs.textShadow().set(true)
        val reopened = ReaderPreferences(store)
        assertEquals("123", reopened.backgroundImageId().get())
        assertEquals(true, reopened.textShadow().get())
    }


    @Test
    fun `setActiveReadingMode updates the preference the reader observes`() {
        val store = FakePreferenceStore()
        val preferences = ReaderPreferences(store)

        preferences.setActiveReadingMode(ReadingMode.Page)

        assertEquals(ReadingMode.Page, preferences.readingMode().get())
        assertEquals(ReadingMode.Page, preferences.defaultReadingMode().get())
    }
}
