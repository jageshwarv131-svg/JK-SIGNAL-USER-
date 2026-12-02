package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SignalRepository {

    suspend fun getActiveSignal(): Result<Signal?> = withContext(Dispatchers.IO) {
        try {
            val signals = SupabaseClient.api.getSignals(status = "eq.active", order = "created_at.desc")
            Result.success(signals.firstOrNull())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAppSettings(): Result<AppSettings?> = withContext(Dispatchers.IO) {
        try {
            val settings = SupabaseClient.api.getAppSettings(id = "eq.1")
            Result.success(settings.firstOrNull())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
