package com.seenfix.app.analysis

import com.seenfix.app.data.SettingsRepository
import com.seenfix.app.data.model.AnalysisResult
import com.seenfix.app.data.model.AnalysisSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import java.util.concurrent.ConcurrentHashMap

class AnalysisRepository(
    private val analyzer: MessageAnalyzer,
    private val settings: SettingsRepository
) {
    private val _history = MutableStateFlow<List<AnalysisResult>>(emptyList())
    val history: StateFlow<List<AnalysisResult>> = _history.asStateFlow()

    private val _latest = MutableStateFlow<AnalysisResult?>(null)
    val latest: StateFlow<AnalysisResult?> = _latest.asStateFlow()

    private val recentHashes = ConcurrentHashMap.newKeySet<Int>()
    private val contextBuffer = mutableListOf<String>()

    suspend fun analyzeMessage(
        message: String,
        isOutgoing: Boolean = true,
        source: AnalysisSource = AnalysisSource.MANUAL
    ): AnalysisResult {
        val normalized = message.trim()
        val hash = normalized.lowercase().hashCode()
        if (source == AnalysisSource.LIVE_OCR && !recentHashes.add(hash)) {
            // Duplicate live detection — return a lightweight skip marker via existing if present
            _history.value.firstOrNull {
                it.originalMessage.trim().equals(normalized, ignoreCase = true)
            }?.let { return it }
        }

        // Cap hash set
        if (recentHashes.size > 200) {
            recentHashes.clear()
            recentHashes.add(hash)
        }

        val result = analyzer.analyze(
            message = normalized,
            conversationContext = contextBuffer.toList(),
            isOutgoing = isOutgoing,
            source = source
        )

        contextBuffer.add(normalized)
        if (contextBuffer.size > 12) contextBuffer.removeAt(0)

        _latest.value = result
        _history.value = listOf(result) + _history.value.take(199)
        return result
    }

    fun clearHistory() {
        _history.value = emptyList()
        _latest.value = null
        recentHashes.clear()
        contextBuffer.clear()
    }

    fun deleteResult(id: String) {
        _history.value = _history.value.filter { it.id != id }
        if (_latest.value?.id == id) {
            _latest.value = _history.value.firstOrNull()
        }
    }

    fun stats(): AnalysisStats {
        val items = _history.value
        if (items.isEmpty()) return AnalysisStats()
        val avg = items.map { it.score }.average()
        val counts = items.groupingBy { it.rating }.eachCount()
        return AnalysisStats(
            total = items.size,
            averageScore = avg,
            brilliantCount = counts[com.seenfix.app.data.model.Rating.BRILLIANT] ?: 0,
            greatCount = counts[com.seenfix.app.data.model.Rating.GREAT] ?: 0,
            mostFrequent = counts.maxByOrNull { it.value }?.key,
            distribution = counts
        )
    }
}

data class AnalysisStats(
    val total: Int = 0,
    val averageScore: Double = 0.0,
    val brilliantCount: Int = 0,
    val greatCount: Int = 0,
    val mostFrequent: com.seenfix.app.data.model.Rating? = null,
    val distribution: Map<com.seenfix.app.data.model.Rating, Int> = emptyMap()
)
