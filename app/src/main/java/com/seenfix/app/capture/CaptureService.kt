package com.seenfix.app.capture

import android.app.Activity
import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.util.DisplayMetrics
import android.util.Log
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.seenfix.app.MainActivity
import com.seenfix.app.R
import com.seenfix.app.SeenFixApp
import com.seenfix.app.data.model.AnalysisSource
import com.seenfix.app.ocr.OcrProcessor
import com.seenfix.app.overlay.OverlayService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CaptureService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var handlerThread: HandlerThread? = null
    private var processJob: Job? = null

    private lateinit var ocrProcessor: OcrProcessor
    private var screenWidth = 0
    private var screenHeight = 0
    private var screenDensity = 0

    private var lastFrameHash = 0
    private var paused = false

    override fun onCreate() {
        super.onCreate()
        ocrProcessor = OcrProcessor()
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        wm.defaultDisplay.getRealMetrics(metrics)
        screenWidth = metrics.widthPixels
        screenHeight = metrics.heightPixels
        screenDensity = metrics.densityDpi
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
                val data = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(EXTRA_RESULT_DATA)
                }
                if (data != null && resultCode == Activity.RESULT_OK) {
                    startCapture(resultCode, data)
                } else {
                    CaptureSessionState.setError("Screen capture permission not granted")
                    stopSelf()
                }
            }
            ACTION_PAUSE -> {
                paused = true
                CaptureSessionState.setState(CaptureState.PAUSED)
            }
            ACTION_RESUME -> {
                paused = false
                CaptureSessionState.setState(CaptureState.RUNNING)
            }
            ACTION_STOP -> stopCapture()
        }
        return START_STICKY
    }

    private fun startCapture(resultCode: Int, data: Intent) {
        CaptureSessionState.setState(CaptureState.STARTING)
        CaptureSessionState.resetCounters()

        val notification = buildNotification("Analyzing screen…")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        val mpm = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjection = mpm.getMediaProjection(resultCode, data)

        mediaProjection?.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() {
                stopCapture()
            }
        }, null)

        handlerThread = HandlerThread("SeenFixCapture").also { it.start() }
        val handler = Handler(handlerThread!!.looper)

        imageReader = ImageReader.newInstance(
            screenWidth, screenHeight, PixelFormat.RGBA_8888, 2
        )

        virtualDisplay = mediaProjection?.createVirtualDisplay(
            "SeenFixCapture",
            screenWidth, screenHeight, screenDensity,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface, null, handler
        )

        CaptureSessionState.setState(CaptureState.RUNNING)
        paused = false

        // Start overlay if permission already granted
        startService(Intent(this, OverlayService::class.java).apply {
            action = OverlayService.ACTION_SHOW_STATUS
        })

        processJob = scope.launch {
            while (isActive) {
                if (!paused) {
                    processFrame()
                }
                delay(FRAME_INTERVAL_MS)
            }
        }
    }

    private suspend fun processFrame() {
        val reader = imageReader ?: return
        var image: Image? = null
        try {
            image = reader.acquireLatestImage() ?: return
            val bitmap = imageToBitmap(image) ?: return

            // Debounce identical frames
            val hash = simpleHash(bitmap)
            if (hash == lastFrameHash) {
                bitmap.recycle()
                return
            }
            lastFrameHash = hash

            val messages = withContext(Dispatchers.Default) {
                ocrProcessor.extractMessages(bitmap)
            }
            bitmap.recycle()

            val app = application as SeenFixApp
            for (msg in messages) {
                CaptureSessionState.onMessageDetected(msg)
                val result = app.analysisRepository.analyzeMessage(
                    message = msg.text,
                    isOutgoing = msg.isOutgoing,
                    source = AnalysisSource.LIVE_OCR
                )
                CaptureSessionState.onMessageEvaluated(result)

                // Push to overlay
                val overlayIntent = Intent(this, OverlayService::class.java).apply {
                    action = OverlayService.ACTION_SHOW_RATING
                    putExtra(OverlayService.EXTRA_RATING, result.rating.name)
                    putExtra(OverlayService.EXTRA_SCORE, result.score)
                    putExtra(OverlayService.EXTRA_REASONING, result.reasoning)
                    putExtra(OverlayService.EXTRA_MESSAGE, result.originalMessage.take(80))
                    putExtra(OverlayService.EXTRA_RESULT_ID, result.id)
                }
                startService(overlayIntent)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Frame process error", e)
        } finally {
            image?.close()
        }
    }

    private fun imageToBitmap(image: Image): Bitmap? {
        return try {
            val plane = image.planes[0]
            val buffer = plane.buffer
            val pixelStride = plane.pixelStride
            val rowStride = plane.rowStride
            val rowPadding = rowStride - pixelStride * screenWidth
            val bitmap = Bitmap.createBitmap(
                screenWidth + rowPadding / pixelStride,
                screenHeight,
                Bitmap.Config.ARGB_8888
            )
            bitmap.copyPixelsFromBuffer(buffer)
            if (rowPadding == 0) bitmap
            else Bitmap.createBitmap(bitmap, 0, 0, screenWidth, screenHeight).also {
                if (it != bitmap) bitmap.recycle()
            }
        } catch (e: Exception) {
            Log.e(TAG, "imageToBitmap failed", e)
            null
        }
    }

    private fun simpleHash(bitmap: Bitmap): Int {
        // Sample a few pixels for cheap frame comparison
        var h = 17
        val stepX = (bitmap.width / 8).coerceAtLeast(1)
        val stepY = (bitmap.height / 8).coerceAtLeast(1)
        for (y in 0 until bitmap.height step stepY) {
            for (x in 0 until bitmap.width step stepX) {
                h = 31 * h + bitmap.getPixel(x, y)
            }
        }
        return h
    }

    private fun stopCapture() {
        CaptureSessionState.setState(CaptureState.STOPPING)
        processJob?.cancel()
        processJob = null
        virtualDisplay?.release()
        virtualDisplay = null
        imageReader?.close()
        imageReader = null
        mediaProjection?.stop()
        mediaProjection = null
        handlerThread?.quitSafely()
        handlerThread = null
        stopService(Intent(this, OverlayService::class.java))
        CaptureSessionState.setState(CaptureState.IDLE)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun buildNotification(text: String): Notification {
        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stop = PendingIntent.getService(
            this, 1,
            Intent(this, CaptureService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, SeenFixApp.CHANNEL_CAPTURE)
            .setContentTitle("SeenFix")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentIntent(open)
            .addAction(0, "Stop", stop)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        processJob?.cancel()
        scope.cancel()
        ocrProcessor.close()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "CaptureService"
        private const val NOTIFICATION_ID = 1001
        private const val FRAME_INTERVAL_MS = 1500L

        const val ACTION_START = "com.seenfix.app.capture.START"
        const val ACTION_PAUSE = "com.seenfix.app.capture.PAUSE"
        const val ACTION_RESUME = "com.seenfix.app.capture.RESUME"
        const val ACTION_STOP = "com.seenfix.app.capture.STOP"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"

        fun start(context: Context, resultCode: Int, data: Intent) {
            val intent = Intent(context, CaptureService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_RESULT_CODE, resultCode)
                putExtra(EXTRA_RESULT_DATA, data)
            }
            context.startForegroundService(intent)
        }

        fun pause(context: Context) {
            context.startService(Intent(context, CaptureService::class.java).setAction(ACTION_PAUSE))
        }

        fun resume(context: Context) {
            context.startService(Intent(context, CaptureService::class.java).setAction(ACTION_RESUME))
        }

        fun stop(context: Context) {
            context.startService(Intent(context, CaptureService::class.java).setAction(ACTION_STOP))
        }
    }
}
