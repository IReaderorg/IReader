package ireader.domain.usersource.importer

import ireader.domain.usecases.local.book_usecases.getBaseUrl

class ChapterRange private constructor(
    private val pattern: String,
    val numbers: IntRange,
) {
    fun url(number: Int): String = pattern.replace("{n}", number.toString())

    companion object {
        const val MAX_CHAPTERS = 500
        private val httpUrl = Regex("""https?://[^/\s?#@{}]+/[^\s#]*""", RegexOption.IGNORE_CASE)

        fun parse(pattern: String, start: Int, end: Int): ChapterRange? {
            if (start < 0 || end < start || end - start >= MAX_CHAPTERS) return null
            val normalized = pattern.trim().replace("%s", "{n}")
            if (!httpUrl.matches(normalized) || normalized.split("{n}").size != 2) return null
            val range = ChapterRange(normalized, start..end)
            if (getBaseUrl(range.url(start)).isBlank()) return null
            return range
        }
    }
}
