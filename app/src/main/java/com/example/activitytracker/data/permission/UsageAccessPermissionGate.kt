package com.example.activitytracker.data.permission

import android.content.Intent
import android.provider.Settings

object UsageAccessPermissionGate {
    fun createUsageAccessSettingsIntent(): Intent {
        return Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
