package com.seenfix.app.capture

import com.seenfix.app.data.model.AnalysisResult
import com.seenfix.app.data.model.DetectedMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class CaptureState {
    IDLE,
    STARTING,
    RUNNING,
    PAUSED,
    STOPPING,
    ERROR
}

object CaptureSessionState {
    private val _state = MutableStateFlow(CaptureState.IDLE)
    val state: StateFlow<CaptureState> = _state.asStateFlow()

    private val _messagesDetected = MutableStateFlow(0)
    val messagesDetected: StateFlow<Int> = _messagesDetected.asStateFlow()

    private val _messagesEvaluated = MutableStateFlow(0)
    val messagesEvaluated: StateFlow<Int> = _messagesEvaluated.asStateFlow()

    private val _latestResult = MutableStateFlow<AnalysisResult?>(null)
    val latestResult: StateFlow<AnalysisResult?> = _latestResult.asStateFlow()

    private val _recentMessages = MutableStateFlow<List<DetectedMessage>>(emptyList())
    val recentMessages: StateFlow<List<DetectedMessage>> = _recentMessages.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _statusText = MutableStateFlow("Idle")
    val statusText: StateFlow<String> = _statusText.asStateFlow()

    fun setState(s: CaptureState) {
        _state.value = s
        _statusText.value = when (s) {
            CaptureState.IDLE -> "Idle — not capturing"
            CaptureState.STARTING -> "Starting capture…"
            CaptureState.RUNNING -> "Active — analyzing screen"
            CaptureState.PAUSED -> "Paused"
            CaptureState.STOPPING -> "Stopping…"
            CaptureState.ERROR -> "Error"
        }
    }

    fun setError(msg: String?) {
        _error.value = msg
        if (msg != null) setState(CaptureState.ERROR)
    }

    fun onMessageDetected(msg: DetectedMessage) {
        _messagesDetected.value = _messagesDetected.value + 1
        _recentMessages.value = listOf(msg) + _recentMessages.value.take(19)
    }

    fun onMessageEvaluated(result: AnalysisResult) {
        _messagesEvaluated.value = _messagesEvaluated.value + 1
        _latestResult.value = result
    }

    fun resetCounters() {
        _messagesDetected.value = 0
        _messagesEvaluated.value = 0
        _latestResult.value = null
        _recentMessages.value = emptyList()
        _error.value = null
    }
}
