package com.example.weatec.features.categories.domain.use_case

import com.example.weatec.features.categories.domain.repository.CategoryRepository


class DeleteCategoryUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(categoryId: Int): Result<String> {
        return repository.deleteCategory(categoryId)
    }
}