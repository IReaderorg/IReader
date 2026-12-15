package ireader.domain.usecases.reader

import ireader.core.prefs.Preference
import ireader.core.prefs.PreferenceStore
import ireader.domain.data.repository.TextReplacementRepository
import ireader.domain.models.entities.TextReplacement
import ireader.domain.preferences.prefs.ReaderPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.KSerializer
import kotlinx.serialization.modules.SerializersModule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for TextReplacementUseCase focusing on:
 * - Issue #10: runBlocking in suspend context should be removed
 * - Issue #17: Regex detection logic duplication should be extracted
 */
class TextReplacementUseCaseTest {

    private class MockPreferenceStore : PreferenceStore {
        private val values = mutableMapOf<String, Any>()

        override fun getString(key: String, defaultValue: String): Preference<String> =
            SimplePreference(key, defaultValue, values)

        override fun getLong(key: String, defaultValue: Long): Preference<Long> =
            SimplePreference(key, defaultValue, values)

        override fun getInt(key: String, defaultValue: Int): Preference<Int> =
            SimplePreference(key, defaultValue, values)

        override fun getFloat(key: String, defaultValue: Float): Preference<Float> =
            SimplePreference(key, defaultValue, values)

        override fun getBoolean(key: String, defaultValue: Boolean): Preference<Boolean> =
            SimplePreference(key, defaultValue, values)

        override fun getStringSet(key: String, defaultValue: Set<String>): Preference<Set<String>> =
            SimplePreference(key, defaultValue, values)

        override fun <T> getObject(
            key: String,
            defaultValue: T,
            serializer: (T) -> String,
            deserializer: (String) -> T
        ): Preference<T> =
            SimplePreference(key, defaultValue, values)

        override fun <T> getJsonObject(
            key: String,
            defaultValue: T,
            serializer: KSerializer<T>,
            serializersModule: SerializersModule
        ): Preference<T> =
            SimplePreference(key, defaultValue, values)
    }

    private class SimplePreference<T>(
        private val key: String,
        private val defaultValue: T,
        private val values: MutableMap<String, Any>
    ) : Preference<T> {
        @Suppress("UNCHECKED_CAST")
        override fun get(): T = values[key] as? T ?: defaultValue
        override fun set(value: T) { values[key] = value as Any }
        override fun isSet(): Boolean = values.containsKey(key)
        override fun delete() { values.remove(key) }
        override fun defaultValue(): T = defaultValue
        override fun key(): String = key
        override fun changes(): Flow<T> = MutableStateFlow(get())
        override fun stateIn(scope: CoroutineScope): StateFlow<T> = MutableStateFlow(get())
    }

    private class FakeTextReplacementRepository : TextReplacementRepository {
        var replacements: List<TextReplacement> = emptyList()
        var enabledGlobalReplacements: List<TextReplacement> = emptyList()
        var enabledBookReplacements: Map<Long, List<TextReplacement>> = emptyMap()

        override fun getGlobalReplacements(): Flow<List<TextReplacement>> = flowOf(replacements)

        override fun getReplacementsForBook(bookId: Long): Flow<List<TextReplacement>> =
            flowOf(replacements.filter { it.bookId == bookId })

        override suspend fun getEnabledGlobalReplacements(): List<TextReplacement> =
            enabledGlobalReplacements

        override suspend fun getEnabledReplacementsForBook(bookId: Long): List<TextReplacement> =
            enabledBookReplacements[bookId] ?: emptyList()

        override fun getBookSpecificReplacements(bookId: Long): Flow<List<TextReplacement>> =
            flowOf(replacements.filter { it.bookId == bookId })

        override suspend fun getReplacementById(id: Long): TextReplacement? =
            replacements.find { it.id == id }

        override suspend fun insert(replacement: TextReplacement): Long = 1L

        override suspend fun insertWithId(replacement: TextReplacement) {}

        override suspend fun update(replacement: TextReplacement) {}

        override suspend fun toggleEnabled(id: Long) {}

        override suspend fun delete(id: Long) {}

        override suspend fun deleteBookReplacements(bookId: Long) {}

        override suspend fun countReplacements(): Long = replacements.size.toLong()

        override suspend fun countEnabledReplacements(): Long =
            replacements.count { it.enabled }.toLong()
    }

    private val preferenceStore = MockPreferenceStore()
    private val readerPreferences = ReaderPreferences(preferenceStore)

    // Test for Issue #10: getEnabledReplacements should be suspend, not use runBlocking
    @Test
    fun `getEnabledReplacements should work in suspend context without blocking`() = runTest {
        // Arrange
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Test",
                findText = "old",
                replaceText = "new",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        // Act - This should work in suspend context
        val result = useCase.applyReplacementsToText("old text", bookId = null)

        // Assert
        assertEquals("new text", result)
    }

    // Test for Issue #17: Regex detection logic should be extracted to helper
    @Test
    fun `isRegexPattern helper should detect regex metacharacters`() = runTest {
        // Arrange
        val repository = FakeTextReplacementRepository()
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        // Test with regex pattern
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Regex test",
                findText = "test.*pattern",
                replaceText = "replaced",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )

        // Act
        val result = useCase.applyReplacementsToText("test some pattern here", bookId = null)

        // Assert
        assertTrue(result.contains("replaced"))
    }

    @Test
    fun `isRegexPattern helper should handle literal strings`() = runTest {
        // Arrange
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Literal test",
                findText = "simple",
                replaceText = "replaced",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        // Act
        val result = useCase.applyReplacementsToText("simple text", bookId = null)

        // Assert
        assertEquals("replaced text", result)
    }

    @Test
    fun `literal replacement matches across different whitespace`() {
        val useCase = TextReplacementUseCase(readerPreferences, null)

        assertEquals(" here", useCase.testReplacement("Read  more here", "Read more", ""))
        assertEquals(" here", useCase.testReplacement("Read\tmore here", "Read more", ""))
        assertEquals("a.b+c  d", useCase.testReplacement("a.b+c  d", "x y", ""))
    }

    @Test
    fun `testReplacement should use same regex detection logic`() {
        // Arrange
        val useCase = TextReplacementUseCase(readerPreferences, null)

        // Act - Test with regex
        val regexResult = useCase.testReplacement(
            text = "test123pattern",
            findText = "test\\d+pattern",
            replaceText = "replaced",
            caseSensitive = false
        )

        // Act - Test with literal
        val literalResult = useCase.testReplacement(
            text = "simple text",
            findText = "simple",
            replaceText = "replaced",
            caseSensitive = false
        )

        // Assert
        assertEquals("replaced", regexResult)
        assertEquals("replaced text", literalResult)
    }

    @Test
    fun `literal strings with metacharacters should not be treated as regex`() = runTest {
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Mr dot",
                findText = "Mr.",
                replaceText = "Mister",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            ),
            TextReplacement(
                id = 2,
                name = "Brackets",
                findText = "[Audio]",
                replaceText = "",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            ),
            TextReplacement(
                id = 3,
                name = "Dollar",
                findText = "$100",
                replaceText = "100 dollars",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            ),
            TextReplacement(
                id = 4,
                name = "Question mark",
                findText = "Why?",
                replaceText = "Because",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        // 1. "Mr." should match literally "Mr." and NOT "Mr " or "MrX"
        val mrResult = useCase.applyReplacementsToText("Mr. Smith and Mr Jones", bookId = null)
        assertEquals("Mister Smith and Mr Jones", mrResult)

        // 2. "[Audio]" should match literally "[Audio]" and NOT each letter A, u, d, i, o
        val audioResult = useCase.applyReplacementsToText("[Audio] Introduction to audio", bookId = null)
        assertEquals(" Introduction to audio", audioResult)

        // 3. "$100" should match literally "$100" (in regex, $ matches end of line and would fail)
        val dollarResult = useCase.applyReplacementsToText("Price is $100 today", bookId = null)
        assertEquals("Price is 100 dollars today", dollarResult)

        // 4. "Why?" should match literally "Why?" and NOT match "Wh"
        val whyResult = useCase.applyReplacementsToText("Why? Not Wh", bookId = null)
        assertEquals("Because Not Wh", whyResult)
    }

    @Test
    fun `explicit regex pattern with slash delimiters should be evaluated as regex`() = runTest {
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Slash Regex",
                findText = "/chapter\\s+\\d+/i",
                replaceText = "[CH]",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        val result = useCase.applyReplacementsToText("Welcome to Chapter 42 now", bookId = null)
        assertEquals("Welcome to [CH] now", result)
    }

    @Test
    fun `invalidateCache should clear prepared replacement cache`() = runTest {
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Rule 1",
                findText = "alpha",
                replaceText = "beta",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        val initial = useCase.applyReplacementsToText("alpha text", bookId = null)
        assertEquals("beta text", initial)

        // Update repository rules and invalidate cache
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Rule 1",
                findText = "alpha",
                replaceText = "gamma",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
        useCase.invalidateCache()

        val updated = useCase.applyReplacementsToText("alpha text", bookId = null)
        assertEquals("gamma text", updated)
    }

    @Test
    fun `applyReplacementsToPages should apply precompiled rules across all pages`() = runTest {
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Dr title",
                findText = "Dr.",
                replaceText = "Doctor",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            ),
            TextReplacement(
                id = 2,
                name = "Remove watermarks",
                findText = ".*Read more at.*",
                replaceText = "",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        val pages = listOf(
            ireader.core.source.model.Text("Dr. John went to the clinic."),
            ireader.core.source.model.Text("Read more at website.com"),
            ireader.core.source.model.Text("Dr. Smith said hello.")
        )

        val processedPages = useCase.applyReplacementsToPages(pages, bookId = null)
        assertEquals(2, processedPages.size)
        assertEquals("Doctor John went to the clinic.", (processedPages[0] as ireader.core.source.model.Text).text)
        assertEquals("Doctor Smith said hello.", (processedPages[1] as ireader.core.source.model.Text).text)
    }

    @Test
    fun `applyReplacementsToStrings drops blank paragraphs after replacement`() = runTest {
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Remove boilerplate",
                findText = "Comment Rules",
                replaceText = "",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        val paragraphs = listOf(
            "First valid paragraph.",
            "Comment Rules",
            "Second valid paragraph."
        )

        val result = useCase.applyReplacementsToStrings(paragraphs, bookId = null)
        assertEquals(listOf("First valid paragraph.", "Second valid paragraph."), result)
    }

    @Test
    fun `multi-line literal pattern is split into per-line rules matching separate paragraphs`() = runTest {
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Remove multiline commenting rules",
                findText = "Comment Rules\nBe respectful to others\nNo spamming",
                replaceText = "",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        val paragraphs = listOf(
            "Chapter 1: The Beginning",
            "Comment Rules",
            "Be respectful to others",
            "No spamming",
            "The story continues here."
        )

        val result = useCase.applyReplacementsToStrings(paragraphs, bookId = null)
        assertEquals(listOf("Chapter 1: The Beginning", "The story continues here."), result)
    }

    @Test
    fun `book-specific replacements are applied when bookId is supplied`() = runTest {
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = emptyList()
        repository.enabledBookReplacements = mapOf(
            42L to listOf(
                TextReplacement(
                    id = 1,
                    bookId = 42L,
                    name = "Book 42 Rule",
                    findText = "FreeWebNovel Notice",
                    replaceText = "",
                    enabled = true,
                    createdAt = 0L,
                    updatedAt = 0L
                )
            )
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        val paragraphs = listOf("FreeWebNovel Notice", "Normal paragraph")

        // Without bookId, replacement is not applied
        val withoutBookId = useCase.applyReplacementsToStrings(paragraphs, bookId = null)
        assertEquals(listOf("FreeWebNovel Notice", "Normal paragraph"), withoutBookId)

        // With bookId = 42, replacement is applied and empty paragraph is dropped
        val withBookId = useCase.applyReplacementsToStrings(paragraphs, bookId = 42L)
        assertEquals(listOf("Normal paragraph"), withBookId)
    }

    @Test
    fun `should match text containing non-breaking spaces and nbsp`() = runTest {
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Webnovel Notice",
                findText = "Free Webnovel Comments",
                replaceText = "",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        // Text with \u00A0 (Unicode non-breaking space)
        val textWithNbspChar = "Free\u00A0Webnovel\u00A0Comments"
        val result1 = useCase.applyReplacementsToText(textWithNbspChar)
        assertEquals("", result1)

        // Text with &nbsp; HTML entity
        val textWithNbspEntity = "Free&nbsp;Webnovel&nbsp;Comments"
        val result2 = useCase.applyReplacementsToText(textWithNbspEntity)
        assertEquals("", result2)

        // As a page: page should be dropped if it becomes blank
        val pages = listOf(
            ireader.core.source.model.Text("Free\u00A0Webnovel\u00A0Comments"),
            ireader.core.source.model.Text("Chapter content starts here.")
        )
        val processedPages = useCase.applyReplacementsToPages(pages)
        assertEquals(1, processedPages.size)
        assertEquals("Chapter content starts here.", (processedPages[0] as ireader.core.source.model.Text).text)
    }

    @Test
    fun `should match text containing HTML entities like quot and apos`() = runTest {
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Apostrophe rule",
                findText = "It's a test \"quote\"",
                replaceText = "Replaced",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        val textWithEntities = "It&#39;s a test &quot;quote&quot;"
        val result = useCase.applyReplacementsToText(textWithEntities)
        assertEquals("Replaced", result)
    }

    @Test
    fun `should match CRLF line endings when pattern has LF`() = runTest {
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Multiline notice",
                findText = "Line 1\nLine 2",
                replaceText = "",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        val textWithCrlf = "Line 1\r\nLine 2"
        val result = useCase.applyReplacementsToText(textWithCrlf)
        assertEquals("", result)
    }

    @Test
    fun `an unrelated replacement preserves standalone status messages`() = runTest {
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(id = 1, name = "Names", findText = "Alice", replaceText = "Ally",
                enabled = true, createdAt = 0L, updatedAt = 0L)
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)
        val lines = listOf("[Level up]", "<Status Window>", "<p><Power: 10></p>", "<Skill: Fireball>")
        assertEquals(lines, useCase.applyReplacementsToStrings(lines))
        val pages = lines.map { ireader.core.source.model.Text(it) }
        assertEquals(lines, useCase.applyReplacementsToPages(pages).map { (it as ireader.core.source.model.Text).text })
    }

    @Test
    fun `applyReplacementsToPages should drop page when text becomes effectively blank with leftover HTML tags`() = runTest {
        val repository = FakeTextReplacementRepository()
        repository.enabledGlobalReplacements = listOf(
            TextReplacement(
                id = 1,
                name = "Comment rule",
                findText = "Please follow commenting rules",
                replaceText = "",
                enabled = true,
                createdAt = 0L,
                updatedAt = 0L
            )
        )
        val useCase = TextReplacementUseCase(readerPreferences, repository)

        // Old fetched chapters might wrap text in <p> or <div> tags
        val pages = listOf(
            ireader.core.source.model.Text("<p>Please follow commenting rules</p>"),
            ireader.core.source.model.Text("<div class=\"comment-notice\">Please follow commenting rules</div>"),
            ireader.core.source.model.Text("<p>Story paragraph here.</p>")
        )
        val processed = useCase.applyReplacementsToPages(pages)
        assertEquals(1, processed.size)
        assertEquals("<p>Story paragraph here.</p>", (processed[0] as ireader.core.source.model.Text).text)
    }
}

