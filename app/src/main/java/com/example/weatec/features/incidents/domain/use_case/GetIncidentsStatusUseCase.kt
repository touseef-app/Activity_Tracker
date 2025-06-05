package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.incidents.data.IncidentStatus
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class GetIncidentsStatusUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(): Result<List<IncidentStatus>> {
        return repository.getIncidentsStatus()
    }
}