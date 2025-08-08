package com.example.weatec.features.categories.data.api

import retrofit2.http.GET
import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.NoData
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.features.categories.data.Category
import com.example.weatec.features.categories.data.CategoryType
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path

interface CategoryService {

    @GET(GET_CATEGORY_TYPES)
    suspend fun getCategoryTypes(): Response<ApiResponse<List<CategoryType>>>

    @POST(GET_CATEGORIES_LIST)
    suspend fun getCategoryList(@Body body: GetCategoriesRequest): Response<ApiResponse<PaginationResponse<List<Category>>>>

    @POST(CATEGORIES)
    suspend fun addCategory(@Body body: Category): Response<ApiResponse<Category>>

    @POST(CATEGORY)
    suspend fun updateCategory(
        @Path("category_id") categoryId: Int,
        @Body body: Category): Response<ApiResponse<NoData>>

    @DELETE(CATEGORY)
    suspend fun deleteCategory(@Path("category_id") categoryId: Int): Response<ApiResponse<NoData>>

    companion object EndPoint {
        const val GET_CATEGORY_TYPES = "categories/get_category_types"
        const val GET_CATEGORIES_LIST = "categories/filter"
        const val CATEGORIES = "categories"
        const val CATEGORY = "categories/{category_id}"
    }

}