package com.example.weatec.features.categories.domain.use_case

import com.example.weatec.features.categories.data.CategoryType
import com.example.weatec.features.categories.domain.repository.CategoryRepository


class GetCategoryTypesUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(): Result<List<CategoryType>> {
        return repository.getCategoryTypes()
    }
}