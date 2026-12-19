package com.example.eurojacpot.data

import android.content.Context
import android.content.SharedPreferences

class SecurityPrefs(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("eurojackpot_security", Context.MODE_PRIVATE)

    fun isIntroShown(): Boolean {
        return prefs.getBoolean("intro_shown", false)
    }

    fun setIntroShown() {
        prefs.edit().putBoolean("intro_shown", true).apply()
    }
}
