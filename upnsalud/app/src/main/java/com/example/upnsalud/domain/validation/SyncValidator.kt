package com.example.upnsalud.domain.validation

object SyncValidator {

    fun shouldSync(
        cloudSyncEnabled: Boolean,
        hasInternet: Boolean,
        hasPendingData: Boolean
    ): Boolean {
        return cloudSyncEnabled && hasInternet && hasPendingData
    }

    fun shouldKeepPending(
        cloudSyncEnabled: Boolean,
        hasInternet: Boolean
    ): Boolean {
        return !cloudSyncEnabled || !hasInternet
    }

    fun isSyncedAfterSuccess(
        awsResponseSuccess: Boolean
    ): Boolean {
        return awsResponseSuccess
    }
}