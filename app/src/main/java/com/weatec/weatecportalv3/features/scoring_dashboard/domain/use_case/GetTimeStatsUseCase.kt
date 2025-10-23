package com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case

import com.weatec.weatecportalv3.features.scoring_dashboard.data.ScoringDashboardStats
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.repository.ScoringDashboardRepository


class GetTimeStatsUseCase(private val repository: ScoringDashboardRepository) {
    suspend operator fun invoke(timezone: String): Result<ScoringDashboardStats> {
        return repository.getTimeStats(timezone)
    }
}