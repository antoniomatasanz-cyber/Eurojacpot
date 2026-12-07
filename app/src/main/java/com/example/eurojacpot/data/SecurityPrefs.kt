package com.example.eurojacpot.data

import android.content.Context
import android.content.SharedPreferences

class SecurityPrefs(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("eurojackpot_security", Context.MODE_PRIVATE)

    fun getPin(): String? {
        return prefs.getString("user_pin", null)
    }

    fun setPin(newPin: String) {
        prefs.edit().putString("user_pin", newPin).apply()
    }

    fun isPinConfigured(): Boolean {
        return prefs.contains("user_pin")
    }

    fun clearPin() {
        prefs.edit().remove("user_pin").apply()
    }
}
