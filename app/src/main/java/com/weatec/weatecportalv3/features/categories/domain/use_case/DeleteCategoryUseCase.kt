package com.weatec.weatecportalv3.features.categories.domain.use_case

import com.weatec.weatecportalv3.features.categories.domain.repository.CategoryRepository


class DeleteCategoryUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(categoryId: Int): Result<String> {
        return repository.deleteCategory(categoryId)
    }
}