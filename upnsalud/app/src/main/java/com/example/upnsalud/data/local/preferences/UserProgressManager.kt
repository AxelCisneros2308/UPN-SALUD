package com.example.upnsalud.data.local.preferences

import android.content.Context

data class UserXpProgress(
    val level: Int,
    val currentXp: Int,
    val maxXp: Int
)

object UserProgressManager {

    private const val PREFS_NAME = "upn_user_progress"

    fun getProgress(
        context: Context,
        userId: String
    ): UserXpProgress {
        val cleanUserId = userId.trim().lowercase()

        val prefs = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        return UserXpProgress(
            level = prefs.getInt("${cleanUserId}_level", 1),
            currentXp = prefs.getInt("${cleanUserId}_current_xp", 0),
            maxXp = prefs.getInt("${cleanUserId}_max_xp", 1000)
        )
    }

    fun saveProgress(
        context: Context,
        userId: String,
        level: Int,
        currentXp: Int,
        maxXp: Int
    ) {
        val cleanUserId = userId.trim().lowercase()

        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt("${cleanUserId}_level", level)
            .putInt("${cleanUserId}_current_xp", currentXp)
            .putInt("${cleanUserId}_max_xp", maxXp)
            .apply()
    }
}