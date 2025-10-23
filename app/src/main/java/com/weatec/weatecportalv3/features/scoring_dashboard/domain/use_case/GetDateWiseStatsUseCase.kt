package com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case

import com.weatec.weatecportalv3.features.scoring_dashboard.data.DateWiseStats
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.repository.ScoringDashboardRepository

class GetDateWiseStatsUseCase(private val repository: ScoringDashboardRepository) {
    suspend operator fun invoke(
        timezone: String,
        startDate: String,
        endDate: String,
    ): Result<DateWiseStats> {
        return repository.getDateWiseStats(timezone, startDate, endDate)
    }
}