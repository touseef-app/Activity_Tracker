package com.weatec.weatecportalv3.features.categories.domain.repository

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.features.categories.data.Category
import com.weatec.weatecportalv3.features.categories.data.CategoryType
import com.weatec.weatecportalv3.features.categories.data.api.GetCategoriesRequest

interface CategoryRepository {

    suspend fun getCategoryTypes(): Result<List<CategoryType>>

    suspend fun getCategoryList(request: GetCategoriesRequest): Result<PaginationResponse<List<Category>>>

    suspend fun addCategory(category: Category): Result<String>

    suspend fun updateCategory(category: Category): Result<String>

    suspend fun deleteCategory(categoryId: Int): Result<String>

}