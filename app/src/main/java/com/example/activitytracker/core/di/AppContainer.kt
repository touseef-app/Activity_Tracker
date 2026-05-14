package com.example.activitytracker.core.di

import android.content.Context
import com.example.activitytracker.data.local.AppDatabase
import com.example.activitytracker.data.repository.AccessibilityRepositoryImpl
import com.example.activitytracker.data.repository.PermissionRepositoryImpl
import com.example.activitytracker.data.repository.ScreenTextRepositoryImpl
import com.example.activitytracker.data.repository.UsageRepositoryImpl
import com.example.activitytracker.data.source.UsageStatsCollector
import com.example.activitytracker.data.upload.ScreenTextUploadGatewayNoOp
import com.example.activitytracker.data.upload.UploadGatewayNoOp
import com.example.activitytracker.domain.repository.AccessibilityRepository
import com.example.activitytracker.domain.repository.PermissionRepository
import com.example.activitytracker.domain.repository.ScreenTextRepository
import com.example.activitytracker.domain.repository.ScreenTextUploadGateway
import com.example.activitytracker.domain.repository.UploadGateway
import com.example.activitytracker.domain.repository.UsageRepository
import com.example.activitytracker.domain.usecase.CheckAccessibilityEnabledUseCase
import com.example.activitytracker.domain.usecase.CheckUsagePermissionUseCase
import com.example.activitytracker.domain.usecase.CollectUsageNowUseCase
import com.example.activitytracker.domain.usecase.GetRecentUsageUseCase
import com.example.activitytracker.domain.usecase.GetRecentScreenTextEventsUseCase
import com.example.activitytracker.domain.usecase.IngestScreenTextEventUseCase
import com.example.activitytracker.domain.usecase.UploadPendingScreenTextUseCase
import com.example.activitytracker.domain.usecase.UploadPendingUsageUseCase

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database by lazy { AppDatabase.create(appContext) }
    private val usageCollector by lazy { UsageStatsCollector(appContext) }

    val usageRepository: UsageRepository by lazy {
        UsageRepositoryImpl(
            appContext = appContext,
            sessionDao = database.appUsageSessionDao(),
            dailyDao = database.appUsageDailyDao(),
            usageStatsCollector = usageCollector
        )
    }

    val permissionRepository: PermissionRepository by lazy {
        PermissionRepositoryImpl(appContext)
    }

    val uploadGateway: UploadGateway by lazy { UploadGatewayNoOp() }

    val screenTextRepository: ScreenTextRepository by lazy {
        ScreenTextRepositoryImpl(database.screenTextEventDao())
    }
    val accessibilityRepository: AccessibilityRepository by lazy {
        AccessibilityRepositoryImpl(appContext)
    }
    val screenTextUploadGateway: ScreenTextUploadGateway by lazy {
        ScreenTextUploadGatewayNoOp()
    }

    val checkUsagePermissionUseCase: CheckUsagePermissionUseCase by lazy {
        CheckUsagePermissionUseCase(permissionRepository)
    }
    val checkAccessibilityEnabledUseCase: CheckAccessibilityEnabledUseCase by lazy {
        CheckAccessibilityEnabledUseCase(accessibilityRepository)
    }
    val collectUsageNowUseCase: CollectUsageNowUseCase by lazy {
        CollectUsageNowUseCase(usageRepository)
    }
    val getRecentUsageUseCase: GetRecentUsageUseCase by lazy {
        GetRecentUsageUseCase(usageRepository)
    }
    val uploadPendingUsageUseCase: UploadPendingUsageUseCase by lazy {
        UploadPendingUsageUseCase(usageRepository, uploadGateway)
    }

    val ingestScreenTextEventUseCase: IngestScreenTextEventUseCase by lazy {
        IngestScreenTextEventUseCase(screenTextRepository)
    }
    val getRecentScreenTextEventsUseCase: GetRecentScreenTextEventsUseCase by lazy {
        GetRecentScreenTextEventsUseCase(screenTextRepository)
    }
    val uploadPendingScreenTextUseCase: UploadPendingScreenTextUseCase by lazy {
        UploadPendingScreenTextUseCase(screenTextRepository, screenTextUploadGateway)
    }
}
