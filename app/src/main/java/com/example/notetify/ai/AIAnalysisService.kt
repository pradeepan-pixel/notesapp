package com.example.notetify.ai

import com.example.notetify.data.model.AiSuggestions

/**
 * Lightweight text-analysis helpers that do **not** depend on ML-Kit.
 * They use simple heuristics so the app remains fully offline/local-only.
 */
class AIAnalysisService {

    suspend fun analyzeText(content: String): AiSuggestions {
        val suggestedTitle = generateTitle(content)
        val summary = generateSummary(content)
        val todoItems = extractTodoItems(content)
        val keywords = extractKeywords(content)
    return AiSuggestions(
            suggestedTitle = suggestedTitle,
            summary = summary,
            todoItems = todoItems,
            keywords = keywords
        )
    }

    /** Very naive sentiment detection by keyword count. */
    fun detectSentiment(content: String): String {
        val positiveWords = listOf("good", "great", "excellent", "amazing", "wonderful", "happy", "love", "best", "awesome", "fantastic")
        val negativeWords = listOf("bad", "terrible", "awful", "hate", "worst", "sad", "angry", "frustrated", "disappointed", "horrible")
        val words = content.lowercase().split("\\s+".toRegex())
        val pos = words.count { it in positiveWords }
        val neg = words.count { it in negativeWords }
        return when {
            pos > neg -> "Positive"
            neg > pos -> "Negative"
            else -> "Neutral"
        }
    }

    /**
     * Language detection previously used ML-Kit. For a local-only build we
     * simply return "Unknown". You can integrate a cloud API later if needed.
     */
    suspend fun detectLanguage(text: String): String = "Unknown"

    private fun generateTitle(content: String): String {
        val firstSentence = content.split(". ", "! ", "? ").firstOrNull()?.trim().orEmpty()
        return if (firstSentence.length > 50) firstSentence.take(47) + "..." else firstSentence.ifBlank { "Untitled Note" }
    }

    private fun generateSummary(content: String): String {
        val sentences = content.split(". ", "! ", "? ")
        return when {
            sentences.size <= 2 -> content
            sentences.size <= 5 -> sentences.take(2).joinToString(". ") + "."
            else -> sentences.take(3).joinToString(". ") + "..."
        }
    }

    private fun extractTodoItems(content: String): List<String> {
        val patterns = listOf(
            "(?i)todo:?\\s*(.+)".toRegex(),
            "(?i)task:?\\s*(.+)".toRegex(),
            "(?i)remember to\\s*(.+)".toRegex(),
            "(?i)need to\\s*(.+)".toRegex(),
            "(?i)must\\s*(.+)".toRegex(),
            "(?i)should\\s*(.+)".toRegex(),
            "[-*]\\s*(.+)".toRegex(),
            "\\d+\\.\\s*(.+)".toRegex()
        )
        return content.lines().mapNotNull { line ->
            patterns.firstNotNullOfOrNull { it.find(line.trim())?.groupValues?.get(1)?.trim() }
        }.filter { it.length > 3 }.distinct().take(10)
    }

    private fun extractKeywords(content: String): List<String> {
        val stopWords = setOf("the", "and", "for", "with", "that", "this", "have", "from", "would", "could", "there", "their", "about")
        val words = content.lowercase().replace("[^a-zA-Z\\s]".toRegex(), "").split("\\s+").filter { it.length > 3 && it !in stopWords }
        return words.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(10).map { it.key }
    }
}