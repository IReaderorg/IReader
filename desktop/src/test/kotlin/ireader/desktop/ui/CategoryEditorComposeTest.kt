package ireader.desktop.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.Category
import ireader.domain.models.entities.CategoryWithCount
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.apply
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.library.components.EditCategoriesDialog
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class CategoryEditorComposeTest {
    @Test
    fun categoryNamesToggleWithoutDismissingAndOnlyApplySaves() = runComposeUiTest {
        val helper = LocalizeHelper()
        val categories = listOf("Travel", "Fiction", "Science").mapIndexed { index, name ->
            CategoryWithCount(Category(id = index + 5L, name = name), 2)
        }
        var dismissed = 0
        var inserted = emptyList<String>()
        var removed = emptyList<String>()
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides helper) {
                MaterialTheme {
                    EditCategoriesDialog(
                        categories = categories,
                        categorySelection = {
                            when (it.name) {
                                "Fiction" -> ToggleableState.On
                                "Science" -> ToggleableState.Indeterminate
                                else -> ToggleableState.Off
                            }
                        },
                        onDismiss = { dismissed++ },
                        onConfirm = { added, deleted ->
                            inserted = added.map { it.name }
                            removed = deleted.map { it.name }
                        }
                    )
                }
            }
        }
        onNodeWithText("Travel").performClick()
        assertEquals(0, dismissed)
        onNodeWithText("Travel").assertHeightIsAtLeast(48.dp).assertIsOn()
        onNodeWithText("Fiction").performClick().assertIsOff()
        onNodeWithText("Science").performClick().assertIsOn().performClick().assertIsOff().performClick()
        assertEquals(emptyList(), inserted)
        assertEquals(emptyList(), removed)
        onNodeWithText(helper.localize(Res.string.apply)).performClick()
        assertEquals(listOf("Travel"), inserted)
        assertEquals(listOf("Fiction"), removed)
    }
}
