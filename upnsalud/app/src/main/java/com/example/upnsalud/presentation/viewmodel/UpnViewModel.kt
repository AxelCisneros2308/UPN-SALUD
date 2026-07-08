package com.example.upnsalud.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.upnsalud.domain.model.HabitType
import com.example.upnsalud.domain.model.Reminder
import com.example.upnsalud.domain.repository.HealthRepository
import com.example.upnsalud.domain.usecase.UpdateSleepUseCase
import com.example.upnsalud.domain.usecase.UpdateWaterUseCase
import androidx.lifecycle.viewModelScope
import com.example.upnsalud.data.repository.cloud.AwsCloudRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.upnsalud.domain.model.UserProfile
import com.example.upnsalud.domain.model.Gender
import android.content.Context
import android.util.Log
import com.example.upnsalud.data.local.entity.HabitEntity
import com.example.upnsalud.data.local.preferences.SyncPreferences
import com.example.upnsalud.data.repository.HabitRepository
import com.example.upnsalud.data.worker.WorkerScheduler
import com.example.upnsalud.di.AppContainer.habitRepository
import android.net.Uri
import com.example.upnsalud.data.report.ReportPdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import com.example.upnsalud.data.local.preferences.UserProgressManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.upnsalud.data.local.preferences.UserGoalsManager
import com.example.upnsalud.data.local.preferences.UserHabitGoals
import com.example.upnsalud.data.local.preferences.UserProfileManager

class UpnViewModel(
    private val appContext: Context,
    private val repository: HealthRepository,
    private val habitRepository: HabitRepository,
    private val cloudRepository: AwsCloudRepository,
    private val updateWaterUseCase: UpdateWaterUseCase,
    private val updateSleepUseCase: UpdateSleepUseCase
) : ViewModel() {

    companion object {
        const val XP_WATER = 50
        const val XP_SLEEP = 100
        const val XP_EXERCISE = 100
        const val XP_FOOD = 80
        const val XP_MOOD = 50
        const val XP_STUDY = 100
        const val MAX_XP = 1000
        const val STEP_EXERCISE = 15
        const val STEP_STUDY = 15
        const val STEP_DEFAULT = 1
    }

    val state = repository.state

    private val _habitGoals = MutableStateFlow(UserHabitGoals())
    val habitGoals = _habitGoals.asStateFlow()

    private val _levelUpMessage = MutableStateFlow<String?>(null)
    val levelUpMessage = _levelUpMessage.asStateFlow()

    fun clearLevelUpMessage() {
        _levelUpMessage.value = null
    }

    fun increaseWater() {
        updateWaterUseCase(state.value.waterGlasses + 1)
    }

    fun decreaseWater() {
        updateWaterUseCase(state.value.waterGlasses - 1)
    }

    fun saveSleep(hours: Float) {
        updateSleepUseCase(hours)
    }

    fun toggleGoal(goal: String) {
        repository.toggleGoal(goal)
    }

    fun toggleReminder(index: Int) {
        repository.toggleReminder(index)
    }

    fun deleteReminder(index: Int) {
        repository.deleteReminder(index)
    }

    fun updateHabit(type: HabitType, value: Int) {
        repository.updateHabit(type, value)
    }

    fun increaseHabit(type: HabitType) {
        val currentValue = getHabitValue(type)
        val step = getHabitStep(type)

        updateHabit(type, currentValue + step)
    }

    fun decreaseHabit(type: HabitType) {
        val currentValue = getHabitValue(type)
        val step = getHabitStep(type)

        updateHabit(type, currentValue - step)
    }

    fun addReminder(title: String, emoji: String, time: String) {
        repository.addReminder(
            Reminder(
                title = title,
                emoji = emoji,
                time = time,
                enabled = true
            )
        )

        viewModelScope.launch {
            try {
                cloudRepository.saveReminder(
                    userId = currentUserId,
                    title = title,
                    emoji = emoji,
                    time = time,
                    enabled = true
                )
            } catch (e: Exception) {
                Log.e("UpnViewModel", "Error saving reminder", e)
            }
        }
    }

    fun setLoggedUser(
        name: String,
        email: String
    ) {
        val cleanEmail = email.trim().lowercase()

        val safeName = name.ifBlank {
            cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
        }

        _habitGoals.value = UserGoalsManager.getGoals(
            context = appContext,
            userId = cleanEmail
        )

        currentUserId = cleanEmail

        val savedProgress = UserProgressManager.getProgress(
            context = appContext,
            userId = cleanEmail
        )

        val savedProfile = UserProfileManager.getProfile(
            context = appContext,
            userId = cleanEmail,
            name = safeName,
            email = cleanEmail
        )

        repository.resetForUser(
            savedProfile.copy(
                level = savedProgress.level,
                currentXp = savedProgress.currentXp,
                maxXp = savedProgress.maxXp
            )
        )

        repository.updateAccountSettings(
            state.value.accountSettings.copy(
                cloudSyncEnabled = SyncPreferences.isCloudSyncEnabled(appContext)
            )
        )

        loadTodayHabitsFromLocal(cleanEmail)
    }

    fun updateProfile(
        name: String = state.value.user.name,
        email: String = state.value.user.email,
        career: String = state.value.user.career,
        cycle: String = state.value.user.cycle,
        gender: Gender = state.value.user.gender,
        age: String = state.value.user.age,
        weight: String = state.value.user.weight,
        height: String = state.value.user.height
    ) {
        val updatedProfile = state.value.user.copy(
            name = name.ifBlank { state.value.user.name },
            email = email.ifBlank { state.value.user.email },
            career = career.ifBlank { state.value.user.career },
            cycle = cycle.ifBlank { state.value.user.cycle },
            gender = gender,
            age = age,
            weight = weight,
            height = height
        )

        repository.updateUserProfile(updatedProfile)

        UserProfileManager.saveProfile(
            context = appContext,
            userId = currentUserId,
            profile = updatedProfile
        )
    }

    fun updateNotifications(enabled: Boolean) {
        repository.updateAccountSettings(
            state.value.accountSettings.copy(
                notificationsEnabled = enabled
            )
        )
    }

    fun updateBiometric(enabled: Boolean) {
        repository.updateAccountSettings(
            state.value.accountSettings.copy(
                biometricEnabled = enabled
            )
        )
    }

    fun updatePrivateProfile(enabled: Boolean) {
        repository.updateAccountSettings(
            state.value.accountSettings.copy(
                privateProfileEnabled = enabled
            )
        )
    }

    fun updateCloudSync(enabled: Boolean) {
        SyncPreferences.setCloudSyncEnabled(appContext, enabled)

        repository.updateAccountSettings(
            state.value.accountSettings.copy(
                cloudSyncEnabled = enabled
            )
        )

        if (enabled) {
            WorkerScheduler.syncNow(appContext)
        }
    }

    private fun loadTodayHabitsFromLocal(userId: String) {
        viewModelScope.launch {
            val todayHabits = habitRepository.getUserHabitsByDate(userId, today())

            val latestByType = todayHabits
                .groupBy { it.habitType }
                .mapValues { (_, records) -> records.maxByOrNull { it.timestamp } }

            latestByType.forEach { (typeName, habit) ->
                val type = runCatching { HabitType.valueOf(typeName) }.getOrNull()
                val value = habit?.value

                if (type != null && value != null) {
                    updateHabit(type, value)
                }
            }
        }
    }

    private fun getHabitValue(type: HabitType): Int {
        return when (type) {
            HabitType.WATER -> state.value.waterGlasses
            HabitType.SLEEP -> state.value.sleepHours.toInt()
            HabitType.EXERCISE -> state.value.exerciseMinutes
            HabitType.FOOD -> state.value.meals
            HabitType.MOOD -> state.value.moodLevel
            HabitType.STUDY -> state.value.studyMinutes
        }
    }

    private fun getHabitStep(type: HabitType): Int {
        return when (type) {
            HabitType.EXERCISE -> STEP_EXERCISE
            HabitType.STUDY -> STEP_STUDY
            else -> STEP_DEFAULT
        }
    }

    private fun rewardXpForHabit(type: HabitType) {
        val xpEarned = when (type) {
            HabitType.WATER -> XP_WATER
            HabitType.SLEEP -> XP_SLEEP
            HabitType.EXERCISE -> XP_EXERCISE
            HabitType.FOOD -> XP_FOOD
            HabitType.MOOD -> XP_MOOD
            HabitType.STUDY -> XP_STUDY
        }

        val user = state.value.user

        var newLevel = user.level
        var newXp = user.currentXp + xpEarned
        val maxXp = user.maxXp

        var leveledUp = false

        while (newXp >= maxXp) {
            newXp -= maxXp
            newLevel++
            leveledUp = true
        }

        val updatedUser = user.copy(
            level = newLevel,
            currentXp = newXp,
            maxXp = maxXp
        )

        repository.updateUserProfile(updatedUser)

        UserProgressManager.saveProgress(
            context = appContext,
            userId = currentUserId,
            level = updatedUser.level,
            currentXp = updatedUser.currentXp,
            maxXp = updatedUser.maxXp
        )

        UserProfileManager.saveProfile(
            context = appContext,
            userId = currentUserId,
            profile = updatedUser
        )

        _levelUpMessage.value = if (leveledUp) {
            "🎉 ¡Felicidades! Subiste al nivel $newLevel. Sigue registrando tus hábitos."
        } else {
            null
        }
    }

    private var currentUserId = "demo-user"

    fun syncHabitToAws(
        type: HabitType,
        notes: String = "",
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val currentState = state.value

        val value = when (type) {
            HabitType.WATER -> currentState.waterGlasses
            HabitType.SLEEP -> currentState.sleepHours.toInt()
            HabitType.EXERCISE -> currentState.exerciseMinutes
            HabitType.FOOD -> currentState.meals
            HabitType.MOOD -> currentState.moodLevel
            HabitType.STUDY -> currentState.studyMinutes
        }

        val unit = when (type) {
            HabitType.WATER -> "vasos"
            HabitType.SLEEP -> "horas"
            HabitType.EXERCISE -> "min"
            HabitType.FOOD -> "comidas"
            HabitType.MOOD -> "nivel"
            HabitType.STUDY -> "min"
        }

        viewModelScope.launch {
            try {
                habitRepository.saveHabit(
                    HabitEntity(
                        userId = currentUserId,
                        date = today(),
                        habitType = type.name,
                        value = value,
                        unit = unit,
                        notes = notes,
                        synced = false
                    )
                )

                if (value > 0) {
                    rewardXpForHabit(type)
                } else {
                    _levelUpMessage.value = null
                }

                if (state.value.accountSettings.cloudSyncEnabled) {
                    WorkerScheduler.syncNow(appContext)

                    runCatching {
                        habitRepository.syncPendingHabits(cloudRepository)
                    }
                }

                onSuccess()
            } catch (e: Exception) {
                Log.e("UpnViewModel", "Error saving habit", e)
                onError(e.localizedMessage ?: "No se pudo guardar el hábito localmente.")
            }
        }
    }

    fun syncPendingHabitsNow(
        onSuccess: (Int) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val syncedCount = habitRepository.syncPendingHabits(cloudRepository)
                onSuccess(syncedCount)
            } catch (e: Exception) {
                Log.e("UpnViewModel", "Error syncing pending habits", e)
                onError(
                    e.localizedMessage
                        ?: "No se pudo sincronizar con AWS. Tus datos siguen guardados localmente."
                )
            }
        }
    }

    private fun today(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun clearLocalData(
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            habitRepository.clearLocalData()
            onComplete()
        }
    }

    fun generateMonthlyPdfReport(
        selectedMonth: Calendar,
        onSuccess: (Uri) -> Unit,
        onError: (String) -> Unit
    ) {
        val monthCopy = selectedMonth.clone() as Calendar

        viewModelScope.launch {
            try {
                val range = getMonthRange(monthCopy)

                val records = withContext(Dispatchers.IO) {
                    habitRepository.getUserHabitsBetweenDates(
                        userId = currentUserId,
                        startDate = range.first,
                        endDate = range.second
                    )
                }

                val uri = withContext(Dispatchers.IO) {
                    ReportPdfGenerator.createMonthlyReport(
                        context = appContext,
                        userName = state.value.user.name,
                        userEmail = state.value.user.email,
                        month = monthCopy,
                        records = records
                    )
                }

                onSuccess(uri)
            } catch (e: Exception) {
                Log.e("UpnViewModel", "Error generating PDF report", e)
                onError(e.localizedMessage ?: "No se pudo generar el reporte PDF.")
            }
        }
    }

    private fun getMonthRange(month: Calendar): Pair<String, String> {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        val start = (month.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
        }

        val end = (month.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
        }

        return formatter.format(start.time) to formatter.format(end.time)
    }

    fun updateHabitGoals(goals: UserHabitGoals) {
        _habitGoals.value = goals

        UserGoalsManager.saveGoals(
            context = appContext,
            userId = currentUserId,
            goals = goals
        )
    }
}

class UpnViewModelFactory(
    private val appContext: Context,
    private val repository: HealthRepository,
    private val habitRepository: HabitRepository,
    private val cloudRepository: AwsCloudRepository,
    private val updateWaterUseCase: UpdateWaterUseCase,
    private val updateSleepUseCase: UpdateSleepUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return UpnViewModel(
            appContext = appContext,
            repository = repository,
            habitRepository = habitRepository,
            cloudRepository = cloudRepository,
            updateWaterUseCase = updateWaterUseCase,
            updateSleepUseCase = updateSleepUseCase
        ) as T
    }
}
