package com.example.weatec.core.data.api


/**
 * Created by Touseef Zia on 07/05/2025
 */
sealed class ApiResource<T>(
    val statusCode: Int? = null,
    val message: String? = null,
    val messageKey: String? = null,
    val data: T? = null,
    val meta: ServiceMeta? = null,
) {
    class Loading<T>(val isLoading: Boolean = false) : ApiResource<T>()
    class Error<T>(statusCode: Int, message: String, messageKey: String) : ApiResource<T>(statusCode = statusCode, message = message,messageKey = messageKey)
    class Success<T>(data: T,meta: ServiceMeta?) : ApiResource<T>(data = data, meta = meta)
}