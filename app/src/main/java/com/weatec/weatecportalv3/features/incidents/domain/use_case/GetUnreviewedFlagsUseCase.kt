package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.incidents.data.api.UnreviewedFlagsResponse
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class GetUnreviewedFlagsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(): Result<UnreviewedFlagsResponse> {
        return repository.getUnreviewedFlags()
    }
}