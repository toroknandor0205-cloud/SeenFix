package com.seenfix.app.overlay

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import com.seenfix.app.R
import com.seenfix.app.data.model.Rating

class OverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private val handler = Handler(Looper.getMainLooper())
    private var hideRunnable: Runnable? = null

    private var params: WindowManager.LayoutParams? = null
    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_SHOW_RATING -> {
                if (!Settings.canDrawOverlays(this)) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                val ratingName = intent.getStringExtra(EXTRA_RATING) ?: return START_NOT_STICKY
                val score = intent.getIntExtra(EXTRA_SCORE, 0)
                val reasoning = intent.getStringExtra(EXTRA_REASONING) ?: ""
                val message = intent.getStringExtra(EXTRA_MESSAGE) ?: ""
                showRating(ratingName, score, reasoning, message)
            }
            ACTION_SHOW_STATUS -> {
                // Optional status chip — no-op if overlay denied
            }
            ACTION_HIDE -> hideOverlay()
            ACTION_STOP -> {
                hideOverlay()
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun showRating(ratingName: String, score: Int, reasoning: String, message: String) {
        handler.post {
            hideOverlay()
            if (!Settings.canDrawOverlays(this)) return@post

            val rating = runCatching { Rating.valueOf(ratingName) }.getOrNull()
            val inflater = LayoutInflater.from(this)
            val view = inflater.inflate(R.layout.overlay_rating, null)

            view.findViewById<TextView>(R.id.overlay_brand).text = "SEENFIX"
            view.findViewById<TextView>(R.id.overlay_rating).text = rating?.displayName ?: ratingName
            view.findViewById<TextView>(R.id.overlay_score).text = "$score/100"
            view.findViewById<TextView>(R.id.overlay_reason).text =
                reasoning.take(80).ifBlank { message.take(60) }

            val accent = rating?.color?.let {
                android.graphics.Color.argb(
                    255,
                    (it.red * 255).toInt(),
                    (it.green * 255).toInt(),
                    (it.blue * 255).toInt()
                )
            } ?: 0xFF7C83FF.toInt()

            view.findViewById<View>(R.id.overlay_accent).setBackgroundColor(accent)
            view.findViewById<TextView>(R.id.overlay_rating).setTextColor(accent)

            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }

            params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.END
                x = 24
                y = 180
            }

            view.setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params!!.x
                        initialY = params!!.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params!!.x = initialX + (initialTouchX - event.rawX).toInt()
                        params!!.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager?.updateViewLayout(v, params)
                        true
                    }
                    MotionEvent.ACTION_UP -> {
                        val dx = kotlin.math.abs(event.rawX - initialTouchX)
                        val dy = kotlin.math.abs(event.rawY - initialTouchY)
                        if (dx < 10 && dy < 10) {
                            // Tap — dismiss
                            hideOverlay()
                        }
                        true
                    }
                    else -> false
                }
            }

            overlayView = view
            try {
                windowManager?.addView(view, params)
            } catch (e: Exception) {
                overlayView = null
                return@post
            }

            hideRunnable?.let { handler.removeCallbacks(it) }
            hideRunnable = Runnable { hideOverlay() }
            handler.postDelayed(hideRunnable!!, 6000L)
        }
    }

    private fun hideOverlay() {
        handler.post {
            overlayView?.let {
                try {
                    windowManager?.removeView(it)
                } catch (_: Exception) {}
            }
            overlayView = null
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        hideOverlay()
        hideRunnable?.let { handler.removeCallbacks(it) }
        super.onDestroy()
    }

    companion object {
        const val ACTION_SHOW_RATING = "com.seenfix.app.overlay.SHOW_RATING"
        const val ACTION_SHOW_STATUS = "com.seenfix.app.overlay.SHOW_STATUS"
        const val ACTION_HIDE = "com.seenfix.app.overlay.HIDE"
        const val ACTION_STOP = "com.seenfix.app.overlay.STOP"

        const val EXTRA_RATING = "rating"
        const val EXTRA_SCORE = "score"
        const val EXTRA_REASONING = "reasoning"
        const val EXTRA_MESSAGE = "message"
        const val EXTRA_RESULT_ID = "result_id"
    }
}
