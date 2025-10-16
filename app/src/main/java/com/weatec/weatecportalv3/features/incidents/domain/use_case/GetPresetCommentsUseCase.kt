package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.incidents.data.PresetComment
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class GetPresetCommentsUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(): Result<List<PresetComment>> {
        return repository.getPresetComments()
    }
}