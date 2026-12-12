package com.example.sobrazero.data.local

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

object ThemeSettings {

    private const val PREFS = "sobrazero_prefs"
    private const val KEY = "theme_mode"

    fun load(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getInt(KEY, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }

    fun save(context: Context, mode: Int) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY, mode).apply()
    }
}