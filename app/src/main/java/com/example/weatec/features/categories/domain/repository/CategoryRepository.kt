package com.example.weatec.features.categories.domain.repository

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.categories.data.Category
import com.example.weatec.features.categories.data.CategoryType
import com.example.weatec.features.categories.data.api.GetCategoriesRequest

interface CategoryRepository {

    suspend fun getCategoryTypes(): Result<List<CategoryType>>

    suspend fun getCategoryList(request: GetCategoriesRequest): Result<PaginationResponse<List<Category>>>

    suspend fun addCategory(category: Category): Result<String>

    suspend fun updateCategory(category: Category): Result<String>

    suspend fun deleteCategory(categoryId: Int): Result<String>

}