package com.example.upnsalud.domain.validation

object AuthValidator {

    fun isEmailValid(email: String?): Boolean {
        if (email.isNullOrBlank()) return false

        return email.contains("@") &&
                email.contains(".") &&
                email.trim().length >= 6
    }

    fun isPasswordValid(password: String?): Boolean {
        if (password.isNullOrBlank()) return false

        return password.length >= 8
    }

    fun passwordsMatch(
        password: String?,
        confirmPassword: String?
    ): Boolean {
        if (password.isNullOrBlank()) return false
        if (confirmPassword.isNullOrBlank()) return false

        return password == confirmPassword
    }

    fun isResetCodeValid(code: String?): Boolean {
        if (code.isNullOrBlank()) return false

        return code.trim().length >= 4
    }
}