package com.seenfix.app.analysis

import com.seenfix.app.data.model.AnalysisResult
import com.seenfix.app.data.model.AnalysisSource

interface MessageAnalyzer {
    suspend fun analyze(
        message: String,
        conversationContext: List<String> = emptyList(),
        isOutgoing: Boolean = true,
        source: AnalysisSource = AnalysisSource.MANUAL
    ): AnalysisResult
}
