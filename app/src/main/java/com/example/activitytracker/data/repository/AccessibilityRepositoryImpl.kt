package com.example.activitytracker.data.repository

import android.content.Context
import android.provider.Settings
import com.example.activitytracker.domain.repository.AccessibilityRepository

class AccessibilityRepositoryImpl(
    private val context: Context
) : AccessibilityRepository {
    override fun isScreenTextServiceEnabled(): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        return enabled.split(':').any { it.equals(SERVICE_ID, ignoreCase = true) }
    }

    private val SERVICE_ID: String
        get() = "${context.packageName}/com.example.activitytracker.service.ScreenTextAccessibilityService"
}

