package com.example.activitytracker.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.activitytracker.ActivityTrackerApp

class CollectUsageWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as ActivityTrackerApp
        val now = System.currentTimeMillis()
        val oneDayAgo = now - ONE_DAY_MILLIS
        return runCatching {
            app.appContainer.collectUsageNowUseCase(
                windowStartMillis = oneDayAgo,
                windowEndMillis = now
            )
            Result.success()
        }.getOrElse { Result.retry() }
    }

    private companion object {
        const val ONE_DAY_MILLIS = 24L * 60L * 60L * 1000L
    }
}
