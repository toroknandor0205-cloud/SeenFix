package com.seenfix.app.data.model

import androidx.compose.ui.graphics.Color
import com.seenfix.app.ui.theme.Best
import com.seenfix.app.ui.theme.Blunder
import com.seenfix.app.ui.theme.Book
import com.seenfix.app.ui.theme.Brilliant
import com.seenfix.app.ui.theme.Excellent
import com.seenfix.app.ui.theme.Good
import com.seenfix.app.ui.theme.Great
import com.seenfix.app.ui.theme.Inaccuracy
import com.seenfix.app.ui.theme.Mistake

/**
 * Chess-inspired communication rating classifications.
 * Core domain model for SeenFix analysis results.
 */
enum class Rating(
    val displayName: String,
    val color: Color,
    val scoreRange: IntRange
) {
    BRILLIANT("Brilliant!!", Brilliant, 95..100),
    GREAT("Great!", Great, 85..94),
    BEST("Best", Best, 78..84),
    EXCELLENT("Excellent", Excellent, 70..77),
    GOOD("Good", Good, 55..69),
    BOOK("Book", Book, 45..54),
    INACCURACY("Inaccuracy", Inaccuracy, 30..44),
    MISTAKE("Mistake", Mistake, 15..29),
    BLUNDER("Blunder", Blunder, 0..14);

    companion object {
        fun fromScore(score: Int): Rating {
            val clamped = score.coerceIn(0, 100)
            return entries.first { clamped in it.scoreRange }
        }
    }
}
