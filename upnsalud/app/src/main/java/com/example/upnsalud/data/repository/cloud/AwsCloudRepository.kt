package com.example.upnsalud.data.repository.cloud

import com.example.upnsalud.data.local.entity.HabitEntity
import com.example.upnsalud.data.remote.api.AwsApiClient
import com.example.upnsalud.data.remote.api.AwsApiService
import com.example.upnsalud.data.remote.dto.HabitRecordRequest
import com.example.upnsalud.data.remote.dto.ReminderRequest
import com.example.upnsalud.domain.model.HabitType

class AwsCloudRepository(
    private val api: AwsApiService
) {

    suspend fun saveHabit(
        userId: String,
        date: String,
        habitType: HabitType,
        value: Int,
        unit: String,
        notes: String = ""
    ) {
        saveHabitRecord(
            HabitRecordRequest(
                userId = userId,
                date = date,
                habitType = habitType.name,
                value = value,
                unit = unit,
                notes = notes
            )
        )
    }

    suspend fun saveHabitRecord(habit: HabitEntity) {
        saveHabitRecord(
            HabitRecordRequest(
                userId = habit.userId,
                date = habit.date,
                habitType = habit.habitType,
                value = habit.value,
                unit = habit.unit,
                notes = habit.notes
            )
        )
    }

    private suspend fun saveHabitRecord(request: HabitRecordRequest) {
        val response = api.saveHabit(
            apiKey = AwsApiClient.apiKey,
            request = request
        )

        if (!response.error.isNullOrBlank()) {
            throw IllegalStateException(response.error)
        }
    }

    suspend fun saveReminder(
        userId: String,
        title: String,
        emoji: String,
        time: String,
        enabled: Boolean
    ) {
        val response = api.saveReminder(
            apiKey = AwsApiClient.apiKey,
            request = ReminderRequest(
                userId = userId,
                title = title,
                emoji = emoji,
                time = time,
                enabled = enabled
            )
        )

        if (!response.error.isNullOrBlank()) {
            throw IllegalStateException(response.error)
        }
    }
}
