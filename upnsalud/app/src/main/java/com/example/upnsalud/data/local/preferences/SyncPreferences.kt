package com.example.upnsalud.data.local.preferences

import android.content.Context

object SyncPreferences {

    private const val PREFS_NAME = "upn_sync_preferences"
    private const val KEY_CLOUD_SYNC_ENABLED = "cloud_sync_enabled"

    fun isCloudSyncEnabled(context: Context): Boolean {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_CLOUD_SYNC_ENABLED, true)
    }

    fun setCloudSyncEnabled(context: Context, enabled: Boolean) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_CLOUD_SYNC_ENABLED, enabled)
            .apply()
    }
}