package com.example.upnsalud.domain.model

data class UserProfile(
    val name: String = "",
    val email: String = "",
    val career: String = "Estudiante UPN",
    val cycle: String = "",
    val age: String = "",
    val weight: String = "",
    val height: String = "",
    val gender: Gender = Gender.UNSPECIFIED,
    val level: Int = 1,
    val currentXp: Int = 0,
    val maxXp: Int = 1000
)

enum class HabitType(
    val title: String,
    val emoji: String,
    val subtitle: String
) {
    WATER("Agua", "💧", "6 / 8 vasos"),
    SLEEP("Sueño", "🌙", "6.5 / 8 h"),
    EXERCISE("Ejercicio", "👟", "30 / 60 min"),
    FOOD("Alimentación", "🥗", "3 comidas"),
    MOOD("Ánimo / Estrés", "🙂", "4 / 5"),
    STUDY("Tiempo de estudio", "📖", "Registrar")
}

enum class Gender {
    MALE,
    FEMALE,
    OTHER,
    UNSPECIFIED
}

data class Reminder(
    val title: String,
    val emoji: String,
    val time: String,
    val enabled: Boolean
)

data class HealthState(
    val user: UserProfile = UserProfile(),
    val progress: Int = 0,
    val waterGlasses: Int = 0,
    val sleepHours: Float = 0f,
    val exerciseMinutes: Int = 0,
    val meals: Int = 0,
    val moodLevel: Int = 0,
    val studyMinutes: Int = 0,
    val selectedGoals: Set<String> = emptySet(),
    val reminders: List<Reminder> = emptyList(),
    val accountSettings: AccountSettings = AccountSettings()
)

data class AccountSettings(
    val notificationsEnabled: Boolean = true,
    val biometricEnabled: Boolean = false,
    val privateProfileEnabled: Boolean = true,
    val cloudSyncEnabled: Boolean = true
)