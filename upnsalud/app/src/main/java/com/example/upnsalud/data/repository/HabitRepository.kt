package com.example.upnsalud.data.repository

import com.example.upnsalud.data.local.dao.HabitDao
import com.example.upnsalud.data.local.entity.HabitEntity
import com.example.upnsalud.data.repository.cloud.AwsCloudRepository

class HabitRepository(
    private val habitDao: HabitDao
) {

    suspend fun saveHabit(habit: HabitEntity): Long {
        return habitDao.insertHabit(habit)
    }

    suspend fun getUserHabits(userId: String): List<HabitEntity> {
        return habitDao.getHabitsByUser(userId)
    }

    suspend fun getUserHabitsByDate(userId: String, date: String): List<HabitEntity> {
        return habitDao.getHabitsByUserAndDate(userId, date)
    }

    suspend fun getUserHabitsBetweenDates(
        userId: String,
        startDate: String,
        endDate: String
    ): List<HabitEntity> {
        return habitDao.getHabitsByUserBetweenDates(
            userId = userId,
            startDate = startDate,
            endDate = endDate
        )
    }

    suspend fun getPendingHabits(): List<HabitEntity> {
        return habitDao.getPendingHabits()
    }

    suspend fun markAsSynced(habit: HabitEntity) {
        habitDao.markAsSynced(habit.id)
    }

    suspend fun syncPendingHabits(cloudRepository: AwsCloudRepository): Int {
        val pendingHabits = habitDao.getPendingHabits()
        var syncedCount = 0

        for (habit in pendingHabits) {
            cloudRepository.saveHabitRecord(habit)
            habitDao.markAsSynced(habit.id)
            syncedCount++
        }

        return syncedCount
    }

    suspend fun clearLocalData() {
        habitDao.clearAll()
    }

}