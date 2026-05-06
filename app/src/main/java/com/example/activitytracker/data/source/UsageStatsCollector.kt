package com.example.activitytracker.data.source

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import com.example.activitytracker.data.source.model.RawUsageDaily
import com.example.activitytracker.data.source.model.RawUsageSession

class UsageStatsCollector(
    context: Context
) {
    private val usageStatsManager: UsageStatsManager =
        context.getSystemService(UsageStatsManager::class.java)
    private val packageManager: PackageManager = context.packageManager

    fun collectSessions(startMillis: Long, endMillis: Long): List<RawUsageSession> {
        val events = usageStatsManager.queryEvents(startMillis, endMillis)
        val currentForegroundByPackage = mutableMapOf<String, Long>()
        val sessions = mutableListOf<RawUsageSession>()
        val event = UsageEvents.Event()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val packageName = event.packageName ?: continue
            val timestamp = event.timeStamp
            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED,
                UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                    currentForegroundByPackage[packageName] = timestamp
                }

                UsageEvents.Event.ACTIVITY_PAUSED,
                UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                    val start = currentForegroundByPackage.remove(packageName) ?: continue
                    if (timestamp > start) {
                        sessions += RawUsageSession(
                            packageName = packageName,
                            appName = resolveAppName(packageName),
                            startTimestamp = start,
                            endTimestamp = timestamp,
                            durationMillis = timestamp - start
                        )
                    }
                }
            }
        }
        return sessions
    }

    fun collectDaily(startMillis: Long, endMillis: Long): List<RawUsageDaily> {
        return usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startMillis,
            endMillis
        ).orEmpty().mapNotNull { usage ->
            if (usage.totalTimeInForeground <= 0L) return@mapNotNull null
            RawUsageDaily(
                packageName = usage.packageName,
                appName = resolveAppName(usage.packageName),
                dayStartTimestamp = usage.firstTimeStamp,
                totalForegroundMillis = usage.totalTimeInForeground
            )
        }
    }

    private fun resolveAppName(packageName: String): String {
        return try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (_: Exception) {
            packageName
        }
    }
}
