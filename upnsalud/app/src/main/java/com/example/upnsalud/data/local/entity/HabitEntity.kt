package com.example.upnsalud.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Usuario logueado. En tu app será el correo normalizado.
    val userId: String,

    // Fecha del registro en formato yyyy-MM-dd
    val date: String,

    // WATER, SLEEP, EXERCISE, FOOD, MOOD, STUDY
    val habitType: String,

    // Valor registrado
    val value: Int,

    // Unidad que se enviará a AWS: vasos, horas, min, comidas, nivel
    val unit: String,

    // Notas opcionales
    val notes: String = "",

    // Momento exacto del registro local
    val timestamp: Long = System.currentTimeMillis(),

    // false = pendiente de sincronizar
    // true = ya subido correctamente a AWS
    val synced: Boolean = false
)