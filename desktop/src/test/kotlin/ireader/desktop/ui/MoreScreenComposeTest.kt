package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.settings
import ireader.i18n.resources.website
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.settings.MoreScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MoreScreenComposeTest {
    @Test
    fun headerClearsTheCutoutExactlyOnceAndSettingsStaysReachable() = runComposeUiTest {
        val helper = LocalizeHelper()
        val parentHandlesInsets = mutableStateOf(false)
        var settingsClicks = 0
        setContent {
            val safe = WindowInsets(top = 38.dp, left = 24.dp, bottom = 20.dp)
            val parent = if (parentHandlesInsets.value) Modifier.windowInsetsPadding(safe) else Modifier
            CompositionLocalProvider(LocalLocalizeHelper provides helper) {
                MaterialTheme {
                    Box(Modifier.size(360.dp, 640.dp).then(parent)) {
                        MoreScreen(
                            incognitoEnabled = false,
                            cloudEnabled = false,
                            onIncognitoChange = {},
                            onDownloadScreen = {},
                            onBackupScreen = {},
                            onCategory = {},
                            onSettings = { settingsClicks++ },
                            onAbout = {},
                            onHelp = {},
                            windowInsets = safe
                        )
                    }
                }
            }
        }

        val title = onNodeWithText(helper.localize(Res.string.website))
        val bounds = title.assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(bounds.top >= 38.dp + 18.dp, "Header under status bar at ${bounds.top}")
        assertTrue(bounds.left >= 24.dp + 20.dp + 48.dp, "No space for the logo after a side cutout")
        parentHandlesInsets.value = true
        assertEquals(bounds, title.getUnclippedBoundsInRoot())
        onNodeWithText(helper.localize(Res.string.settings)).assertIsDisplayed().performClick()
        assertEquals(1, settingsClicks)
    }
}
