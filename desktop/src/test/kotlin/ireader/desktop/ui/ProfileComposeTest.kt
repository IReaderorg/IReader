package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.Book
import ireader.domain.models.remote.User
import ireader.i18n.LocalizeHelper
import ireader.i18n.resources.Res
import ireader.i18n.resources.daily_check_in
import ireader.i18n.resources.done
import ireader.i18n.resources.edit_profile
import ireader.i18n.resources.join_the_conversation
import ireader.i18n.resources.log_out
import ireader.i18n.resources.more_options
import ireader.i18n.resources.return_to_previous_screen
import ireader.i18n.resources.sign_in_2
import ireader.i18n.resources.sign_in_to_join_the_community
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.settings.auth.ProfileState
import ireader.presentation.ui.settings.auth.WebnovelProfileScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ProfileComposeTest {
    @Test
    fun guestCanScrollToFavoritesAndOpenBooksWithOrWithoutACover() = runComposeUiTest {
        val opened = mutableListOf<Long>()
        val strings = LocalizeHelper()
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                    ProfilePreview(avatar = "file:///missing-avatar.png", onOpenBook = { opened.add(it) })
                }
            }
        }
        onNodeWithText("G").assertIsDisplayed()
        onAllNodes(hasScrollToIndexAction()).onFirst().performScrollToIndex(4)
        onNodeWithText("Moonrise").assertIsDisplayed().performClick()
        val daylight = onNodeWithText("Daylight").assertIsDisplayed()
        val pixels = daylight.captureToImage().toPixelMap()
        val sky = pixels[pixels.width / 2, pixels.height / 6].luminance()
        val ridge = pixels[pixels.width / 2, pixels.height * 2 / 3].luminance()
        assertTrue(sky > ridge, "A book without a cover should show the library artwork")
        daylight.performClick()
        assertEquals(listOf(7L, 9L), opened)
    }

    @Test
    fun favoritesCanBeDraggedWithAMouseWithoutOpeningTheWrongBook() = runComposeUiTest {
        val strings = LocalizeHelper()
        val opened = mutableListOf<Long>()
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                    Box(Modifier.width(320.dp)) {
                        ProfilePreview(onOpenBook = { opened.add(it) })
                    }
                }
            }
        }
        val lists = onAllNodes(hasScrollToIndexAction())
        lists.onFirst().performScrollToIndex(4)
        lists.onLast().performMouseInput {
            moveTo(centerRight - Offset(16f, 0f))
            press()
            repeat(8) { moveBy(Offset(-28f, 0f)) }
            release()
        }
        onNodeWithText("Winter Atlas").assertIsDisplayed().performClick()
        assertEquals(listOf(6L), opened)
    }

    @Test
    fun profileRowsAnnounceTheirActionAndCheckInOnlyOnce() = runComposeUiTest {
        val strings = LocalizeHelper()
        val checkedIn = mutableStateOf(false)
        var checkIns = 0
        var opens = 0
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                    ProfilePreview(
                        checkedIn = checkedIn.value,
                        onCheckIn = {
                            checkIns++
                            checkedIn.value = true
                        },
                        onOpenDiscord = { opens++ },
                    )
                }
            }
        }
        val button = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
        val lists = onAllNodes(hasScrollToIndexAction())
        lists.onFirst().performScrollToIndex(3)
        onNodeWithText(strings.localize(Res.string.daily_check_in))
            .assert(button).assertHeightIsAtLeast(48.dp).performClick()
        onNodeWithText(strings.localize(Res.string.done)).assertHasNoClickAction()
        lists.onFirst().performScrollToIndex(5)
        onNodeWithText(strings.localize(Res.string.join_the_conversation))
            .assert(button).assertHeightIsAtLeast(48.dp).performClick()
        assertEquals(1, checkIns)
        assertEquals(1, opens)
    }

    @Test
    fun signedInReaderCanEditAndSendCommentsByTouchOrKeyboard() = runComposeUiTest {
        val strings = LocalizeHelper()
        var edits = 0
        val posts = mutableListOf<String>()
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                    ProfilePreview(
                        user = User("reader", "test@example.com", "Sam", null, 0L, false),
                        onEditProfile = { edits++ },
                        onPostComment = { posts.add(it) },
                    )
                }
            }
        }
        onNodeWithText("Sam").assertIsDisplayed()
        onNodeWithContentDescription(strings.localize(Res.string.more_options)).performClick()
        onNodeWithText(strings.localize(Res.string.log_out)).assertIsDisplayed()
        onNodeWithText(strings.localize(Res.string.edit_profile)).performClick()
        assertEquals(1, edits)
        onAllNodes(hasScrollToIndexAction()).onFirst().performScrollToIndex(5)
        val send = onNodeWithContentDescription("Send")
        val field = onNode(hasSetTextAction())
        send.assertHeightIsAtLeast(48.dp).assertIsNotEnabled()
        field.performTextInput("  ")
        send.assertIsNotEnabled()
        field.performTextInput("First ")
        send.assertIsEnabled().performClick()
        send.assertIsNotEnabled()
        field.performTextInput("Second")
        field.performImeAction()
        send.assertIsNotEnabled()
        assertEquals(listOf("First", "Second"), posts)
    }

    @Test
    fun profileActionsHaveFullTouchTargetsAndTheGuestMenuDismissesAfterSignIn() = runComposeUiTest {
        val strings = LocalizeHelper()
        var signIns = 0
        var backs = 0
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLocalizeHelper provides strings) {
                    ProfilePreview(onBack = { backs++ }, onSignIn = { signIns++ })
                }
            }
        }
        onNodeWithContentDescription(strings.localize(Res.string.return_to_previous_screen))
            .assertHeightIsAtLeast(48.dp).performClick()
        onNodeWithContentDescription(strings.localize(Res.string.more_options))
            .assertWidthIsAtLeast(48.dp).performClick()
        val signIn = strings.localize(Res.string.sign_in_2)
        onNodeWithText(signIn).assertIsDisplayed().performClick()
        onNodeWithText(signIn).assertDoesNotExist()
        onNodeWithText(strings.localize(Res.string.sign_in_to_join_the_community))
            .assertHeightIsAtLeast(48.dp).performClick()
        assertEquals(1, backs)
        assertEquals(2, signIns)
    }
}

@Composable
internal fun ProfilePreview(
    avatar: String? = null,
    user: User? = null,
    checkedIn: Boolean = false,
    onCheckIn: () -> Unit = {},
    onOpenDiscord: () -> Unit = {},
    onEditProfile: () -> Unit = {},
    onPostComment: (String) -> Unit = {},
    onBack: () -> Unit = {},
    onSignIn: () -> Unit = {},
    onOpenBook: (Long) -> Unit = {},
) {
    val state = ProfileState(
        currentUser = user,
        hasCheckedInToday = checkedIn,
        avatarUrl = avatar,
        readingTimeMinutes = 375,
        chaptersRead = 86,
        booksCompleted = 4,
        readingStreak = 12,
        level = 4, xp = 680, levelProgress = 0.68f,
        spiritStones = 74, checkinStreak = 3,
        favoriteBooks = listOf(
            Book(id = 7, sourceId = 1, title = "Moonrise", key = "moon", cover = "file:///missing-cover.png"),
            Book(id = 9, sourceId = 1, title = "Daylight", key = "day"),
            Book(id = 5, sourceId = 1, title = "The Glass Harbour", key = "harbour"),
            Book(id = 6, sourceId = 1, title = "Winter Atlas", key = "winter"),
        )
    )
    WebnovelProfileScreen(
        state = state,
        onBack = onBack,
        onEditName = {},
        onEditProfile = onEditProfile,
        onChangePassword = {},
        onLogout = {},
        onSignIn = onSignIn,
        onCheckIn = onCheckIn,
        onActivateTitle = {},
        onOpenDiscord = onOpenDiscord,
        onPostComment = onPostComment,
        onOpenBook = onOpenBook,
    )
}
