package com.weatec.weatecportalv3.core.domain.repository

import android.content.Context
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.data.api.ApiResource
import com.weatec.weatecportalv3.core.data.api.ApiResponse
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Response
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeoutException


/**
 * Created by Touseef Zia on 07/05/2025
 */
open class BaseRepository(
    private val context: Context
) {

    protected suspend fun <T, R> getResult(
        apiCall: suspend () -> Response<ApiResponse<T>>,
        mapper: (ApiResponse<T>) -> R
    ): Result<R> {
        try {
            val response = apiCall()
            if (response.isSuccessful) {
                val parsedResponse = response.body() as ApiResponse<T>
                return Result.success(mapper(parsedResponse))
            }
            val error = handleError(response.errorBody(), response.code())
            val ex = NetworkException(
                error.first, error.second, error.third
            )
            return Result.failure(ex)
        } catch (exception: Exception) {
            println(exception.toString())
            val exp = handleException(exception = exception).let {
                NetworkException(
                    it.first, it.second, ""
                )
            }
            return Result.failure(exp)
        }
    }

    fun handleError(errorBody: ResponseBody?, code: Int): Triple<Int, String, String> {
        val error = context.getString(R.string.bad_request_error)
        return when (code) {
//            401 -> {
//                Triple(400, error, "")
//            }

            404, 401 -> {
                val errorBodyString = errorBody?.string()
                val err = if (!errorBodyString.isNullOrEmpty()) {
                    val errorResponse = JSONObject(errorBodyString)
                    if (errorResponse.has("message")) {
                        errorResponse.getString("message")
                    } else {
                        error
                    }
                } else {
                    error
                }
                Triple(404, err ?: error, "")
            }

            500, 502, 503 -> {
                val errorBodyString = errorBody?.string()
                val err = if (!errorBodyString.isNullOrEmpty()) {
                    val errorResponse = JSONObject(errorBodyString)
                    if (errorResponse.has("message")) {
                        errorResponse.getString("message")
                    } else {
                        error
                    }
                } else {
                    error
                }
                Triple(500, err ?: error, "")
            }

            else -> {
                var errorKey = ""
                var errorMessage = context.getString(R.string.something_went_wrong_please_try_again)
                if (errorBody != null) {
                    val errorBodyString = errorBody.string()
                    if (errorBodyString.isNotEmpty()) {
                        val errorResponse = JSONObject(errorBodyString)
                        if (errorResponse.has("errors")) {
                            val errors = errorResponse.optJSONObject("errors")
                            // Check if errors JSONObject is not null
                            if (errors != null) {
                                // Get the first key in the errors JSONObject
                                val key = errors.keys().next()
                                if (!key.isNullOrEmpty()) {
                                    // Get the value corresponding to the error key
                                    val arr = errors.getJSONArray(key)
                                    if (arr.length() > 0) {
                                        errorMessage = arr.getString(0)
                                        errorKey = errorBodyString
                                    }
                                }
                            }
                        } else if (errorResponse.has("message")) {
                            val message: String? = errorResponse.getString("message")
                            if (!message.isNullOrEmpty()) {
                                errorMessage = message
                            }
                        }
                    }
                }
                Triple(code, errorMessage, errorKey)
            }
        }
    }

    fun handleException(exception: Exception): Pair<Int, String> {
        return when (exception) {
            is UnknownHostException -> {
                Pair(
                    -1,
                    context.getString(R.string.no_internet_connection)
                )
            }

            is TimeoutException, is SocketTimeoutException -> {
                // 408: http status code for request timeout
                Pair(
                    408,
                    context.getString(R.string.server_error)
                )
            }

            else -> {
                //Pair(-1, exception.message ?: exception.toString())
                Pair(
                    -1,
                    context.getString(R.string.something_went_wrong_please_try_again)
                )
            }
        }
    }

    private fun <T> throwError(
        statusCode: Int,
        message: String,
        messageKey: String
    ): ApiResource<T> {
        return ApiResource.Error(
            statusCode = statusCode,
            message = message,
            messageKey = messageKey
        )
    }
}

data class NetworkException(
    val code: Int,
    val msg: String,
    val messageKey: String
) : Exception(msg)