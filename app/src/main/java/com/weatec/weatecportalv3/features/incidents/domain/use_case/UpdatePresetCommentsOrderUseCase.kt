package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.incidents.data.api.UpdatePresetCommentsOrderRequest
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class UpdatePresetCommentsOrderUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(params: UpdatePresetCommentsOrderRequest): Result<NoData> {
        return repository.updatePresetCommentsOrder(params)
    }
}