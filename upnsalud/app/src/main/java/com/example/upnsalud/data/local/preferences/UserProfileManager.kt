package com.example.upnsalud.data.local.preferences

import android.content.Context
import com.example.upnsalud.domain.model.Gender
import com.example.upnsalud.domain.model.UserProfile

object UserProfileManager {

    private const val PREFS_NAME = "upn_user_profile"

    fun getProfile(context: Context, userId: String, name: String, email: String): UserProfile {
        val cleanUserId = userId.trim().lowercase()
        val prefs = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        return UserProfile(
            name = prefs.getString("${cleanUserId}_name", null) ?: name,
            email = email,
            career = prefs.getString("${cleanUserId}_career", null) ?: "Estudiante UPN",
            cycle = prefs.getString("${cleanUserId}_cycle", null) ?: "",
            age = prefs.getString("${cleanUserId}_age", null) ?: "",
            weight = prefs.getString("${cleanUserId}_weight", null) ?: "",
            height = prefs.getString("${cleanUserId}_height", null) ?: "",
            gender = Gender.valueOf(
                prefs.getString("${cleanUserId}_gender", null) ?: Gender.UNSPECIFIED.name
            ),
            level = prefs.getInt("${cleanUserId}_level", 1),
            currentXp = prefs.getInt("${cleanUserId}_current_xp", 0),
            maxXp = prefs.getInt("${cleanUserId}_max_xp", 1000)
        )
    }

    fun saveProfile(context: Context, userId: String, profile: UserProfile) {
        val cleanUserId = userId.trim().lowercase()
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("${cleanUserId}_name", profile.name)
            .putString("${cleanUserId}_career", profile.career)
            .putString("${cleanUserId}_cycle", profile.cycle)
            .putString("${cleanUserId}_age", profile.age)
            .putString("${cleanUserId}_weight", profile.weight)
            .putString("${cleanUserId}_height", profile.height)
            .putString("${cleanUserId}_gender", profile.gender.name)
            .putInt("${cleanUserId}_level", profile.level)
            .putInt("${cleanUserId}_current_xp", profile.currentXp)
            .putInt("${cleanUserId}_max_xp", profile.maxXp)
            .apply()
    }
}
