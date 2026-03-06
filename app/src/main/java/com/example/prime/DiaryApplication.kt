package com.example.prime

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

class DiaryApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Load theme preference on app start
        val sharedPref = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val isDarkMode = sharedPref.getBoolean("is_dark_mode", false)
        
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}
