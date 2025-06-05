package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.incidents.data.PresetComment
import com.example.weatec.features.incidents.domain.repository.IncidentRepository


class CreatePresetCommentUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(comment: PresetComment): Result<NoData> {
        return repository.createPresetComment(comment)
    }
}