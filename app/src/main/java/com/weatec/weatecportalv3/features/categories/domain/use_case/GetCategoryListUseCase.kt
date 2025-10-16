package com.weatec.weatecportalv3.features.categories.domain.use_case

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.categories.data.Category
import com.weatec.weatecportalv3.features.categories.data.api.GetCategoriesRequest
import com.weatec.weatecportalv3.features.categories.domain.repository.CategoryRepository


class GetCategoryListUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(request: GetCategoriesRequest): Result<PaginationResponse<List<Category>>> {
        return repository.getCategoryList(request)
    }
}