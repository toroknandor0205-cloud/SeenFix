package com.seenfix.app.ocr

import android.graphics.Bitmap
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.seenfix.app.data.model.DetectedMessage
import kotlinx.coroutines.tasks.await

/**
 * Extracts chat-like message bubbles from a screenshot using ML Kit Text Recognition.
 * Heuristics approximate incoming vs outgoing based on horizontal position.
 */
class OcrProcessor {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private val seenTexts = LinkedHashSet<String>()

    suspend fun extractMessages(bitmap: Bitmap): List<DetectedMessage> {
        return try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val result = recognizer.process(image).await()
            val width = bitmap.width.toFloat()
            val messages = mutableListOf<DetectedMessage>()

            for (block in result.textBlocks) {
                val text = block.text.trim()
                if (text.length < 2) continue
                if (isUiChrome(text)) continue

                val key = text.lowercase().take(120)
                if (!seenTexts.add(key)) continue

                // Cap memory of seen texts
                if (seenTexts.size > 150) {
                    val iter = seenTexts.iterator()
                    var removed = 0
                    while (iter.hasNext() && removed < 50) {
                        iter.next()
                        iter.remove()
                        removed++
                    }
                }

                val box = block.boundingBox
                val centerX = box?.exactCenterX() ?: (width / 2f)
                // Right-side bubbles often outgoing on LTR messengers
                val isOutgoing = centerX > width * 0.55f

                messages.add(
                    DetectedMessage(
                        text = text,
                        isOutgoing = isOutgoing,
                        boundsHint = box?.toShortString()
                    )
                )
            }
            messages
        } catch (e: Exception) {
            Log.e(TAG, "OCR failed", e)
            emptyList()
        }
    }

    private fun isUiChrome(text: String): Boolean {
        val lower = text.lowercase()
        val chrome = listOf(
            "type a message", "send", "online", "last seen", "today", "yesterday",
            "message…", "message...", "search", "call", "video", "mute",
            "whatsapp", "telegram", "instagram", "messenger", "discord"
        )
        if (chrome.any { lower == it || lower.startsWith(it) }) return true
        // Pure timestamps like 12:34
        if (Regex("^\\d{1,2}:\\d{2}(\\s?[AP]M)?$", RegexOption.IGNORE_CASE).matches(text)) return true
        return false
    }

    fun close() {
        recognizer.close()
        seenTexts.clear()
    }

    companion object {
        private const val TAG = "OcrProcessor"
    }
}
