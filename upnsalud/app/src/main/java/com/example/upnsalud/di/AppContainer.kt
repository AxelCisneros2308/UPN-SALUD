package com.example.upnsalud.di

import android.content.Context
import com.example.upnsalud.data.local.database.DatabaseProvider
import com.example.upnsalud.data.remote.api.AwsApiClient
import com.example.upnsalud.data.repository.HabitRepository
import com.example.upnsalud.data.repository.InMemoryHealthRepository
import com.example.upnsalud.data.repository.cloud.AwsCloudRepository
import com.example.upnsalud.domain.repository.HealthRepository
import com.example.upnsalud.domain.usecase.UpdateSleepUseCase
import com.example.upnsalud.domain.usecase.UpdateWaterUseCase

object AppContainer {

    private var _habitRepository: HabitRepository? = null
    val habitRepository: HabitRepository
        get() = _habitRepository
            ?: throw IllegalStateException("AppContainer.init(context) must be called before accessing habitRepository")

    fun init(context: Context) {
        val database = DatabaseProvider.getDatabase(context.applicationContext)
        _habitRepository = HabitRepository(database.habitDao())
    }

    val repository: HealthRepository by lazy {
        InMemoryHealthRepository()
    }

    val updateWaterUseCase: UpdateWaterUseCase by lazy {
        UpdateWaterUseCase(repository)
    }

    val updateSleepUseCase: UpdateSleepUseCase by lazy {
        UpdateSleepUseCase(repository)
    }

    val cloudRepository: AwsCloudRepository by lazy {
        AwsCloudRepository(AwsApiClient.api)
    }
}