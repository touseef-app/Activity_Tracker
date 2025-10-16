package com.weatec.weatecportalv3.features.congregation_groups.domain.use_case

import com.weatec.weatecportalv3.features.congregation_groups.data.WmrcGroupData
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository

class GetWmrcGroupUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(id: Int): Result<List<WmrcGroupData>> {
        return repository.getWmrcGroup(id)
    }
}