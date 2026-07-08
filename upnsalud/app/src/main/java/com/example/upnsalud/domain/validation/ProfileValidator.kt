package com.example.upnsalud.domain.validation

object ProfileValidator {

    fun isAgeValid(age: String?): Boolean {
        val number = age
            ?.replace("años", "")
            ?.trim()
            ?.toIntOrNull()

        return number != null && number in 16..35
    }

    fun isWeightValid(weight: String?): Boolean {
        val number = weight?.trim()?.toDoubleOrNull()

        return number != null && number in 30.0..200.0
    }

    fun isHeightValid(height: String?): Boolean {
        val number = height?.trim()?.toDoubleOrNull()

        return number != null && number in 120.0..220.0
    }

    fun isCareerValid(career: String?): Boolean {
        return !career.isNullOrBlank()
    }

    fun isCycleValid(cycle: String?): Boolean {
        return !cycle.isNullOrBlank() && cycle.contains("Ciclo")
    }
}