package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.incidents.data.IncidentLog
import com.weatec.weatecportalv3.features.incidents.data.api.GetIncidentLogsRequest
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class GetIncidentLogsWOPaginationUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(request: GetIncidentLogsRequest): Result<List<IncidentLog>> {
        return repository.getIncidentLogsWOPagination(request)
    }
}