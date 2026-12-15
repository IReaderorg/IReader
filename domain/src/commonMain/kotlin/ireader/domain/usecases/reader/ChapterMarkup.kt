package ireader.domain.usecases.reader

// Only known HTML tags with optional attributes. A novel's <Status Window> is text.
internal val CHAPTER_HTML_TAG = Regex(
    """</?(a|b|i|u|s|p|em|strong|span|div|font|sup|sub|small|big|mark|del|ins|strike|code|pre|br|hr|img|h[1-6]|ul|ol|li|blockquote|center|section|article|table|tr|td|th|tbody|thead)""" +
        """(?:\s+[\w:-]+\s*=\s*(?:"[^"]*"|'[^']*'|[^\s>]+))*\s*/?>""",
    RegexOption.IGNORE_CASE
)

internal fun splitChapterParagraphs(text: String): List<String> =
    text.replace(CHAPTER_HTML_TAG) { tag ->
        when (tag.groupValues[1].lowercase()) {
            "p", "br" -> "\n"
            else -> ""
        }
    }
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .lines()
        .map { it.trim() }
        .filter { it.isNotBlank() }
