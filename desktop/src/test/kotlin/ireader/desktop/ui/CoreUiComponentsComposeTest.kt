package ireader.desktop.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import ireader.core.icons.Icons
import ireader.core.icons.filled.Refresh
import ireader.presentation.core.ui.EmptyScreenAction
import ireader.presentation.core.ui.IReaderEmptyScreen
import ireader.presentation.ui.component.RatingStars
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Headless Compose Multiplatform UI regression tests running on Desktop Skiko.
 */
@OptIn(ExperimentalTestApi::class)
class CoreUiComponentsComposeTest {

    @Test
    fun ratingStarsExposesAccessibilityDescriptionsForEveryStar() = runComposeUiTest {
        setContent {
            MaterialTheme {
                RatingStars(rating = 3, maxRating = 5)
            }
        }

        for (i in 1..5) {
            onNodeWithContentDescription("Star $i").assertIsDisplayed()
        }
    }

    @Test
    fun emptyScreenDisplaysMessageAndInvokesActionCallback() = runComposeUiTest {
        var clickCount = 0

        setContent {
            MaterialTheme {
                IReaderEmptyScreen(
                    message = "No books in library",
                    actions = listOf(
                        EmptyScreenAction(
                            title = "Refresh",
                            icon = Icons.Default.Refresh,
                            onClick = { clickCount++ },
                        ),
                    ),
                )
            }
        }

        onNodeWithText("No books in library").assertIsDisplayed()
        onNodeWithText("Refresh").assertIsDisplayed().performClick()
        assertEquals(1, clickCount)
    }
}
