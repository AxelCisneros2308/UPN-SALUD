package com.example.upnsalud.data.local.dao

import androidx.room.*
import com.example.upnsalud.data.local.entity.HabitEntity

@Dao
interface HabitDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Query("SELECT * FROM habits WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getHabitsByUser(userId: String): List<HabitEntity>

    @Query("SELECT * FROM habits WHERE userId = :userId AND date = :date ORDER BY timestamp DESC")
    suspend fun getHabitsByUserAndDate(userId: String, date: String): List<HabitEntity>

    @Query("SELECT * FROM habits WHERE synced = 0 ORDER BY timestamp ASC")
    suspend fun getPendingHabits(): List<HabitEntity>

    @Query("UPDATE habits SET synced = 1 WHERE id = :habitId")
    suspend fun markAsSynced(habitId: Long)

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("DELETE FROM habits")
    suspend fun clearAll()

    @Query("""
    SELECT * FROM habits 
    WHERE userId = :userId 
    AND date BETWEEN :startDate AND :endDate 
    ORDER BY date ASC, timestamp ASC
""")
    suspend fun getHabitsByUserBetweenDates(
        userId: String,
        startDate: String,
        endDate: String
    ): List<HabitEntity>
}