package ireader.presentation.ui.book.viewmodel

import ireader.domain.models.entities.Book

/** Source searches can compete with the first chapter request for the same host. */
internal suspend fun loadInitialBookContent(
    book: Book,
    needsRemoteFetch: Boolean,
    fetchDetails: suspend (Book) -> Book,
    fetchChapters: suspend (Book) -> Unit,
    loadRecommendations: (Book) -> Unit,
) {
    val resolved = if (needsRemoteFetch && book.lastUpdate < 1L) fetchDetails(book) else book
    if (needsRemoteFetch) fetchChapters(resolved)
    loadRecommendations(resolved)
}
