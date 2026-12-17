package ireader.desktop.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.v2.runComposeUiTest
import ireader.i18n.LocalizeHelper
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.settings.auth.FavoriteBook
import ireader.presentation.ui.settings.auth.ProfileState
import ireader.presentation.ui.settings.auth.WebnovelProfileScreen
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ProfileComposeTest {
    @Test
    fun guestCanScrollToFavoritesAndOpenBooksWithOrWithoutACover() = runComposeUiTest {
        val opened = mutableListOf<Long>()
        val strings = LocalizeHelper()
        val state = ProfileState(
            favoriteBooks = listOf(
                FavoriteBook(7, "Moonrise", "file:///missing-cover.png"),
                FavoriteBook(9, "Daylight", "")
            )
        )
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                    WebnovelProfileScreen(
                        state = state,
                        onBack = {},
                        onEditName = {},
                        onEditProfile = {},
                        onChangePassword = {},
                        onLogout = {},
                        onSignIn = {},
                        onCheckIn = {},
                        onActivateTitle = {},
                        onOpenDiscord = {},
                        onPostComment = {},
                        onOpenBook = { opened.add(it) }
                    )
                }
            }
        }
        onAllNodes(hasScrollToIndexAction()).onFirst().performScrollToIndex(4)
        onNodeWithText("Moonrise").assertIsDisplayed().performClick()
        onNodeWithText("Daylight").assertIsDisplayed().performClick()
        assertEquals(listOf(7L, 9L), opened)
    }
}
