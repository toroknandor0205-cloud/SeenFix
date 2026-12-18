package com.seenfix.app.analysis

import com.seenfix.app.data.model.AnalysisResult
import com.seenfix.app.data.model.AnalysisSource
import com.seenfix.app.data.model.Rating
import java.util.UUID
import kotlin.math.roundToInt

/**
 * Local heuristic analyzer — works offline without API keys.
 * Evaluates communication quality using linguistic signals.
 * Not a substitute for a full LLM, but produces structured, non-random ratings.
 */
class LocalHeuristicAnalyzer : MessageAnalyzer {

    override suspend fun analyze(
        message: String,
        conversationContext: List<String>,
        isOutgoing: Boolean,
        source: AnalysisSource
    ): AnalysisResult {
        val text = message.trim()
        if (text.isBlank()) {
            return AnalysisResult(
                id = UUID.randomUUID().toString(),
                originalMessage = message,
                rating = Rating.BOOK,
                score = 50,
                reasoning = "Empty or whitespace-only message.",
                isOutgoing = isOutgoing,
                confidence = 0.3f,
                source = source
            )
        }

        var score = 55.0
        val strengths = mutableListOf<String>()
        val weaknesses = mutableListOf<String>()

        // Length heuristics
        when {
            text.length in 20..180 -> {
                score += 8
                strengths.add("Appropriate length")
            }
            text.length < 8 -> {
                score -= 6
                weaknesses.add("Very short — may lack clarity")
            }
            text.length > 400 -> {
                score -= 8
                weaknesses.add("Quite long — could be more concise")
            }
            text.length > 250 -> {
                score -= 4
                weaknesses.add("Somewhat lengthy")
            }
        }

        // Question / engagement
        if (text.contains('?')) {
            score += 5
            strengths.add("Invites response")
        }

        // Politeness / softners
        val polite = listOf(
            "please", "thank", "thanks", "appreciate", "would you",
            "could you", "sorry", "excuse", "hope you're", "hope you"
        )
        if (polite.any { text.contains(it, ignoreCase = true) }) {
            score += 6
            strengths.add("Polite / considerate tone")
        }

        // Aggression / harsh signals
        val harsh = listOf(
            "idiot", "stupid", "dumb", "hate you", "shut up", "wtf",
            "fuck you", "screw you", "you always", "you never"
        )
        if (harsh.any { text.contains(it, ignoreCase = true) }) {
            score -= 25
            weaknesses.add("Aggressive or blaming language")
        }

        // All caps shouting
        val letters = text.filter { it.isLetter() }
        if (letters.length > 8 && letters.count { it.isUpperCase() }.toDouble() / letters.length > 0.7) {
            score -= 12
            weaknesses.add("Excessive capitalization (shouting)")
        }

        // Excess punctuation
        if (text.count { it == '!' } >= 3 || text.count { it == '?' } >= 3) {
            score -= 5
            weaknesses.add("Heavy punctuation")
        }

        // Empathy / affirmation
        val warm = listOf(
            "i understand", "that makes sense", "i get it", "fair enough",
            "you're right", "good point", "i hear you", "totally get"
        )
        if (warm.any { text.contains(it, ignoreCase = true) }) {
            score += 8
            strengths.add("Shows understanding")
        }

        // Clarity: complete sentences
        if (text.first().isUpperCase() && text.last() in listOf('.', '!', '?')) {
            score += 4
            strengths.add("Clear sentence structure")
        }

        // Humor markers (light)
        val humor = listOf("haha", "lol", "lmao", ":)", ":D", "😂", "😅")
        if (humor.any { text.contains(it, ignoreCase = true) }) {
            score += 3
            strengths.add("Light / friendly tone")
        }

        // Context awareness (simple)
        if (conversationContext.isNotEmpty()) {
            val last = conversationContext.last().lowercase()
            val replyWords = text.lowercase().split(Regex("\\W+")).filter { it.length > 3 }
            val overlap = replyWords.count { last.contains(it) }
            if (overlap >= 2) {
                score += 5
                strengths.add("Responds to prior context")
            }
        }

        // Double text / filler
        if (Regex("(.)\\1{3,}").containsMatchIn(text)) {
            score -= 4
            weaknesses.add("Repetitive characters")
        }

        score = score.coerceIn(0.0, 100.0)
        val finalScore = score.roundToInt()
        val rating = Rating.fromScore(finalScore)

        val reasoning = buildString {
            append("Local analysis: ")
            when (rating) {
                Rating.BRILLIANT, Rating.GREAT ->
                    append("Strong, well-balanced message with good tone and clarity.")
                Rating.BEST, Rating.EXCELLENT ->
                    append("Solid communication — clear and appropriately phrased.")
                Rating.GOOD ->
                    append("Effective message with room for small polish.")
                Rating.BOOK ->
                    append("Straightforward, conventional response.")
                Rating.INACCURACY ->
                    append("Minor weaknesses in tone, length, or clarity.")
                Rating.MISTAKE ->
                    append("Notable communication issues that could be improved.")
                Rating.BLUNDER ->
                    append("Significant tone or content problems in this context.")
            }
        }

        val improvement = when {
            weaknesses.isNotEmpty() -> weaknesses.first()
            finalScore < 70 -> "Consider tightening wording and checking tone."
            else -> null
        }

        val alternative = if (finalScore < 75 && text.length in 5..200) {
            suggestAlternative(text)
        } else null

        return AnalysisResult(
            id = UUID.randomUUID().toString(),
            originalMessage = message,
            rating = rating,
            score = finalScore,
            reasoning = reasoning,
            strengths = strengths.take(4),
            improvement = improvement,
            alternative = alternative,
            alternatives = if (alternative != null) mapOf("Natural" to alternative) else emptyMap(),
            isOutgoing = isOutgoing,
            confidence = 0.65f,
            source = source
        )
    }

    private fun suggestAlternative(text: String): String {
        var s = text.trim()
        s = s.replace(Regex("!{2,}"), "!")
        s = s.replace(Regex("\\?{2,}"), "?")
        if (s.firstOrNull()?.isLowerCase() == true) {
            s = s.replaceFirstChar { it.uppercase() }
        }
        if (s.lastOrNull() !in listOf('.', '!', '?')) {
            s += "."
        }
        return s
    }
}
