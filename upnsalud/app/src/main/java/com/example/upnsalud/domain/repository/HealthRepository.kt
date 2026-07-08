package com.example.upnsalud.domain.repository

import com.example.upnsalud.domain.model.HabitType
import com.example.upnsalud.domain.model.HealthState
import com.example.upnsalud.domain.model.Reminder
import kotlinx.coroutines.flow.StateFlow
import com.example.upnsalud.domain.model.UserProfile
import com.example.upnsalud.domain.model.AccountSettings

interface HealthRepository {
    val state: StateFlow<HealthState>

    fun updateWater(glasses: Int)
    fun updateSleep(hours: Float)

    fun updateHabit(type: HabitType, value: Int)

    fun toggleGoal(goal: String)
    fun toggleReminder(index: Int)

    fun addReminder(reminder: Reminder)
    fun deleteReminder(index: Int)

    fun updateUserProfile(profile: UserProfile)

    fun resetForUser(profile: UserProfile)

    fun updateAccountSettings(settings: AccountSettings)
}