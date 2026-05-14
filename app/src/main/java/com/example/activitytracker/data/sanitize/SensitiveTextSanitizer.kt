package com.example.activitytracker.data.sanitize

object SensitiveTextSanitizer {
    private const val MAX_LEN = 800

    private val denylistedPackages = setOf(
        // Add packages you never want to capture from:
        "com.android.systemui"
    )

    fun shouldIgnorePackage(packageName: String): Boolean = packageName in denylistedPackages

    fun sanitize(raw: String): String {
        val normalized = raw
            .replace(Regex("\\s+"), " ")
            .trim()

        val truncated = if (normalized.length > MAX_LEN) normalized.take(MAX_LEN) else normalized

        // Conservative redactions (keep minimal; avoid false positives).
        return truncated
            .replace(Regex("(?i)bearer\\s+[a-z0-9\\-\\._~\\+\\/]+=*"), "bearer [REDACTED]")
            .replace(Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"), "[REDACTED_EMAIL]")
    }
}

