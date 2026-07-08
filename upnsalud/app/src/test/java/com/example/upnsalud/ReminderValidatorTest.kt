package com.example.upnsalud

import com.example.upnsalud.domain.validation.ReminderValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderValidatorTest {

    @Test
    fun tituloDeRecordatorioNoDebeEstarVacio() {
        assertTrue(ReminderValidator.isTitleValid("Tomar agua"))
        assertFalse(ReminderValidator.isTitleValid(""))
    }

    @Test
    fun tituloDebeTenerMinimoTresCaracteres() {
        assertTrue(ReminderValidator.isTitleValid("Dormir temprano"))
        assertFalse(ReminderValidator.isTitleValid("A"))
    }

    @Test
    fun horaDebeTenerFormatoCorrecto() {
        assertTrue(ReminderValidator.isTimeValid("08:30"))
        assertTrue(ReminderValidator.isTimeValid("23:59"))
    }

    @Test
    fun horaFueraDeRangoEsInvalida() {
        assertFalse(ReminderValidator.isTimeValid("25:00"))
        assertFalse(ReminderValidator.isTimeValid("12:99"))
    }

    @Test
    fun emojiNoDebeEstarVacio() {
        assertTrue(ReminderValidator.isEmojiValid("💧"))
        assertFalse(ReminderValidator.isEmojiValid(""))
    }
}