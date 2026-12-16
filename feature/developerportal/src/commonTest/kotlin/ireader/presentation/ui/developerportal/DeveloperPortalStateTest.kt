package ireader.presentation.ui.developerportal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DeveloperPortalStateTest {

    @Test
    fun `initial developer portal state starts loading and non-developer`() {
        val state = DeveloperPortalState()

        assertFalse(state.isDeveloper)
        assertTrue(state.isLoading)
        assertTrue(state.plugins.isEmpty())
        assertFalse(state.showGrantDialog)
        assertNull(state.error)
        assertEquals(listOf(DeveloperPortalTab.PLUGINS, DeveloperPortalTab.GRANTS, DeveloperPortalTab.ANALYTICS), DeveloperPortalTab.entries)
    }

    @Test
    fun `grant dialog state transitions cleanly`() {
        val state = DeveloperPortalState(isLoading = false, isDeveloper = true, remainingGrants = 5)
            .copy(showGrantDialog = true, grantUsername = "reader42", grantReason = "Beta tester")

        assertTrue(state.isDeveloper)
        assertTrue(state.showGrantDialog)
        assertEquals("reader42", state.grantUsername)
        assertEquals(5, state.remainingGrants)
    }
}
