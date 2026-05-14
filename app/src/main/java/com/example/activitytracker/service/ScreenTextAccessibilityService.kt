package com.example.activitytracker.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.example.activitytracker.ActivityTrackerApp
import com.example.activitytracker.data.sanitize.SensitiveTextSanitizer
import com.example.activitytracker.data.service.AccessibilityTextExtractor
import com.example.activitytracker.domain.model.ScreenTextEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class ScreenTextAccessibilityService : AccessibilityService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val lastEventByPackage = mutableMapOf<String, Pair<Long, Int>>() // pkg -> (ts, hash)

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString() ?: return
        if (SensitiveTextSanitizer.shouldIgnorePackage(pkg)) return

        val extracted = AccessibilityTextExtractor.extract(rootInActiveWindow)
        if (extracted.containsPasswordField) return

        val sanitized = SensitiveTextSanitizer.sanitize(extracted.text)
        if (sanitized.isBlank()) return

        val now = System.currentTimeMillis()
        val hash = sanitized.hashCode()
        val last = lastEventByPackage[pkg]
        if (last != null) {
            val (lastTs, lastHash) = last
            val tooSoon = (now - lastTs) < MIN_INTERVAL_MS
            val sameText = lastHash == hash
            if (tooSoon && sameText) return
        }
        lastEventByPackage[pkg] = now to hash

        val app = applicationContext as ActivityTrackerApp
        val useCase = app.appContainer.run { ingestScreenTextEventUseCase }

        val model = ScreenTextEvent(
            packageName = pkg,
            className = event.className?.toString(),
            eventType = event.eventType,
            capturedAt = now,
            windowTitle = null,
            screenText = sanitized,
            synced = false
        )

        serviceScope.launch {
            useCase(model)
        }
    }

    override fun onInterrupt() {
        // No-op
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private companion object {
        const val MIN_INTERVAL_MS = 30000L
    }
}

