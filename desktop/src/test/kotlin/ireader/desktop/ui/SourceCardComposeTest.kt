package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.CatalogBundled
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.pin
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.sources.extension.composables.CleanCatalogCard
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SourceCardComposeTest {
    @Test
    fun localSourceHasSeparateOpenAndPinTargets() = runComposeUiTest {
        val strings = LocalizeHelper()
        val source = CatalogBundled(source = null, name = "Local source")
        var opened = 0
        var pinned = 0
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        CleanCatalogCard(
                            catalog = source,
                            onClick = { opened++ },
                            onPinToggle = { pinned++ }
                        )
                    }
                }
            }
        }
        onNodeWithContentDescription(strings.localize(Res.string.pin))
            .assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp).performClick()
        assertEquals(1, pinned)
        assertEquals(0, opened)
        onNodeWithText("LO").assertDoesNotExist()
        onNodeWithText(source.name).performClick()
        assertEquals(1, opened)
    }
}
