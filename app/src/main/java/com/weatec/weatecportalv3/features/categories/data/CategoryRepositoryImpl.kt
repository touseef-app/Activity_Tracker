package com.weatec.weatecportalv3.features.categories.data

import android.content.Context
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.categories.domain.repository.CategoryRepository
import com.weatec.weatecportalv3.features.categories.data.api.CategoryService
import com.weatec.weatecportalv3.features.categories.data.api.GetCategoriesRequest


class CategoryRepositoryImpl(
    private val context: Context,
    private val service: CategoryService
) : CategoryRepository, BaseRepository(context = context) {

    override suspend fun getCategoryTypes(): Result<List<CategoryType>> {
        return getResult(
            apiCall = { service.getCategoryTypes() },
            mapper = { it.data }
        )
    }

    override suspend fun getCategoryList(request: GetCategoriesRequest): Result<PaginationResponse<List<Category>>> {
        return getResult(
            apiCall = { service.getCategoryList(request) },
            mapper = { it.data }
        )
    }

    override suspend fun addCategory(category: Category): Result<String> {
        return getResult(
            apiCall = { service.addCategory(category) },
            mapper = { it.message }
        )
    }

    override suspend fun updateCategory(category: Category): Result<String> {
        return getResult(
            apiCall = { service.updateCategory(category.categoryId ?: 0, category) },
            mapper = { it.message }
        )
    }

    override suspend fun deleteCategory(categoryId: Int): Result<String> {
        return getResult(
            apiCall = { service.deleteCategory(categoryId) },
            mapper = { it.message}
        )
    }

}