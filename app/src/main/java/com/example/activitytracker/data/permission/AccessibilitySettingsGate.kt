package com.example.activitytracker.data.permission

import android.content.Intent
import android.provider.Settings

object AccessibilitySettingsGate {
    fun createAccessibilitySettingsIntent(): Intent {
        return Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}

