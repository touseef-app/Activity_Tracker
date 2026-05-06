package com.example.activitytracker.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.activitytracker.ActivityTrackerApp

class UsageUploadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as ActivityTrackerApp
        return runCatching {
            val success = app.appContainer.uploadPendingUsageUseCase()
            if (success) Result.success() else Result.retry()
        }.getOrElse { Result.retry() }
    }
}
