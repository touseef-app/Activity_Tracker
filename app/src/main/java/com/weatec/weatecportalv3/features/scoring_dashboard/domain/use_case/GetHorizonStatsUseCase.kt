package com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case

import com.weatec.weatecportalv3.features.scoring_dashboard.data.ScoringDashboardHorizonStats
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.repository.ScoringDashboardRepository

class GetHorizonStatsUseCase(private val repository: ScoringDashboardRepository) {
    suspend operator fun invoke(): Result<ScoringDashboardHorizonStats> {
        return repository.getHorizonStats()
    }
}