package com.example.upnsalud.data.remote.dto

data class HabitRecordRequest(
    val userId: String,
    val date: String,
    val habitType: String,
    val value: Int,
    val unit: String,
    val notes: String = ""
)

data class ReminderRequest(
    val userId: String,
    val title: String,
    val emoji: String,
    val time: String,
    val enabled: Boolean = true
)

data class ApiResponse(
    val message: String? = null,
    val error: String? = null
)

data class HabitRecordResponse(
    val items: List<HabitRecordItem> = emptyList()
)

data class HabitRecordItem(
    val userId: String? = null,
    val sortKey: String? = null,
    val date: String? = null,
    val habitType: String? = null,
    val value: Int? = null,
    val unit: String? = null,
    val notes: String? = null
)

data class ReminderResponse(
    val items: List<ReminderItem> = emptyList()
)

data class ReminderItem(
    val userId: String? = null,
    val reminderId: String? = null,
    val title: String? = null,
    val emoji: String? = null,
    val time: String? = null,
    val enabled: Boolean? = null
)