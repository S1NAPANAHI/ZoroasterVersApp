package com.example.zoroastervers

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ZoroasterversApplication : Application() {

    override fun onCreate() {
        try {
            super.onCreate()
        } catch (t: Throwable) {
            Log.e("ZoroasterversApplication", "FATAL CRASH DURING HILT INJECTION", t)
            throw t
        }
        Log.d("ZoroasterversApplication", "Application started successfully after Hilt injection")
    }
}