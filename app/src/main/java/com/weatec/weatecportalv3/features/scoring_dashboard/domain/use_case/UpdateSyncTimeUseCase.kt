package com.weatec.weatecportalv3.features.scoring_dashboard.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.scoring_dashboard.data.UpdateSyncTimeRequest
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.repository.ScoringDashboardRepository

class UpdateSyncTimeUseCase(private val repository: ScoringDashboardRepository) {
    suspend operator fun invoke(params: UpdateSyncTimeRequest): Result<NoData> {
        return repository.updateSyncTime(params)
    }
}