package com.example.upnsalud.data.repository

import com.example.upnsalud.domain.model.HabitType
import com.example.upnsalud.domain.model.HealthState
import com.example.upnsalud.domain.model.Reminder
import com.example.upnsalud.domain.repository.HealthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.upnsalud.domain.model.UserProfile
import com.example.upnsalud.domain.model.AccountSettings

class InMemoryHealthRepository : HealthRepository {

    private val _state = MutableStateFlow(HealthState())
    override val state: StateFlow<HealthState> = _state.asStateFlow()

    override fun updateWater(glasses: Int) {
        _state.value = _state.value.copy(
            waterGlasses = glasses.coerceIn(0, 20)
        )
    }

    override fun updateSleep(hours: Float) {
        _state.value = _state.value.copy(
            sleepHours = hours.coerceIn(0f, 12f)
        )
    }

    override fun toggleGoal(goal: String) {
        val current = _state.value.selectedGoals
        _state.value = _state.value.copy(
            selectedGoals = if (goal in current) current - goal else current + goal
        )
    }

    override fun toggleReminder(index: Int) {
        val reminders = _state.value.reminders.toMutableList()
        val item = reminders[index]
        reminders[index] = item.copy(enabled = !item.enabled)
        _state.value = _state.value.copy(reminders = reminders)
    }

    override fun updateHabit(type: HabitType, value: Int) {
        val current = _state.value

        _state.value = when (type) {
            HabitType.EXERCISE -> current.copy(
                exerciseMinutes = value.coerceIn(0, 180)
            )

            HabitType.FOOD -> current.copy(
                meals = value.coerceIn(0, 6)
            )

            HabitType.MOOD -> current.copy(
                moodLevel = value.coerceIn(0, 5)
            )

            HabitType.STUDY -> current.copy(
                studyMinutes = value.coerceIn(0, 240)
            )

            HabitType.WATER -> current.copy(
                waterGlasses = value.coerceIn(0, 20)
            )

            HabitType.SLEEP -> current.copy(
                sleepHours = value.toFloat().coerceIn(0f, 12f)
            )
        }
    }

    override fun addReminder(reminder: Reminder) {
        _state.value = _state.value.copy(
            reminders = _state.value.reminders + reminder
        )
    }

    override fun deleteReminder(index: Int) {
        val reminders = _state.value.reminders

        if (index !in reminders.indices) return

        _state.value = _state.value.copy(
            reminders = reminders.filterIndexed { currentIndex, _ ->
                currentIndex != index
            }
        )
    }

    override fun updateUserProfile(profile: UserProfile) {
        _state.value = _state.value.copy(
            user = profile
        )
    }

    override fun resetForUser(profile: UserProfile) {
        _state.value = HealthState(
            user = profile
        )
    }

    override fun updateAccountSettings(settings: AccountSettings) {
        _state.value = _state.value.copy(
            accountSettings = settings
        )
    }
}