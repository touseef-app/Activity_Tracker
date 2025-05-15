package com.example.weatec.features.dashboard.domain.use_case

import com.example.weatec.core.data.api.User
import com.example.weatec.features.dashboard.data.api.UnreviewedFilterUsersInfo
import com.example.weatec.features.dashboard.domain.repository.DashboardRepository

class GetUsersForUnreviewedFilterUseCase(private val dashboardRepository: DashboardRepository) {
    suspend operator fun invoke(roleId: Int): Result<List<User>>  {
        return dashboardRepository.getUsersForUnreviewedFilter(filterInfo = UnreviewedFilterUsersInfo(roleId = roleId, pagination = "false"))
    }
}