package com.example.upnsalud

import com.example.upnsalud.domain.validation.AuthValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun emailVacioEsInvalido() {
        assertFalse(AuthValidator.isEmailValid(""))
        assertFalse(AuthValidator.isEmailValid(null))
    }

    @Test
    fun emailConFormatoCorrectoEsValido() {
        assertTrue(AuthValidator.isEmailValid("usuario@upn.edu.pe"))
    }

    @Test
    fun passwordMenorAOchoCaracteresEsInvalido() {
        assertFalse(AuthValidator.isPasswordValid("12345"))
    }

    @Test
    fun passwordConOchoOMasCaracteresEsValido() {
        assertTrue(AuthValidator.isPasswordValid("12345678"))
    }

    @Test
    fun passwordsDebenCoincidir() {
        assertTrue(AuthValidator.passwordsMatch("Clave123", "Clave123"))
        assertFalse(AuthValidator.passwordsMatch("Clave123", "Clave456"))
    }

    @Test
    fun codigoDeRecuperacionDebeSerValido() {
        assertTrue(AuthValidator.isResetCodeValid("123456"))
        assertFalse(AuthValidator.isResetCodeValid(""))
    }
}