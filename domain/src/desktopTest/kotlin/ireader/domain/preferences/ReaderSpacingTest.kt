package ireader.domain.preferences

import ireader.domain.models.reading.ReadingPreset
import ireader.domain.preferences.prefs.ReaderPreferences
import ireader.domain.services.preferences.PreferenceCommand
import ireader.domain.services.preferences.PreferenceState
import ireader.domain.services.preferences.ReaderPreferencesController
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

class ReaderSpacingTest {
    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun choosingDefaultAfterCompactRestoresAutomaticSpacingButKeepsPageOverrides() = runTest {
        val prefs = ReaderPreferences(FakePreferenceStore())
        prefs.topMargin().set(12)
        prefs.topContentPadding().set(5)
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val controller = ReaderPreferencesController(prefs)
        try {
            val compact = ReadingPreset.getDefaultPresets(false).first { it.id == "compact" }
            controller.dispatch(PreferenceCommand.ApplyPreset(compact))
            controller.dispatch(PreferenceCommand.SetFontSize(22))
            runCurrent()
            assertEquals(compact.lineHeight, prefs.lineHeight().get())
            assertEquals(compact.paragraphDistance, prefs.paragraphDistance().get())
            controller.dispatch(PreferenceCommand.ApplyPreset(ReadingPreset.getDefault(false)))
            runCurrent()
            assertEquals(20, controller.state.value.fontSize)
            assertFalse(prefs.lineHeight().isSet())
            assertFalse(prefs.paragraphDistance().isSet())
            controller.dispatch(PreferenceCommand.SetFontSize(26))
            runCurrent()
            assertEquals(40, prefs.lineHeight().get())
            assertEquals(13, prefs.paragraphDistance().get())
            assertEquals(12, prefs.topMargin().get())
            assertEquals(5, prefs.topContentPadding().get())
        } finally {
            controller.release()
            Dispatchers.resetMain()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun sizeCommandsPublishTheSameAutomaticAndManualSpacingAsThePage() = runTest {
        val prefs = ReaderPreferences(FakePreferenceStore())
        prefs.leftMargin().set(7)
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val controller = ReaderPreferencesController(prefs)
        try {
            controller.dispatch(PreferenceCommand.SetFontSize(26))
            runCurrent()
            val scaled = controller.state.value
            assertEquals(26, scaled.fontSize)
            assertEquals(40, scaled.lineHeight)
            assertEquals(13, scaled.paragraphSpacing)
            assertEquals(7, scaled.leftMargin)
            assertEquals(26, scaled.rightMargin)
            assertEquals(21, scaled.topMargin)
            assertEquals(21, scaled.bottomMargin)
        } finally {
            controller.release()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun defaultPresetAndStartingStateMatchTheReaderOnPhonesAndTablets() {
        val prefs = ReaderPreferences(FakePreferenceStore())
        for (tablet in listOf(false, true)) {
            val preset = ReadingPreset.getDefault(tablet)
            assertEquals(prefs.fontSize().get(), preset.fontSize)
            assertEquals(prefs.lineHeight().get(), preset.lineHeight)
            assertEquals(prefs.paragraphDistance().get(), preset.paragraphDistance)
            assertEquals(prefs.paragraphIndent().get(), preset.paragraphIndent)
            assertEquals(prefs.textWeight().get(), preset.textWeight)
            assertEquals(prefs.betweenLetterSpaces().get(), preset.letterSpacing)
        }
        val initial = PreferenceState()
        assertEquals(prefs.fontSize().get(), initial.fontSize)
        assertEquals(prefs.lineHeight().get(), initial.lineHeight)
        assertEquals(prefs.leftMargin().get(), initial.leftMargin)
        assertEquals(prefs.rightMargin().get(), initial.rightMargin)
        assertEquals(prefs.topMargin().get(), initial.topMargin)
        assertEquals(prefs.bottomMargin().get(), initial.bottomMargin)
        assertEquals(prefs.paragraphDistance().get(), initial.paragraphSpacing)
        assertEquals(prefs.paragraphIndent().get(), initial.paragraphIndent)
    }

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
