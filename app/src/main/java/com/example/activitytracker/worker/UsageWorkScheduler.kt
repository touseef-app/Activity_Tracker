package com.example.activitytracker.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object UsageWorkScheduler {
    const val COLLECT_WORK_NAME = "collect_usage_periodic"
    const val UPLOAD_WORK_NAME = "upload_usage_periodic"
    const val SCREEN_TEXT_UPLOAD_WORK_NAME = "upload_screen_text_periodic"

    fun enqueuePeriodic(context: Context) {
        val workManager = WorkManager.getInstance(context)

        val collectRequest = PeriodicWorkRequestBuilder<CollectUsageWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()
        workManager.enqueueUniquePeriodicWork(
            COLLECT_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            collectRequest
        )

        val uploadRequest = PeriodicWorkRequestBuilder<UsageUploadWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()
        workManager.enqueueUniquePeriodicWork(
            UPLOAD_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            uploadRequest
        )

        val screenTextUploadRequest = PeriodicWorkRequestBuilder<ScreenTextUploadWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()
        workManager.enqueueUniquePeriodicWork(
            SCREEN_TEXT_UPLOAD_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            screenTextUploadRequest
        )
    }

    fun enqueueCollectNow(context: Context) {
        WorkManager.getInstance(context).enqueue(
            OneTimeWorkRequestBuilder<CollectUsageWorker>().build()
        )
    }
}
