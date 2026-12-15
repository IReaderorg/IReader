package ireader.core.startup

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StartupProfilerTest {

    @AfterTest
    fun tearDown() {
        StartupProfiler.setEnabled(false)
        StartupProfiler.reset()
        ScreenProfiler.setEnabled(false)
        ScreenProfiler.reset()
    }

    @Test
    fun `startup profiler is disabled by default and records no marks`() {
        StartupProfiler.reset()
        StartupProfiler.start()
        StartupProfiler.mark("phase_1")
        StartupProfiler.finish()

        assertTrue(StartupProfiler.getMarks().isEmpty())
        assertEquals(0L, StartupProfiler.getTotalStartupTime())
    }

    @Test
    fun `startup profiler records marks when explicitly enabled`() {
        StartupProfiler.setEnabled(true)
        StartupProfiler.start()
        StartupProfiler.mark("koin_init")
        StartupProfiler.finish()

        val marks = StartupProfiler.getMarks()
        assertEquals(2, marks.size)
        assertEquals("koin_init", marks[0].name)
        assertEquals("startup_complete", marks[1].name)
    }

    @Test
    fun `screen profiler tracks session history when enabled`() {
        ScreenProfiler.setEnabled(true)
        ScreenProfiler.startScreen("Library")
        assertTrue(ScreenProfiler.isScreenActive("Library"))
        ScreenProfiler.mark("Library", "books_loaded")
        ScreenProfiler.finishScreen("Library")

        val history = ScreenProfiler.getHistoryForScreen("Library")
        assertEquals(1, history.size)
        assertEquals("Library", history.first().screenName)
    }
}
