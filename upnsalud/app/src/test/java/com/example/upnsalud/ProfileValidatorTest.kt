package com.example.upnsalud

import com.example.upnsalud.domain.validation.ProfileValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileValidatorTest {

    @Test
    fun edadValidaDebeEstarEntreDieciseisYTreintaYCinco() {
        assertTrue(ProfileValidator.isAgeValid("20 años"))
        assertFalse(ProfileValidator.isAgeValid("10 años"))
    }

    @Test
    fun pesoDebeEstarEnRangoValido() {
        assertTrue(ProfileValidator.isWeightValid("65"))
        assertFalse(ProfileValidator.isWeightValid("500"))
    }

    @Test
    fun alturaDebeEstarEnRangoValido() {
        assertTrue(ProfileValidator.isHeightValid("170"))
        assertFalse(ProfileValidator.isHeightValid("80"))
    }

    @Test
    fun carreraNoDebeEstarVacia() {
        assertTrue(ProfileValidator.isCareerValid("Ingeniería de Sistemas"))
        assertFalse(ProfileValidator.isCareerValid(""))
    }

    @Test
    fun cicloDebeTenerFormatoValido() {
        assertTrue(ProfileValidator.isCycleValid("Ciclo 5"))
        assertFalse(ProfileValidator.isCycleValid(""))
    }
}