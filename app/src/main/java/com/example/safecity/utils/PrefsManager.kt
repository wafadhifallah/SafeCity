package com.example.safecity.utils

import android.content.Context

class PrefsManager(context: Context) {

    private val prefs = context.getSharedPreferences("safecity_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USERNAME = "username"
        private const val KEY_ROLE     = "role"
        private const val KEY_LOGGED   = "is_logged_in"
    }

    var username: String
        get() = prefs.getString(KEY_USERNAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_USERNAME, value).apply()

    var role: String
        get() = prefs.getString(KEY_ROLE, "USER") ?: "USER"
        set(value) = prefs.edit().putString(KEY_ROLE, value).apply()

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED, false)
        set(value) = prefs.edit().putBoolean(KEY_LOGGED, value).apply()

    fun isAdmin(): Boolean = role == "ADMIN"

    fun logout() = prefs.edit().clear().apply()
}