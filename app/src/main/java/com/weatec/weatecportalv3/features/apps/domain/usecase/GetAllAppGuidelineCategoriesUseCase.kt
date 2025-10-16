package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.data.AppGuidelineCategory
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class GetAllAppGuidelineCategoriesUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(): Result<List<AppGuidelineCategory>> {
        return repository.getAllGuidelineCategories()
    }
}