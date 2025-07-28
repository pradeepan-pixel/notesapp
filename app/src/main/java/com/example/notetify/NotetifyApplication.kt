package com.example.notetify

import android.app.Application
import com.example.notetify.data.NoteDatabase

class NotetifyApplication : Application() {
    
    val database by lazy { NoteDatabase.getDatabase(this) }
    
    override fun onCreate() {
        super.onCreate()
        // Initialize any global services here
    }
}