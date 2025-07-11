package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.incidents.data.api.UnreviewedFlagsResponse
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class GetUnreviewedFlagsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(): Result<UnreviewedFlagsResponse> {
        return repository.getUnreviewedFlags()
    }
}