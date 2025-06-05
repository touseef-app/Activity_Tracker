package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.core.data.api.NoData
import com.example.weatec.features.incidents.data.api.UpdatePresetCommentsOrderRequest
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class UpdatePresetCommentsOrderUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(params: UpdatePresetCommentsOrderRequest): Result<NoData> {
        return repository.updatePresetCommentsOrder(params)
    }
}