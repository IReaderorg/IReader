package ireader.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import ireader.presentation.ui.component.list.BookViewportEffects
import ireader.presentation.ui.component.list.isScrolledToTheEnd
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class BookViewportTest {
    @Test
    fun aFullRowAtTheEdgeOfTheViewportIsNotTheEndOfTheCatalog() = runComposeUiTest {
        val list = LazyListState()
        val grid = LazyGridState()
        setContent {
            Column {
                LazyColumn(Modifier.testTag("list").size(200.dp), state = list) {
                    items(30) { Box(Modifier.size(50.dp)) }
                }
                LazyVerticalGrid(GridCells.Fixed(2), Modifier.testTag("grid").size(200.dp), state = grid) {
                    items(30) { Box(Modifier.size(50.dp)) }
                }
            }
        }
        waitForIdle()
        assertFalse(list.isScrolledToTheEnd(itemCount = 30), "Only four of thirty books fit")
        assertFalse(grid.isScrolledToTheEnd(itemCount = 30), "Only four of fifteen rows fit")
        onNodeWithTag("list").performScrollToIndex(29)
        onNodeWithTag("grid").performScrollToIndex(29)
        waitForIdle()
        assertTrue(list.isScrolledToTheEnd(itemCount = 30))
        assertTrue(grid.isScrolledToTheEnd(itemCount = 30))
    }

    @Test
    fun onlyTheActiveLayoutSavesAndLoadsOncePerPage() = runComposeUiTest {
        val list = LazyListState()
        val grid = LazyGridState()
        val listMode = mutableStateOf(true)
        val count = mutableIntStateOf(30)
        val positions = mutableListOf<Int>()
        val loads = mutableListOf<Int>()
        setContent {
            BookViewportEffects(
                list = list,
                grid = grid,
                isList = listMode.value,
                itemCount = count.intValue,
                onPosition = { index, _ -> positions.add(index) },
                onLoadMore = { loads.add(count.intValue) },
            )
            Column {
                LazyColumn(Modifier.testTag("list").size(200.dp), state = list) {
                    items(count.intValue) { Box(Modifier.size(50.dp)) }
                }
                LazyVerticalGrid(GridCells.Fixed(2), Modifier.testTag("grid").size(200.dp), state = grid) {
                    items(count.intValue) { Box(Modifier.size(50.dp)) }
                }
            }
        }
        onNodeWithTag("grid").performScrollToIndex(29)
        onNodeWithTag("list").performScrollToIndex(10)
        waitForIdle()
        assertEquals(10, positions.last())
        assertTrue(loads.isEmpty())
        listMode.value = false
        waitForIdle()
        assertEquals(listOf(30), loads)
        onNodeWithTag("grid").performScrollToIndex(5)
        onNodeWithTag("grid").performScrollToIndex(29)
        waitForIdle()
        assertEquals(listOf(30), loads)
        count.intValue = 60
        waitForIdle()
        assertEquals(listOf(30), loads)
        onNodeWithTag("grid").performScrollToIndex(59)
        waitForIdle()
        assertEquals(listOf(30, 60), loads)
    }
}
