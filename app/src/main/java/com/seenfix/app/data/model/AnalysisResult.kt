package com.seenfix.app.data.model

/**
 * Structured result of a single message analysis.
 * Schema is illustrative of the AI engine output (Phase 5).
 */
data class AnalysisResult(
    val id: String,
    val originalMessage: String,
    val rating: Rating,
    val score: Int,
    val category: String = "Communication",
    val reasoning: String,
    val strengths: List<String> = emptyList(),
    val improvement: String? = null,
    val alternative: String? = null,
    val isOutgoing: Boolean = true,
    val timestampMillis: Long = System.currentTimeMillis(),
    val confidence: Float = 1.0f
)
