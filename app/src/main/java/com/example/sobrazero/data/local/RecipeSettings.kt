package com.example.sobrazero.data.local

import android.content.Context

object RecipeSettings {
    private const val PREFS = "sobrazero_prefs"
    private const val KEY_SHARED = "recipes_shared"

    fun isShared(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_SHARED, true)
    }

    fun setShared(context: Context, shared: Boolean) {
        prefs(context).edit().putBoolean(KEY_SHARED, shared).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}