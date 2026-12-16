package ireader.domain.services.characterart

import ireader.domain.usecases.translate.TranslationEnginesManager

/**
 * Generates image prompts from chapter text using the configured translation engine.
 * Lives in `:domain` since it only depends on `TranslationEnginesManager`.
 */
class ChapterArtPromptGenerator(
    private val translationEnginesManager: TranslationEnginesManager
) {
    companion object {
        private const val MAX_INPUT_CHARS = 15000

        private val SYSTEM_PROMPT = """
You are an expert at analyzing novel chapters and creating detailed image generation prompts.

Your task:
1. Read the chapter text provided
2. Identify the most visually interesting element - either:
   - A character's appearance (face, clothing, distinctive features)
   - A dramatic scene or moment
   - A setting or location
3. Generate a detailed image prompt suitable for AI image generation

Rules:
- Focus on VISUAL details only
- Be specific about colors, lighting, mood, style
- Include art style suggestions (digital art, anime, realistic, etc.)
- Keep the prompt under 200 words
- Do NOT include any dialogue or text in the prompt
- Make it suitable for character portrait or scene illustration

Output format:
Return ONLY the image prompt, nothing else. No explanations, no prefixes.
        """.trimIndent()
    }

    fun cleanChapterText(rawText: String): String {
        var text = rawText
        text = text.replace(Regex("^Chapter\\s*\\d+[:\\s]*", RegexOption.IGNORE_CASE), "")
        text = text.replace(Regex("^Part\\s*\\d+[:\\s]*", RegexOption.IGNORE_CASE), "")
        text = text.replace(Regex("\\s{3,}"), "\n\n")
        text = text.replace(Regex("https?://\\S+"), "")
        text = text.replace(Regex("(?s)\\[A/N:.*?\\]"), "")
        text = text.replace(Regex("(?s)\\(Author's Note:.*?\\)"), "")
        text = text.replace(Regex("(?s)\\[TL:.*?\\]"), "")
        text = text.replace(Regex("(?s)\\[TN:.*?\\]"), "")
        text = text.trim()
        if (text.length > MAX_INPUT_CHARS) {
            val firstPart = text.take(MAX_INPUT_CHARS / 2)
            val lastPart = text.takeLast(MAX_INPUT_CHARS / 2)
            text = "$firstPart\n\n[...]\n\n$lastPart"
        }
        return text
    }

    suspend fun generateImagePrompt(
        chapterText: String,
        bookTitle: String,
        chapterTitle: String,
        preferredFocus: PromptFocus = PromptFocus.AUTO
    ): Result<GeneratedPromptResult> {
        val cleanedText = cleanChapterText(chapterText)
        if (cleanedText.length < 100) {
            return Result.failure(Exception("Chapter text is too short to analyze"))
        }

        val focusInstruction = when (preferredFocus) {
            PromptFocus.CHARACTER -> "Focus on describing a CHARACTER from this chapter."
            PromptFocus.SCENE -> "Focus on describing a SCENE or MOMENT from this chapter."
            PromptFocus.SETTING -> "Focus on describing the SETTING or LOCATION from this chapter."
            PromptFocus.AUTO -> "Choose the most visually interesting element (character, scene, or setting)."
        }

        val userPrompt = """
Book: "$bookTitle"
Chapter: "$chapterTitle"

$focusInstruction

Chapter text:
---
$cleanedText
---

Generate an image prompt based on this chapter.
        """.trimIndent()

        return try {
            val result = translationEnginesManager.generateContent(
                systemPrompt = SYSTEM_PROMPT,
                userPrompt = userPrompt,
                temperature = 0.7f,
                maxTokens = 500
            )
            result.map { generatedPrompt ->
                GeneratedPromptResult(
                    imagePrompt = generatedPrompt.trim(),
                    bookTitle = bookTitle,
                    chapterTitle = chapterTitle,
                    focus = preferredFocus
                )
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

enum class PromptFocus {
    AUTO,
    CHARACTER,
    SCENE,
    SETTING
}

data class GeneratedPromptResult(
    val imagePrompt: String,
    val bookTitle: String,
    val chapterTitle: String,
    val focus: PromptFocus
)
