package com.seenfix.app

import android.app.Application

class SeenFixApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Phase 1: Application entry point.
        // Later phases will initialize DI, Room, analysis engine, etc.
    }
}
