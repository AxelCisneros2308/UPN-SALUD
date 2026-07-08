package com.example.upnsalud.data.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.upnsalud.data.local.database.DatabaseProvider
import com.example.upnsalud.data.local.preferences.SyncPreferences
import com.example.upnsalud.data.remote.api.AwsApiClient
import com.example.upnsalud.data.repository.HabitRepository
import com.example.upnsalud.data.repository.cloud.AwsCloudRepository

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            if (!SyncPreferences.isCloudSyncEnabled(applicationContext)) {
                return Result.success()
            }

            val database = DatabaseProvider.getDatabase(applicationContext)
            val habitRepository = HabitRepository(database.habitDao())
            val cloudRepository = AwsCloudRepository(AwsApiClient.api)

            habitRepository.syncPendingHabits(cloudRepository)

            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Error syncing pending habits", e)
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
