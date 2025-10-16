package com.weatec.weatecportalv3.features.categories.domain.use_case

import com.weatec.weatecportalv3.features.categories.data.Category
import com.weatec.weatecportalv3.features.categories.domain.repository.CategoryRepository


class UpdateCategoryUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(request: Category): Result<String> {
        return repository.updateCategory(request)
    }
}