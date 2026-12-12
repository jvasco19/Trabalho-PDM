package com.example.sobrazero.data.local

import android.content.Context

object NotificationSettings {
    private const val PREFS = "sobrazero_prefs"
    private const val KEY_ENABLED = "notify_enabled"
    private const val KEY_DAYS = "notify_days"

    const val MIN_DAYS = 1
    const val MAX_DAYS = 14
    const val DEFAULT_DAYS = 7

    fun isEnabled(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_ENABLED, true)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    // Quantos dias antes de expirar se avisa
    fun getDays(context: Context): Int {
        return prefs(context).getInt(KEY_DAYS, DEFAULT_DAYS)
    }

    fun setDays(context: Context, days: Int) {
        prefs(context).edit().putInt(KEY_DAYS, days).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}