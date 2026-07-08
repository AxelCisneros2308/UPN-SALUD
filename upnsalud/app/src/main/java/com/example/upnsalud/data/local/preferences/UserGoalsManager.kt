package com.example.upnsalud.data.local.preferences

import android.content.Context

data class UserHabitGoals(
    val waterGoal: Int = 8,
    val sleepGoal: Float = 8f,
    val exerciseGoal: Int = 60,
    val mealsGoal: Int = 3,
    val moodGoal: Int = 5,
    val studyGoal: Int = 60
)

object UserGoalsManager {

    private const val PREFS_NAME = "upn_user_goals"

    fun getGoals(
        context: Context,
        userId: String
    ): UserHabitGoals {
        val cleanUserId = userId.trim().lowercase()

        val prefs = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        return UserHabitGoals(
            waterGoal = prefs.getInt("${cleanUserId}_water_goal", 8),
            sleepGoal = prefs.getFloat("${cleanUserId}_sleep_goal", 8f),
            exerciseGoal = prefs.getInt("${cleanUserId}_exercise_goal", 60),
            mealsGoal = prefs.getInt("${cleanUserId}_meals_goal", 3),
            moodGoal = prefs.getInt("${cleanUserId}_mood_goal", 5),
            studyGoal = prefs.getInt("${cleanUserId}_study_goal", 60)
        )
    }

    fun saveGoals(
        context: Context,
        userId: String,
        goals: UserHabitGoals
    ) {
        val cleanUserId = userId.trim().lowercase()

        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt("${cleanUserId}_water_goal", goals.waterGoal)
            .putFloat("${cleanUserId}_sleep_goal", goals.sleepGoal)
            .putInt("${cleanUserId}_exercise_goal", goals.exerciseGoal)
            .putInt("${cleanUserId}_meals_goal", goals.mealsGoal)
            .putInt("${cleanUserId}_mood_goal", goals.moodGoal)
            .putInt("${cleanUserId}_study_goal", goals.studyGoal)
            .apply()
    }
}