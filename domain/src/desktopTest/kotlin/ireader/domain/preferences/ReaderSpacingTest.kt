package ireader.domain.preferences

import ireader.domain.preferences.prefs.ReaderPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ReaderSpacingTest {
    @Test
    fun freshReaderUsesSpacedParagraphsWithoutExtraBlankLines() {
        val prefs = ReaderPreferences(FakePreferenceStore())
        assertEquals(20, prefs.fontSize().get())
        assertEquals(31, prefs.lineHeight().get())
        assertEquals(20, prefs.leftMargin().get())
        assertEquals(20, prefs.rightMargin().get())
        assertEquals(16, prefs.topMargin().get())
        assertEquals(16, prefs.bottomMargin().get())
        assertEquals(10, prefs.paragraphDistance().get())
        assertEquals(0, prefs.paragraphIndent().get())
        assertEquals(0, prefs.topContentPadding().get())
        assertEquals(0, prefs.bottomContentPadding().get())
        assertFalse(prefs.lineHeight().isSet())
    }

    @Test
    fun automaticSpacingFollowsFontSizeAndRespectsManualValuesEvenAtZero() = runTest {
        val store = FakePreferenceStore()
        val prefs = ReaderPreferences(store)
        val lineHeight = prefs.lineHeight()
        prefs.leftMargin().set(0)
        prefs.topMargin().set(11)
        prefs.fontSize().set(26)
        assertEquals(40, lineHeight.get())
        assertEquals(40, lineHeight.changes().first())
        assertEquals(13, prefs.paragraphDistance().get())
        assertEquals(26, prefs.rightMargin().get())
        assertEquals(21, prefs.bottomMargin().get())
        lineHeight.set(37)
        prefs.fontSize().set(22)
        val reopened = ReaderPreferences(store)
        assertEquals(37, reopened.lineHeight().get())
        assertEquals(0, reopened.leftMargin().get())
        assertEquals(11, reopened.topMargin().get())
        lineHeight.delete()
        assertEquals(34, lineHeight.get())
        assertEquals(34, lineHeight.defaultValue())
    }
}
