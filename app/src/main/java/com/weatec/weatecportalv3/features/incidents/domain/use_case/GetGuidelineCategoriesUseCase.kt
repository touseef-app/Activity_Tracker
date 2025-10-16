package com.weatec.weatecportalv3.features.incidents.domain.use_case

import com.weatec.weatecportalv3.features.incidents.data.GuidelineCategory
import com.weatec.weatecportalv3.features.incidents.domain.repository.IncidentRepository

class GetGuidelineCategoriesUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(): Result<List<GuidelineCategory>> {
        return repository.getGuidelineCategories()
    }
}