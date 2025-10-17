package com.example.notetify

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NotetifyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize any global services here
    }
}