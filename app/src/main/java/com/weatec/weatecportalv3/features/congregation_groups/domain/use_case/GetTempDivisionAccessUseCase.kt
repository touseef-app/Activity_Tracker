package com.weatec.weatecportalv3.features.congregation_groups.domain.use_case

import com.weatec.weatecportalv3.features.congregation_groups.data.DivisionAccess
import com.weatec.weatecportalv3.features.congregation_groups.domain.repository.CongregationRepository

class GetTempDivisionAccessUseCase(private val repository: CongregationRepository) {
    suspend operator fun invoke(userId: Int): Result<DivisionAccess> {
        return repository.getTempDivisionAccess(userId)
    }
}