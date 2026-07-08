package com.example.upnsalud.domain.usecase

import com.example.upnsalud.domain.repository.HealthRepository

class UpdateWaterUseCase(
    private val repository: HealthRepository
) {
    operator fun invoke(glasses: Int) {
        repository.updateWater(glasses)
    }
}

class UpdateSleepUseCase(
    private val repository: HealthRepository
) {
    operator fun invoke(hours: Float) {
        repository.updateSleep(hours)
    }
}