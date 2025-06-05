package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.incidents.data.PresetComment
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class GetPresetCommentsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(): Result<List<PresetComment>> {
        return repository.getPresetComments()
    }
}