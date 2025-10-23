package com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case

import com.weatec.weatecportalv3.features.scoring_dashboard.data.ScoringDashboardStats
import com.weatec.weatecportalv3.features.scoring_dashboard.data.UptimeInfo
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.repository.ScoringDashboardRepository

class GetUptimeUseCase(private val repository: ScoringDashboardRepository) {
    suspend operator fun invoke(): Result<UptimeInfo> {
        return repository.getUpTime()
    }
}