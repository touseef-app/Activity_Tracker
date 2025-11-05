package com.weatec.weatecportalv3.features.dashboard.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.dashboard.data.api.DismissCommentsRequest
import com.weatec.weatecportalv3.features.dashboard.domain.repository.DashboardRepository

class DismissCommentsUseCase(private val dashboardRepository: DashboardRepository) {
    suspend operator fun invoke(params: DismissCommentsRequest): Result<NoData> {
        return dashboardRepository.dismissComments(params)
    }
}