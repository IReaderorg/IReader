package ireader.presentation.ui.core.coil

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import ireader.domain.models.BookCover
import ireader.domain.models.entities.Book
import ireader.domain.models.entities.HistoryWithRelations
import ireader.domain.models.entities.UpdatesWithRelations

@Composable
fun rememberBookCover(manga: Book): BookCover {
    return remember(manga) {
        BookCover.from(manga)
    }
}

@Composable
fun rememberBookCover(history: HistoryWithRelations): BookCover {
    return remember(history.coverData) {
        BookCover.from(history)
    }
}

@Composable
fun rememberBookCover(manga: UpdatesWithRelations): BookCover {
    return remember(manga.coverData) {
        BookCover.from(manga)
    }
}
