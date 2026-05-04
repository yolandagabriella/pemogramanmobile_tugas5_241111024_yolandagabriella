package com.example.gizigo

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = prefs.edit()

    companion object {
        private const val PREF_NAME = "GizigoSession"
        private const val IS_LOGGED_IN = "isLoggedIn"
        private const val KEY_USER_NAME = "userName"
        private const val KEY_EMAIL = "email"
        private const val KEY_IS_DARK_MODE = "isDarkMode"
    }

    fun setLogin(isLoggedIn: Boolean) {
        editor.putBoolean(IS_LOGGED_IN, isLoggedIn)
        editor.apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(IS_LOGGED_IN, false)

    fun saveUser(name: String, email: String) {
        editor.putString(KEY_USER_NAME, name)
        editor.putString(KEY_EMAIL, email)
        editor.apply()
    }

    fun getUserName(): String? = prefs.getString(KEY_USER_NAME, "Alex Rivera")
    fun getEmail(): String? = prefs.getString(KEY_EMAIL, null)

    fun setDarkMode(isDark: Boolean) {
        editor.putBoolean(KEY_IS_DARK_MODE, isDark)
        editor.apply()
    }

    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_IS_DARK_MODE, false)

    fun logout() {
        editor.clear()
        editor.apply()
    }
}
