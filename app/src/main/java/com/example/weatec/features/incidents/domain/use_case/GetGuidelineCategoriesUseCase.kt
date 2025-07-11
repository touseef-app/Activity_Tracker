package com.example.weatec.features.incidents.domain.use_case

import com.example.weatec.features.incidents.data.GuidelineCategory
import com.example.weatec.features.incidents.domain.repository.IncidentRepository

class GetGuidelineCategoriesUseCase(private val repository: IncidentRepository) {
    suspend operator fun invoke(): Result<List<GuidelineCategory>> {
        return repository.getGuidelineCategories()
    }
}