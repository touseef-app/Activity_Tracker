package com.weatec.weatecportalv3.core.data.api

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Url
import retrofit2.Response

interface ExternalApiService {
    @POST
    suspend fun generateImageForApp(@Url fullUrl: String, @Body body: GetImageBrowserlessRequest): String

    @POST
    suspend fun getScrapeDataForApp(@Url fullUrl: String, @Body body: GetScrapeDataBrowserlessRequest): String

    @POST
    suspend fun testAPI(@Url fullUrl: String): Response<ApiResponse<NoData>>
}