package com.weatec.weatecportalv3.features.apps.domain.usecase

import com.weatec.weatecportalv3.features.apps.data.AppGuidelineCategory
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository


class UpdateAppGuidelineCategoryUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(body: AppGuidelineCategory): Result<String> {
        return repository.updateGuidelineCategory(body)
    }
}