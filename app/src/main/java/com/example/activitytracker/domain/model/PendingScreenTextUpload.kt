package com.example.activitytracker.domain.model

data class PendingScreenTextUpload(
    val events: List<ScreenTextEvent>
) {
    val isEmpty: Boolean
        get() = events.isEmpty()
}
