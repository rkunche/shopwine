package com.example.blinkit

import android.app.Application
import com.example.blinkit.utils.SharedPreferencesManager

class BlinkitApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize SharedPreferences
        SharedPreferencesManager.initialize(this)
    }
}

