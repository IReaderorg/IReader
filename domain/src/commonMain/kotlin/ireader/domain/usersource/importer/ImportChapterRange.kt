package ireader.domain.usersource.importer

/**
 * Pure domain contract for importing a fixed chapter URL range as a local book.
 * Ktor-backed implementation lives in `:data` (`ireader.data.usersource.ImportChapterRangeImpl`).
 */
interface ImportChapterRange {
    enum class Result { SAVED, DUPLICATE, NO_CONTENT, TOO_LARGE, REQUEST_FAILED }

    suspend operator fun invoke(
        title: String,
        range: ChapterRange,
        selector: String,
        chapterLabel: String,
        onChapter: (Int) -> Unit,
    ): Result
}
