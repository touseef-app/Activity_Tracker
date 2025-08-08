package com.example.weatec.features.categories.domain.use_case

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.categories.data.Category
import com.example.weatec.features.categories.data.api.GetCategoriesRequest
import com.example.weatec.features.categories.domain.repository.CategoryRepository


class GetCategoryListUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(request: GetCategoriesRequest): Result<PaginationResponse<List<Category>>> {
        return repository.getCategoryList(request)
    }
}