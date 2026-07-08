package com.example.upnsalud.domain.validation

import com.example.upnsalud.domain.model.HabitType

object HabitValidator {

    fun isHabitValueValid(
        type: HabitType,
        value: Int
    ): Boolean {
        return when (type) {
            HabitType.WATER -> value in 0..20
            HabitType.SLEEP -> value in 0..24
            HabitType.EXERCISE -> value in 0..300
            HabitType.FOOD -> value in 0..10
            HabitType.MOOD -> value in 1..5
            HabitType.STUDY -> value in 0..600
        }
    }

    fun getHabitUnit(type: HabitType): String {
        return when (type) {
            HabitType.WATER -> "vasos"
            HabitType.SLEEP -> "horas"
            HabitType.EXERCISE -> "min"
            HabitType.FOOD -> "comidas"
            HabitType.MOOD -> "nivel"
            HabitType.STUDY -> "min"
        }
    }
}