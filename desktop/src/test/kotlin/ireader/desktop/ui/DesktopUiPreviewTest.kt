package ireader.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ireader.domain.models.DisplayMode
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.Chapter
import ireader.domain.models.prefs.PreferenceValues
import ireader.domain.models.reading.ReaderTextDefaults
import ireader.domain.models.reading.ReadingPreset
import ireader.domain.models.theme.ExtraColors
import ireader.i18n.LocalizeHelper
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.browse_sources
import ireader.i18n.resources.clear_search
import ireader.i18n.resources.fonts
import ireader.i18n.resources.installed
import ireader.i18n.resources.mark_as_read
import ireader.i18n.resources.settings
import ireader.i18n.resources.support_development
import ireader.i18n.resources.use_coqui_tts
import ireader.presentation.core.toDomainColor
import ireader.presentation.core.ui.AppTab
import ireader.presentation.ui.book.ModernRegularChapterDetailTopAppBar
import ireader.presentation.ui.book.components.ChapterActions
import ireader.presentation.ui.book.components.ChapterListFilterBar
import ireader.presentation.ui.book.components.ChapterSearchField
import ireader.presentation.ui.book.components.ModernActionButtons
import ireader.presentation.ui.book.components.ModernBookBackdrop
import ireader.presentation.ui.book.components.ModernBookHeader
import ireader.presentation.ui.book.components.ModernBookSummary
import ireader.presentation.ui.book.viewmodel.ChaptersFilters
import ireader.presentation.ui.component.HomeTabViewport
import ireader.presentation.ui.component.components.ChapterRow
import ireader.presentation.ui.component.components.SliderPreference
import ireader.presentation.ui.component.navigation.Material3NavigationRail
import ireader.presentation.ui.component.navigation.ModernBottomNavigationBar
import ireader.presentation.ui.component.navigation.ModernNavigationItem
import ireader.presentation.ui.component.navigation.ModernNavigationRailItem
import ireader.presentation.ui.core.theme.AppColors
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.home.explore.BrowseTopAppBar
import ireader.presentation.ui.reader.MainText
import ireader.presentation.ui.reader.ReaderToolbar
import ireader.presentation.ui.reader.components.FindInChapterBar
import ireader.presentation.ui.reader.components.FindInChapterState
import ireader.presentation.ui.reader.components.MainBottomSettingComposable
import ireader.presentation.ui.reader.components.ReaderBarVisibility
import ireader.presentation.ui.reader.components.ReaderSettingsPanel
import ireader.presentation.ui.reader.components.ReaderTypographyControls
import ireader.presentation.ui.reader.components.SelectableTranslatableText
import ireader.presentation.ui.reader.components.TranslationProgressIndicator
import ireader.presentation.ui.reader.components.readerOverlayColor
import ireader.presentation.ui.reader.viewmodel.ReaderState
import ireader.presentation.ui.tts.components.TTSSettingsDrawer
import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readBytes
import kotlin.io.path.writeBytes
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.skia.Image

/** Run :desktop:test --tests "*DesktopUiPreviewTest" --rerun for offscreen PNGs. */
@OptIn(ExperimentalTestApi::class, ExperimentalMaterial3Api::class)
class DesktopUiPreviewTest {
    private val strings = LocalizeHelper()

    @Test
    fun moreWithStatusBar() = runComposeUiTest {
        showPage(AppTab.More) { MorePreview() }
        val frame = snapshot("more").toPixelMap()
        val settings = onNodeWithText(strings.localize(Res.string.settings))
        val top = settings.getUnclippedBoundsInRoot().top.value.roundToInt()
        assertNotEquals(frame[40, top - 1], frame[180, top - 1], "Expected the inset rule above Settings")
        assertEquals(frame[40, top - 1], frame[40, top - 2], "The rule must clear the icon")
        val preferences = onAllNodes(hasScrollToIndexAction()).onFirst()
        assertEquals(760.dp, preferences.getUnclippedBoundsInRoot().bottom, "Scroll behind the navigation bar")
        preferences.performScrollToIndex(4)
        val last = onNodeWithText(strings.localize(Res.string.support_development))
        val bottom = last.getUnclippedBoundsInRoot().bottom
        assertTrue(bottom < 684.dp, "The end of More should clear the bar")
    }

    @Test
    fun moreWithLargeTextAndRtl() = runComposeUiTest {
        showPage(AppTab.More, dark = true, rtl = true, fontScale = 1.3f) { MorePreview() }
        snapshot("more-dark-rtl")
    }

    @Test
    fun desktopSettingsHaveAReadableWidthBesideTheRail() = runComposeUiTest {
        showPage(AppTab.More, desktop = true) { MorePreview(statusBarHeight = 0) }
        snapshot("more-desktop", 960, 600)
        val row = onNodeWithText(strings.localize(Res.string.settings)).getUnclippedBoundsInRoot()
        val width = row.right - row.left
        assertTrue(width <= 720.dp, "Desktop preferences span $width")
        assertEquals(524.dp, (row.left + row.right) / 2)
    }

    @Test
    fun startingLibrary() = runComposeUiTest {
        showPage(AppTab.Library) { LibraryPreview(empty = true) }
        onNodeWithText(strings.localize(Res.string.browse_sources)).assertIsDisplayed()
        snapshot("library-empty")
    }

    @Test
    fun libraryWithoutCoverImages() = runComposeUiTest {
        showPage(AppTab.Library, dark = true) { LibraryPreview(empty = false) }
        val first = onNodeWithText("Winter Atlas").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertEquals(first.top, onNodeWithText("Night Train").getUnclippedBoundsInRoot().top)
        assertTrue(onNodeWithText("The Blue Hour").getUnclippedBoundsInRoot().top > first.top,
            "The phone shelf should wrap after two books")
        snapshot("library-dark")
        val grid = onAllNodes(hasScrollToIndexAction()).onLast()
        assertEquals(760.dp, grid.getUnclippedBoundsInRoot().bottom)
        grid.performScrollToIndex(11)
        val last = onNodeWithText("After Rain").assertIsDisplayed()
        assertTrue(last.getUnclippedBoundsInRoot().bottom <= 684.dp, "The last book must clear the navigation bar")
    }

    @Test
    fun desktopLibraryFitsThreeBooksBesideTheRail() = runComposeUiTest {
        showPage(AppTab.Library, desktop = true) { LibraryPreview(empty = false, largeScreen = true) }
        val first = onNodeWithText("Winter Atlas").getUnclippedBoundsInRoot()
        assertTrue(first.left >= 88.dp)
        assertEquals(first.top, onNodeWithText("The Blue Hour").getUnclippedBoundsInRoot().top)
        assertTrue(onNodeWithText("On the Coast").getUnclippedBoundsInRoot().top > first.top)
        snapshot("library-desktop", 960, 600)
    }

    @Test
    fun librarySearchWithResults() = runComposeUiTest {
        showPage(AppTab.Library) { LibraryPreview(empty = false, query = "The") }
        onNode(hasSetTextAction()).assertIsFocused()
        onNodeWithContentDescription(strings.localize(Res.string.clear_search)).assertIsDisplayed()
        snapshot("library-search")
    }

    @Test
    fun bookDetailsWithReadingProgress() = runComposeUiTest {
        showPage(null) { BookPreview(favorite = true) }
        onNodeWithText("The Glass Harbour").assertIsDisplayed()
        onNodeWithText("28").assertIsDisplayed()
        onNodeWithText("Tracked").assertIsDisplayed()
        snapshot("book")
    }

    @Test
    fun bookDetailsWithLargeRtlText() = runComposeUiTest {
        showPage(null, dark = true, rtl = true, fontScale = 1.3f) { BookPreview(favorite = false) }
        onNodeWithText("Archived").assertIsDisplayed()
        onNodeWithText("Add to Library").assertIsDisplayed()
        val pixels = snapshot("book-dark-rtl").toPixelMap()
        for (label in listOf("Synopsis", "Genres")) {
            val bounds = onNodeWithText(label, useUnmergedTree = true).getUnclippedBoundsInRoot()
            val xRange = bounds.left.value.roundToInt() until bounds.right.value.roundToInt()
            val yRange = bounds.top.value.roundToInt() until bounds.bottom.value.roundToInt()
            val brightest = xRange.maxOf { x -> yRange.maxOf { y -> pixels[x, y].red } }
            assertTrue(brightest > 0.75f, "$label needs light text on the dark page")
        }
    }

    @Composable
    private fun BookPreview(favorite: Boolean) {
        val book = remember {
            Book(
                id = 4, sourceId = 1, key = "harbour", title = "The Glass Harbour",
                author = "Rina Bell", favorite = favorite, status = 1, isArchived = !favorite,
                description = "Nell has one copper coin, a map of an island that no one can find, " +
                    "and a ferry to catch. As the tide rises over the old harbour, the first boat in " +
                    "twenty years slips its moorings. She has until morning to get back.",
                genres = listOf("Fantasy", "Adventure", "Mystery", "Travel", "Family")
            )
        }
        Box(Modifier.fillMaxSize()) {
            ModernBookBackdrop(book, hideBackdrop = false)
            Column(Modifier.padding(top = 64.dp)) {
                ModernBookHeader(
                    book = book, source = null, onTitle = {}, onCopyTitle = {}, onCoverClick = {},
                    chapterCount = 28, readCount = if (favorite) 6 else 0,
                    onTracking = {}, isTracked = favorite
                )
                ModernActionButtons(book.favorite, null, {}, {}, {})
                ModernBookSummary(book, false, {}, {})
            }
            ModernRegularChapterDetailTopAppBar(
                title = null, source = null, onDownload = {}, onRefresh = {}, onPopBackStack = {},
                onCommand = {}, onInfo = {}, scrollBehavior = null
            )
        }
    }

    @Test
    fun browsingBookChapters() = runComposeUiTest {
        showPage(null) {
            val titles = listOf(
                "Old ferry tickets", "The Last Crossing", "Lighthouse at low tide",
                "The harbour master", "A letter from Nell", "Returning to shore"
            )
            Box(Modifier.fillMaxSize()) {
                Column(Modifier.padding(top = 76.dp)) {
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        ChapterActions(
                            count = titles.size, currentPage = 1, totalPages = 0, searching = true,
                            onToggleSearch = {}, onLocate = {}, onSort = {}, onDownloadRange = {}, downloadMenu = {}
                        )
                    }
                    ChapterListFilterBar(
                        filters = listOf(ChaptersFilters(ChaptersFilters.Type.Read, ChaptersFilters.Value.Excluded)),
                        onToggleFilter = {}, onRemoveFilter = {}
                    )
                    ChapterSearchField(query = "", onQueryChange = {}, onClose = {})
                    titles.forEachIndexed { index, title ->
                        ChapterRow(
                            chapter = Chapter(
                                id = index + 6L, bookId = 1, key = "part-$index", name = title,
                                number = index + 6f, bookmark = index == 1, translator = "R. Bell",
                                content = if (index < 3) {
                                    listOf(ireader.core.source.model.Text("Sample"))
                                } else emptyList()
                            ),
                            isLastRead = index == 1, hasTranslation = index == 2, onItemClick = {}
                        )
                        androidx.compose.material3.HorizontalDivider(
                            Modifier.padding(horizontal = 20.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                            thickness = 0.5.dp
                        )
                    }
                }
                ModernRegularChapterDetailTopAppBar(
                    title = "The Glass Harbour", source = null, onDownload = {}, onRefresh = {}, onPopBackStack = {},
                    onCommand = {}, onInfo = {}, scrollBehavior = null
                )
            }
        }
        onNodeWithText("The Last Crossing", substring = true).assertIsDisplayed()
        onNodeWithText("Returning to shore").assertIsDisplayed()
        snapshot("book-chapters")
    }

    @Test
    fun readerOpensOnThePageWithRoomAroundTheText() = runComposeUiTest {
        showPage(null) { ReadingPreview(expanded = false) }
        onNodeWithText("The Last Crossing").assertDoesNotExist()
        onNodeWithText("7 / 28").assertDoesNotExist()
        val first = onNodeWithText("Through the steamed windows", substring = true).getUnclippedBoundsInRoot()
        assertEquals(20.dp, first.left)
        assertEquals(340.dp, first.right)
        assertEquals(16.dp, first.top)
        val second = onNodeWithText("Last crossing was an hour ago", substring = true).getUnclippedBoundsInRoot()
        assertEquals(10.dp, second.top - first.bottom)
        snapshot("reader-entry")
    }

    @Test
    fun largerReaderTextHasProportionalMarginsAndParagraphs() = runComposeUiTest {
        showPage(null, dark = true) { ReadingPreview(expanded = false, size = 26) }
        val first = onNodeWithText("Through the steamed windows", substring = true).getUnclippedBoundsInRoot()
        assertEquals(26.dp, first.left)
        assertEquals(21.dp, first.top)
        val second = onNodeWithText("Last crossing was an hour ago", substring = true).getUnclippedBoundsInRoot()
        assertEquals(13.dp, second.top - first.bottom)
        snapshot("reader-large")
    }

    @Test
    fun readingToolsOverText() = runComposeUiTest {
        showPage(null) { ReadingPreview(expanded = false, tools = true) }
        onNodeWithText("The Last Crossing").assertIsDisplayed()
        onNodeWithText("7 / 28").assertIsDisplayed()
        val frame = snapshot("reader").toPixelMap()
        // The first line crosses the empty space just above the toolbar title.
        val darkest = (60..300).minOf { x -> (12..18).minOf { y -> frame[x, y].red } }
        assertTrue(darkest > 0.84f, "Body text competes with the toolbar at $darkest")
    }

    @Test
    fun readerToolsExpandedInDarkMode() = runComposeUiTest {
        showPage(null, dark = true) { ReadingPreview(expanded = true) }
        onNodeWithContentDescription("Find in chapter").assertIsDisplayed()
        onNodeWithText("Page 4 / 16").assertIsDisplayed()
        snapshot("reader-dark")
    }

    private val searchText = listOf(
        "The ferryman laid his pencil down. For the first time that morning he looked out to sea.",
        "Where did you get that?",
        "Outside, the bell rang once. The tide was already high enough to wet the planks. A boat " +
            "that had been empty a moment earlier was pulling at its ropes.",
        "Nell took her coat from the hook, put the coin in her pocket and opened the door."
    ).joinToString("\n\n")

    private val readingParagraphs = listOf(
        "Through the steamed windows of the ferry office, the sea looked green as bottle glass. " +
            "Nell put a coin on the counter and waited for the ferryman to look up.",
        "“Last crossing was an hour ago,” he said.",
        "She turned the coin over. Someone had scratched a map into the soft copper. A little " +
            "island sat just beyond the mouth of the bay.",
        "The ferryman laid his pencil down. For the first time that morning he looked out to sea.",
        "“Where did you get that?”",
        "Outside, the bell rang once. The tide was already high enough to wet the planks. A boat " +
            "that had been empty a moment earlier was pulling at its ropes.",
        "Nell took her coat from the hook, put the coin in her pocket and opened the door."
    ).map { ireader.core.source.model.Text(it) }

    @Test
    fun chapterSearchAndHighlightedResult() = runComposeUiTest {
        showPage(null) {
            val passage = searchText
            val start = passage.indexOf("sea")
            Column(Modifier.fillMaxSize()) {
                FindInChapterBar(
                    state = FindInChapterState("sea", 2, 1),
                    onQueryChange = {}, onNext = {}, onPrevious = {}, onClose = {},
                    pageColor = MaterialTheme.colorScheme.surface
                )
                SelectableTranslatableText(
                    text = passage,
                    modifier = Modifier.padding(horizontal = 22.dp),
                    fontFamily = FontFamily.Serif,
                    fontSize = 19.sp,
                    lineHeight = 30.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    highlight = start until start + 3
                )
            }
        }
        onNodeWithText("2/2").assertIsDisplayed()
        snapshot("reader-search")
    }

    @Test
    fun readingAppearanceControls() = runComposeUiTest {
        showPage(null) { ReadingPreview(expanded = false, settings = true) }
        onNodeWithText("Lora").assertIsDisplayed()
        val pixels = snapshot("reader-settings").toPixelMap()
        val behindControls = (22..150).minOf { x -> (628..642).minOf { y -> pixels[x, y].red } }
        assertTrue(behindControls > 0.89f, "Page text shows through the settings ($behindControls)")
    }

    @Test
    fun tappingTheFontArrowInTheReaderSheetOpensThePicker() = runComposeUiTest {
        showPage(null) { ReadingPreview(expanded = false, settings = true) }
        onNodeWithText("Lora").assertIsDisplayed().performTouchInput { click(centerRight - Offset(16f, 0f)) }
        onNode(hasSetTextAction()).assertIsDisplayed()
        onNodeWithText("Roboto").performScrollTo().performTouchInput { click() }
        onNode(hasSetTextAction()).assertDoesNotExist()
        onNodeWithText("Roboto").assertIsDisplayed()
    }

    @Test
    fun readerFonts() = runComposeUiTest {
        showPage(null) { ReadingPreview(expanded = false, settings = true) }
        onNodeWithText(strings.localize(Res.string.fonts)).performClick()
        onNode(hasSetTextAction()).assertIsDisplayed()
        onNodeWithText("Lora").assertIsSelected()
        snapshot("reader-fonts")
    }

    @Test
    fun readingAppearanceControlsInDarkMode() = runComposeUiTest {
        showPage(null, dark = true) { ReadingPreview(expanded = false, settings = true) }
        onNodeWithText("Lora").assertIsDisplayed()
        snapshot("reader-settings-dark")
    }

    @Composable
    private fun ReadingPreview(
        expanded: Boolean,
        settings: Boolean = false,
        tools: Boolean = expanded,
        size: Int = ReaderTextDefaults.FONT_SIZE
    ) {
        val chapters = remember {
            (1L..28L).map { Chapter(it, 1, "part-$it", if (it == 7L) "The Last Crossing" else "Chapter $it") }
        }
        val state = remember(tools, settings) {
            ReaderState.Success(
                book = Book(id = 1, sourceId = 1, key = "harbour", title = "The Glass Harbour"),
                currentChapter = chapters[6],
                chapters = chapters,
                catalog = null,
                content = readingParagraphs,
                isReaderModeEnabled = !tools,
                showSettingsBottomSheet = settings
            )
        }
        val preferences = previewReaderText(size, MaterialTheme.colorScheme.onSurface)
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize().padding(
                    horizontal = ReaderTextDefaults.sideMargin(size).dp,
                    vertical = ReaderTextDefaults.verticalMargin(size).dp
                ).verticalScroll(rememberScrollState())
            ) {
                readingParagraphs.forEachIndexed { index, page ->
                    MainText(index, page, preferences, isLastIndex = index == readingParagraphs.lastIndex)
                }
            }
            ReaderBarVisibility(state) {
                ReaderToolbar(
                    title = "The Glass Harbour",
                    expanded = expanded,
                    bookmarked = true,
                    translating = false,
                    onExpand = {}, onBack = {}, onRefresh = {}, onRefreshFromRemote = {},
                    onBookmark = {}, onFind = {}, onTranslate = {}, onReport = {}, onArt = {},
                    onPlugins = {}, onWebView = {}
                )
            }
            ReaderBarVisibility(state, Modifier.align(Alignment.BottomCenter)) {
                MainBottomSettingComposable(
                    scope = rememberCoroutineScope(),
                    drawerState = rememberDrawerState(DrawerValue.Closed),
                    chapter = chapters[6],
                    chapters = chapters,
                    currentChapterIndex = 6,
                    onSetting = {}, onNext = {}, onPrev = {}, onPlay = {}, onSelectChapter = {},
                    onAutoScrollToggle = if (expanded) null else ({}),
                    onReviews = {},
                    currentPage = if (expanded) 4 else 0,
                    totalPages = if (expanded) 16 else 0
                )
            }
            if (settings) SettingsPreview()
        }
    }

    @Composable
    private fun BoxScope.SettingsPreview() {
        val colors = MaterialTheme.colorScheme
        Box(Modifier.fillMaxSize().background(colors.scrim.copy(alpha = 0.28f)))
        val presets = remember { ReadingPreset.getDefaultPresets(false).toImmutableList() }
        val font = remember { mutableStateOf("Lora") }
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(0.6f)
                .background(
                    readerOverlayColor(),
                    androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                )
        ) {
            ReaderSettingsPanel(reducedMotion = true) { page ->
                if (page == 3) {
                    TestFontPicker(font.value, { font.value = it }, {})
                    return@ReaderSettingsPanel
                }
                ReaderTypographyControls(
                    presets = presets, isActive = { it.id == "default" }, onPreset = {},
                    fontName = font.value,
                    fontPicker = { close -> TestFontPicker(font.value, { font.value = it }, close) },
                    fontSize = ReaderTextDefaults.FONT_SIZE,
                    onDecrease = {}, onIncrease = {},
                    alignment = PreferenceValues.PreferenceTextAlignment.Left, onAlignment = {}
                ) {
                    SliderPreference(
                        mutablePreferences = remember { mutableFloatStateOf(ReaderTextDefaults.FONT_SIZE.toFloat()) },
                        title = "Font Size",
                        trailingFormatter = { "${it.toInt()} sp" }, valueRange = 8f..180f
                    )
                }
            }
        }
    }

    @Test
    fun playbackControls() = runComposeUiTest {
        showPage(selected = null) { PlaybackPreview() }
        onNodeWithText(strings.localize(Res.string.use_coqui_tts)).assertIsDisplayed().assertIsOff()
        snapshot("playback-controls")
    }

    @Composable
    private fun PlaybackPreview() {
        val colors = MaterialTheme.colorScheme
        TTSSettingsDrawer(
            drawerState = rememberDrawerState(DrawerValue.Open),
            useCustomColors = false,
            customBackgroundColor = colors.surface,
            customTextColor = colors.onSurface,
            currentParagraphColor = colors.primary,
            currentParagraphHighlightColor = colors.primaryContainer,
            otherTextColor = colors.onSurfaceVariant,
            fontSize = ReaderTextDefaults.FONT_SIZE, textAlignment = TextAlign.Start,
            sleepModeEnabled = false, sleepTimeMinutes = 30,
            speechSpeed = 1.3f, speechPitch = 1f,
            autoNextChapter = true, pauseOnExit = false, pageMode = false, immersiveMode = false,
            useGradioTTS = false, currentEngineName = "System",
            readTranslatedText = false, hasTranslation = false, sentenceHighlightEnabled = true,
            contentFilterEnabled = false, contentFilterPatterns = "",
            onUseCustomColorsChange = {}, onBackgroundColorChange = {}, onTextColorChange = {},
            onCurrentParagraphColorChange = {}, onCurrentParagraphHighlightColorChange = {},
            onOtherTextColorChange = {}, onFontSizeChange = {}, onTextAlignmentChange = {},
            onSleepModeChange = {}, onSleepTimeChange = {}, onSpeedChange = {}, onPitchChange = {},
            onAutoNextChange = {}, onPauseOnExitChange = {}, onCoquiTTSChange = {},
            onReadTranslatedTextChange = {}, onSentenceHighlightChange = {}, onPageModeChange = {},
            onImmersiveModeChange = {}, onContentFilterEnabledChange = {}, onContentFilterPatternsChange = {},
            onOpenEngineSettings = {}, onSelectVoice = {}, onNavigateToTextReplacement = {}, onClose = {}
        ) {}
    }

    @Test
    fun browsingSearchFadesInPlaceAndKeepsTheSourceResetAction() = runComposeUiTest {
        val query = mutableStateOf("Winter")
        val searching = mutableStateOf(false)
        var resets = 0
        showPage(AppTab.Extensions) {
            BrowseTopAppBar(
                title = "Bookshop", canSearch = true,
                onValueChange = { query.value = it },
                onSearch = {},
                onSearchDisable = { searching.value = false },
                onSearchEnable = { searching.value = true },
                onWebView = {}, onPop = {}, onLayoutTypeSelect = {},
                currentLayout = DisplayMode.List, scrollBehavior = null,
                searchQuery = query.value, isSearchMode = searching.value,
                onClearSearch = { resets++ }
            )
        }
        waitForIdle()
        mainClock.autoAdvance = false
        searching.value = true
        mainClock.advanceTimeBy(64)
        val search = onNode(hasSetTextAction())
        val openingX = search.getUnclippedBoundsInRoot().left
        mainClock.advanceTimeBy(128)
        assertEquals(openingX, search.getUnclippedBoundsInRoot().left)
        mainClock.autoAdvance = true
        onNodeWithContentDescription(strings.localize(Res.string.clear_search)).performClick()
        search.assertIsFocused()
        assertEquals("", query.value)
        assertEquals(1, resets)
        onNodeWithTag("close_search").performClick()
        search.assertDoesNotExist()
    }

    @Test
    fun profileKeepsAReadableColumnOnDesktop() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalLocalizeHelper provides strings, LocalDensity provides Density(1f)) {
                MaterialTheme {
                    Box(Modifier.size(960.dp, 600.dp).testTag("preview")) { ProfilePreview() }
                }
            }
        }
        snapshot("profile-desktop", 960, 600)
        val column = onAllNodes(hasScrollToIndexAction()).onFirst().getUnclippedBoundsInRoot()
        assertEquals(720.dp, column.right - column.left)
        assertEquals(480.dp, (column.left + column.right) / 2)
    }

    @Test
    fun profileActionsWithLargeTextAndRtl() = runComposeUiTest {
        showPage(null, dark = true, rtl = true, fontScale = 1.35f) { ProfilePreview() }
        onNodeWithText("Guest Reader").assertIsDisplayed()
        snapshot("profile-dark-rtl")
    }

    @Test
    fun guestProfileAndLocalCovers() = runComposeUiTest {
        showPage(null) { ProfilePreview() }
        onNodeWithText("Guest Reader").assertIsDisplayed()
        snapshot("profile")
        onAllNodes(hasScrollToIndexAction()).onFirst().performScrollToIndex(4)
        onNodeWithText("Daylight").assertIsDisplayed()
        snapshot("profile-books")
    }

    @Test
    fun translationOverThePage() = runComposeUiTest {
        showPage(null, dark = true) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                ReadingPreview(expanded = false)
                TranslationProgressIndicator(
                    isVisible = true,
                    progress = { 0.42f },
                    engineName = { "Local translation" },
                    onCancel = {},
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        onNodeWithText("42%").assertIsDisplayed()
        val frame = snapshot("reader-translation").toPixelMap()
        val brightest = (70..280).maxOf { x -> (322..331).maxOf { y -> frame[x, y].red } }
        assertTrue(brightest < 0.22f, "Chapter text shows through the translation panel ($brightest)")
    }

    @Test
    fun newChaptersInUpdates() = runComposeUiTest {
        showPage(AppTab.Updates) { UpdatesPreview(selecting = false) }
        val first = onNodeWithText("The Glass Harbour").assertIsDisplayed()
        assertTrue(first.getUnclippedBoundsInRoot().top < 150.dp, "Show chapters below one date heading")
        onNodeWithText("4", useUnmergedTree = true).assertIsDisplayed()
        snapshot("updates")
    }

    @Test
    fun selectingUpdatesInDarkMode() = runComposeUiTest {
        showPage(AppTab.Updates, dark = true) { UpdatesPreview(selecting = true) }
        val read = onNodeWithContentDescription(strings.localize(Res.string.mark_as_read)).assertIsDisplayed()
        assertTrue(read.getUnclippedBoundsInRoot().bottom <= 684.dp)
        snapshot("updates-selection")
    }

    @Test
    fun sourceControls() = runComposeUiTest {
        showPage(AppTab.Extensions) { SourcesPreview() }
        onNodeWithText(strings.localize(Res.string.installed)).assertIsSelected()
        onNodeWithText("125").assertIsDisplayed()
        snapshot("sources")
    }

    private fun ComposeUiTest.showPage(
        selected: AppTab?,
        dark: Boolean = false,
        rtl: Boolean = false,
        fontScale: Float = 1f,
        desktop: Boolean = false,
        content: @Composable () -> Unit
    ) {
        setContent {
            CompositionLocalProvider(
                LocalLocalizeHelper provides strings,
                LocalDensity provides Density(1f, fontScale),
                LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                val colors = if (dark) darkColorScheme() else lightColorScheme()
                AppColors(
                    materialColors = colors,
                    extraColors = ExtraColors(colors.surface.toDomainColor(), colors.onSurface.toDomainColor()),
                    typography = MaterialTheme.typography,
                    shape = MaterialTheme.shapes
                ) {
                    val size = if (desktop) Modifier.size(960.dp, 600.dp) else Modifier.size(360.dp, 760.dp)
                    Row(size.testTag("preview").background(colors.surface)) {
                        if (desktop && selected != null) {
                            Material3NavigationRail {
                                AppTab.entries.forEach { tab ->
                                    ModernNavigationRailItem(tab == selected, {}, tab.icon, tab.title)
                                }
                            }
                        }
                        Scaffold(
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            bottomBar = {
                                if (!desktop && selected != null) {
                                    ModernBottomNavigationBar {
                                        AppTab.entries.forEach { tab ->
                                            ModernNavigationItem(tab == selected, {}, tab.icon, tab.title)
                                        }
                                    }
                                }
                            }
                        ) { insets ->
                            HomeTabViewport(insets, content = content)
                        }
                    }
                }
            }
        }
    }

    private fun ComposeUiTest.snapshot(name: String, width: Int = 360, height: Int = 760): ImageBitmap {
        val bitmap = onNodeWithTag("preview").captureToImage()
        assertEquals(width, bitmap.width)
        assertEquals(height, bitmap.height)
        val output = Path("build/reports/compose-ui", "$name.png")
        output.parent.createDirectories()
        Image.makeFromBitmap(bitmap.asSkiaBitmap()).use { image ->
            requireNotNull(image.encodeToData()).use { data ->
                val bytes = data.bytes
                if (!output.exists() || !bytes.contentEquals(output.readBytes())) output.writeBytes(bytes)
            }
        }
        return bitmap
    }
}
