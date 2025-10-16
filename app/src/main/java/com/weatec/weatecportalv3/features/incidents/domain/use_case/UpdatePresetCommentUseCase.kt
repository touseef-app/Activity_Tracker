package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.incidents.data.PresetComment
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository


class UpdatePresetCommentUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(comment: PresetComment): Result<NoData> {
        return repository.updatePresetComment(comment)
    }
}