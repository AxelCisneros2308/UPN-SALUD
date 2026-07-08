package com.example.upnsalud.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.upnsalud.data.local.dao.HabitDao
import com.example.upnsalud.data.local.entity.HabitEntity

@Database(
    entities = [HabitEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
}