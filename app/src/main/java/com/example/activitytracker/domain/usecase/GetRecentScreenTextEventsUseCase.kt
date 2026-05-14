package com.example.activitytracker.domain.usecase

import com.example.activitytracker.domain.model.ScreenTextEvent
import com.example.activitytracker.domain.repository.ScreenTextRepository
import kotlinx.coroutines.flow.Flow

class GetRecentScreenTextEventsUseCase(
    private val screenTextRepository: ScreenTextRepository
) {
    operator fun invoke(limit: Int = 50): Flow<List<ScreenTextEvent>> {
        return screenTextRepository.observeRecent(limit)
    }
}

