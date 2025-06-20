package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.incidents.data.RefLevel
import com.example.weatec.features.incidents.data.UnacceptableIncidentSetting
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class GetUnacceptableIncidentSettingUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(): Result<UnacceptableIncidentSetting> {
        return repository.getUnacceptableIncidentSetting()
    }
}