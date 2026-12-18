package com.seenfix.app.data.model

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
    val alternatives: Map<String, String> = emptyMap(),
    val isOutgoing: Boolean = true,
    val timestampMillis: Long = System.currentTimeMillis(),
    val confidence: Float = 1.0f,
    val source: AnalysisSource = AnalysisSource.MANUAL
)

enum class AnalysisSource {
    LIVE_OCR,
    MANUAL,
    PASTE
}

data class DetectedMessage(
    val text: String,
    val isOutgoing: Boolean,
    val boundsHint: String? = null,
    val detectedAt: Long = System.currentTimeMillis()
)
