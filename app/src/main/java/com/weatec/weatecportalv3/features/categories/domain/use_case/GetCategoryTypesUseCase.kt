package com.weatec.weatecportalv3.features.categories.domain.use_case

import com.weatec.weatecportalv3.features.categories.data.CategoryType
import com.weatec.weatecportalv3.features.categories.domain.repository.CategoryRepository


class GetCategoryTypesUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(): Result<List<CategoryType>> {
        return repository.getCategoryTypes()
    }
}