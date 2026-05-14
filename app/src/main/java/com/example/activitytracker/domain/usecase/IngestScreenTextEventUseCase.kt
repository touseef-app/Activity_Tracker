package com.example.activitytracker.domain.usecase

import com.example.activitytracker.domain.model.ScreenTextEvent
import com.example.activitytracker.domain.repository.ScreenTextRepository

class IngestScreenTextEventUseCase(
    private val screenTextRepository: ScreenTextRepository
) {
    suspend operator fun invoke(event: ScreenTextEvent) {
        screenTextRepository.insertEvent(event)
    }
}

