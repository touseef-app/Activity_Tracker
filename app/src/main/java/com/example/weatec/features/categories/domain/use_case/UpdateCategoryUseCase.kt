package com.example.weatec.features.categories.domain.use_case

import com.example.weatec.features.categories.data.Category
import com.example.weatec.features.categories.domain.repository.CategoryRepository


class UpdateCategoryUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(request: Category): Result<String> {
        return repository.updateCategory(request)
    }
}