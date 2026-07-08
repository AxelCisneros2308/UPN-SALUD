package com.example.upnsalud.data.local.session

import android.content.Context

data class LocalUserSession(
    val email: String,
    val name: String
)

object LocalSessionManager {

    private const val PREFS_NAME = "upn_local_session"
    private const val KEY_EMAIL = "email"
    private const val KEY_NAME = "name"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"

    fun saveSession(
        context: Context,
        email: String,
        name: String
    ) {
        val cleanEmail = email.trim().lowercase()

        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_EMAIL, cleanEmail)
            .putString(
                KEY_NAME,
                name.ifBlank {
                    cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
                }
            )
            .apply()
    }

    fun getSession(context: Context): LocalUserSession? {
        val prefs = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

        if (!isLoggedIn) return null

        val email = prefs.getString(KEY_EMAIL, null)
        val name = prefs.getString(KEY_NAME, null)

        if (email.isNullOrBlank()) return null

        return LocalUserSession(
            email = email,
            name = name ?: email.substringBefore("@").replaceFirstChar { it.uppercase() }
        )
    }

    fun getLastUser(context: Context): LocalUserSession? {
        val prefs = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val email = prefs.getString(KEY_EMAIL, null)
        val name = prefs.getString(KEY_NAME, null)

        if (email.isNullOrBlank()) return null

        return LocalUserSession(
            email = email,
            name = name ?: email.substringBefore("@").replaceFirstChar { it.uppercase() }
        )
    }

    fun closeAccessSession(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IS_LOGGED_IN, false)
            .apply()
    }

    fun clearSession(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}