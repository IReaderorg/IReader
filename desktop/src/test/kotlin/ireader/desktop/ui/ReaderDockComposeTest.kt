package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.domain.models.entities.Chapter
import ireader.i18n.LocalizeHelper
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.components.MainBottomSettingComposable
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ReaderDockComposeTest {
    @Test
    fun chapterNavigationAndReadingToolsFitWithLargeRtlText() = runComposeUiTest {
        val chapter = Chapter(1, 1, "chapter", "The House at the Edge of the Woods")
        val events = mutableListOf<String>()
        val paged = mutableStateOf(false)
        setContent {
            CompositionLocalProvider(
                LocalLocalizeHelper provides LocalizeHelper(),
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(1f, 1.3f)
            ) {
                MaterialTheme {
                    Box(Modifier.width(320.dp)) {
                        MainBottomSettingComposable(
                            scope = rememberCoroutineScope(),
                            drawerState = rememberDrawerState(DrawerValue.Closed),
                            chapters = listOf(chapter),
                            chapter = chapter,
                            currentChapterIndex = 0,
                            onSetting = { events += "settings" },
                            onNext = {},
                            onPrev = {},
                            onPlay = { events += "play" },
                            onChapterSelected = {},
                            onAutoScrollToggle = if (paged.value) null else ({ events += "auto" }),
                            onReviews = { events += "reviews" },
                            currentPage = if (paged.value) 3 else 0,
                            totalPages = if (paged.value) 27 else 0
                        )
                    }
                }
            }
        }
        onNodeWithText("Chapters").assertIsDisplayed().assertWidthIsAtLeast(48.dp)
        listOf("Play", "Auto Scroll", "Settings").forEach {
            onNodeWithText(it).assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp).performClick()
        }
        paged.value = true
        onNodeWithText("Page 3 / 27").assertIsDisplayed()
        onNodeWithText("Auto Scroll").assertDoesNotExist()
        onNodeWithText("Reviews").performClick()
        assertEquals(listOf("play", "auto", "settings", "reviews"), events)
    }
}
