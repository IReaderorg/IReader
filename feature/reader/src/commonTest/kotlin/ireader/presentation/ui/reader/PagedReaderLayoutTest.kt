package ireader.presentation.ui.reader

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import ireader.domain.preferences.prefs.ReadingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PagedReaderLayoutTest {
    @Test
    fun onlyScrollingModesApplyMarginsOutsideThePage() {
        val margins = PaddingValues(start = 15.dp, top = 16.dp, end = 20.dp, bottom = 18.dp)
        assertEquals(PaddingValues(0.dp), readerViewportPadding(ReadingMode.Page, margins))
        assertEquals(margins, readerViewportPadding(ReadingMode.Continues, margins))
        assertEquals(margins, readerViewportPadding(ReadingMode.InfiniteScroll, margins))
    }


    @Test
    fun `bottom system inset reduces usable paged content height`() {
        val withoutInset = pagedContentUsableHeightPx(
            screenHeightPx = 1920,
            topMarginDp = 12,
            bottomMarginDp = 12,
            topInsetDp = 0.dp,
            bottomInsetDp = 0.dp,
            density = 2f,
        )
        val withInset = pagedContentUsableHeightPx(
            screenHeightPx = 1920,
            topMarginDp = 12,
            bottomMarginDp = 12,
            topInsetDp = 0.dp,
            bottomInsetDp = 24.dp,
            density = 2f,
        )

        assertTrue(withInset < withoutInset)
        assertEquals(expected = 48, actual = withoutInset - withInset)
    }

    @Test
    fun `top system inset reduces usable paged content height`() {
        val withoutInset = pagedContentUsableHeightPx(
            screenHeightPx = 1920,
            topMarginDp = 12,
            bottomMarginDp = 12,
            topInsetDp = 0.dp,
            bottomInsetDp = 0.dp,
            density = 2f,
        )
        val withInset = pagedContentUsableHeightPx(
            screenHeightPx = 1920,
            topMarginDp = 12,
            bottomMarginDp = 12,
            topInsetDp = 28.dp,
            bottomInsetDp = 0.dp,
            density = 2f,
        )

        assertEquals(expected = 56, actual = withoutInset - withInset)
    }

    @Test
    fun `immersive paged layout has no top or bottom system padding`() {
        assertEquals(
            PagedLayoutInsets(0.dp, 0.dp),
            pagedLayoutInsets(
                immersiveMode = true,
                liveTop = 28.dp,
                liveBottom = 24.dp,
            ),
        )
    }

    @Test
    fun `non immersive paged layout keeps live system bar insets`() {
        val live = PagedLayoutInsets(28.dp, 24.dp)

        assertEquals(
            live,
            pagedLayoutInsets(
                immersiveMode = false,
                liveTop = live.top,
                liveBottom = live.bottom,
            ),
        )
    }

    @Test
    fun `repaginate when the resolved font changes line width at the same height`() {
        assertTrue(fontMetricsKeyChanged(previous = IntSize(45, 42), current = IntSize(50, 42)))
        assertTrue(fontMetricsKeyChanged(previous = IntSize(50, 42), current = IntSize(50, 38)))
        assertTrue(fontMetricsKeyChanged(previous = IntSize(50, 38), current = IntSize(50, 38)).not())
    }

    @Test
    fun `footer stays pinned to bottom of page slot`() {
        assertEquals(expected = 960, actual = pagedFooterTop(1000, 40))
        assertEquals(expected = 0, actual = pagedFooterTop(100, 140))
    }

    @Test
    fun `usable height never collapses below minimum`() {
        val usable = pagedContentUsableHeightPx(
            screenHeightPx = 100,
            topMarginDp = 12,
            bottomMarginDp = 12,
            topInsetDp = 28.dp,
            bottomInsetDp = 48.dp,
            density = 2f,
        )

        assertEquals(expected = 200, actual = usable)
    }
}
