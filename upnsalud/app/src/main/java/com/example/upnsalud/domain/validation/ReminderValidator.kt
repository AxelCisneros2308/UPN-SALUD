package com.example.upnsalud.domain.validation

object ReminderValidator {

    fun isTitleValid(title: String?): Boolean {
        return !title.isNullOrBlank() && title.trim().length >= 3
    }

    fun isTimeValid(time: String?): Boolean {
        if (time.isNullOrBlank()) return false

        val regex = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")
        return regex.matches(time.trim())
    }

    fun isEmojiValid(emoji: String?): Boolean {
        return !emoji.isNullOrBlank()
    }
}