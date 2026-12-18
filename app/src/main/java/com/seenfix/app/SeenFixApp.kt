package com.seenfix.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.seenfix.app.analysis.AnalysisRepository
import com.seenfix.app.analysis.LocalHeuristicAnalyzer
import com.seenfix.app.data.SettingsRepository

class SeenFixApp : Application() {

    lateinit var analysisRepository: AnalysisRepository
        private set

    lateinit var settingsRepository: SettingsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        settingsRepository = SettingsRepository(this)
        analysisRepository = AnalysisRepository(
            analyzer = LocalHeuristicAnalyzer(),
            settings = settingsRepository
        )
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val captureChannel = NotificationChannel(
                CHANNEL_CAPTURE,
                "Screen Analysis",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows while SeenFix is analyzing your screen"
            }
            val overlayChannel = NotificationChannel(
                CHANNEL_OVERLAY,
                "Live Ratings",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Floating rating notifications"
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(captureChannel)
            nm.createNotificationChannel(overlayChannel)
        }
    }

    companion object {
        const val CHANNEL_CAPTURE = "seenfix_capture"
        const val CHANNEL_OVERLAY = "seenfix_overlay"
    }
}
