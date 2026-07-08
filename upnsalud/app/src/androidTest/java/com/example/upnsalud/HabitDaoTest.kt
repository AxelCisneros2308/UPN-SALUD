package com.example.upnsalud

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upnsalud.data.local.dao.HabitDao
import com.example.upnsalud.data.local.database.AppDatabase
import com.example.upnsalud.data.local.entity.HabitEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HabitDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: HabitDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.habitDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndRetrieveHabit() {
        val habit = HabitEntity(
            userId = "test@upn.edu.pe",
            date = "2026-06-16",
            habitType = "WATER",
            value = 8,
            unit = "vasos",
            synced = false
        )

        val id = dao.insertHabit(habit)
        assertTrue(id > 0)

        val habits = dao.getHabitsByUserAndDate("test@upn.edu.pe", "2026-06-16")
        assertEquals(1, habits.size)
        assertEquals("WATER", habits[0].habitType)
        assertEquals(8, habits[0].value)
    }

    @Test
    fun markHabitAsSynced() {
        val habit = HabitEntity(
            userId = "user@upn.edu.pe",
            date = "2026-06-16",
            habitType = "SLEEP",
            value = 7,
            unit = "horas",
            synced = false
        )

        val id = dao.insertHabit(habit)
        dao.markAsSynced(id)

        val pending = dao.getPendingHabits()
        assertTrue(pending.isEmpty())
    }

    @Test
    fun getHabitsByUserBetweenDates() {
        dao.insertHabit(
            HabitEntity(
                userId = "user@upn.edu.pe",
                date = "2026-06-15",
                habitType = "WATER",
                value = 6,
                unit = "vasos",
                synced = true
            )
        )

        dao.insertHabit(
            HabitEntity(
                userId = "user@upn.edu.pe",
                date = "2026-06-16",
                habitType = "EXERCISE",
                value = 30,
                unit = "min",
                synced = true
            )
        )

        dao.insertHabit(
            HabitEntity(
                userId = "user@upn.edu.pe",
                date = "2026-06-17",
                habitType = "FOOD",
                value = 3,
                unit = "comidas",
                synced = true
            )
        )

        val results = dao.getHabitsByUserBetweenDates(
            userId = "user@upn.edu.pe",
            startDate = "2026-06-15",
            endDate = "2026-06-16"
        )

        assertEquals(2, results.size)
    }

    @Test
    fun clearAllRemovesAllHabits() {
        dao.insertHabit(
            HabitEntity(
                userId = "user@upn.edu.pe",
                date = "2026-06-16",
                habitType = "MOOD",
                value = 4,
                unit = "/ 5",
                synced = false
            )
        )

        dao.clearAll()

        val habits = dao.getHabitsByUser("user@upn.edu.pe")
        assertTrue(habits.isEmpty())
    }
}
