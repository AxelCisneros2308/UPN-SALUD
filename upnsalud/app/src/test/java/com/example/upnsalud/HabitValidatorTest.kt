package com.example.upnsalud

import com.example.upnsalud.domain.model.HabitType
import com.example.upnsalud.domain.validation.HabitValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitValidatorTest {

    @Test
    fun aguaDebeEstarEntreCeroYVeinteVasos() {
        assertTrue(HabitValidator.isHabitValueValid(HabitType.WATER, 8))
        assertFalse(HabitValidator.isHabitValueValid(HabitType.WATER, 25))
    }

    @Test
    fun suenoDebeEstarEntreCeroYVeinticuatroHoras() {
        assertTrue(HabitValidator.isHabitValueValid(HabitType.SLEEP, 8))
        assertFalse(HabitValidator.isHabitValueValid(HabitType.SLEEP, 30))
    }

    @Test
    fun animoDebeEstarEntreUnoYCinco() {
        assertTrue(HabitValidator.isHabitValueValid(HabitType.MOOD, 4))
        assertFalse(HabitValidator.isHabitValueValid(HabitType.MOOD, 0))
    }

    @Test
    fun unidadDeAguaDebeSerVasos() {
        assertEquals("vasos", HabitValidator.getHabitUnit(HabitType.WATER))
    }

    @Test
    fun unidadDeEjercicioDebeSerMinutos() {
        assertEquals("min", HabitValidator.getHabitUnit(HabitType.EXERCISE))
    }
}