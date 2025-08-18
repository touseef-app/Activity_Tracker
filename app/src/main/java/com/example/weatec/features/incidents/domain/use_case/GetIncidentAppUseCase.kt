package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.apps.data.App
import com.example.weatec.features.incidents.data.Incident
import com.example.weatec.features.incidents.data.IncidentApp
import com.example.weatec.features.incidents.domain.repository.IncidentRepository
import com.example.weatec.features.usage_record.domain.repository.EventsRepository


class GetIncidentAppUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(incidentId: Int): Result<IncidentApp?> {
        return repository.getIncidentApp(incidentId)
    }
}