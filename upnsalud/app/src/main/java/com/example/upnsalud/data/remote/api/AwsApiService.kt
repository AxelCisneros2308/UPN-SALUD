package com.example.upnsalud.data.remote.api

import com.example.upnsalud.data.remote.dto.ApiResponse
import com.example.upnsalud.data.remote.dto.HabitRecordRequest
import com.example.upnsalud.data.remote.dto.HabitRecordResponse
import com.example.upnsalud.data.remote.dto.ReminderRequest
import com.example.upnsalud.data.remote.dto.ReminderResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface AwsApiService {

    @POST("habits")
    suspend fun saveHabit(
        @Header("x-api-key") apiKey: String,
        @Body request: HabitRecordRequest
    ): ApiResponse

    @GET("habits")
    suspend fun getHabits(
        @Header("x-api-key") apiKey: String,
        @Query("userId") userId: String,
        @Query("date") date: String
    ): HabitRecordResponse

    @POST("reminders")
    suspend fun saveReminder(
        @Header("x-api-key") apiKey: String,
        @Body request: ReminderRequest
    ): ApiResponse

    @GET("reminders")
    suspend fun getReminders(
        @Header("x-api-key") apiKey: String,
        @Query("userId") userId: String
    ): ReminderResponse
}