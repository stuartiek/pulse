package com.example.pulse.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.pulse.db.AppDatabase
import com.example.pulse.repository.PulseRepository

class StatusSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val database = AppDatabase.getDatabase(applicationContext)
            val repository = PulseRepository(serviceDao = database.serviceDao())
            repository.refreshServices()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}