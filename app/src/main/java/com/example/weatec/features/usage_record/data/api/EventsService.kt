package com.example.weatec.features.usage_record.data.api

import com.example.weatec.core.data.api.ApiResponse
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.User
import com.example.weatec.features.usage_record.data.EventCategory
import com.example.weatec.features.usage_record.data.EventLog
import com.example.weatec.features.usage_record.data.EventRule
import com.example.weatec.features.usage_record.data.UsageRecord
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface EventsService {

    @POST(EndPoint.GET_FILTERED_EVENTS)
    suspend fun getFilteredEvents(
        @Body body: GetRecordsRequest
    ): Response<ApiResponse<PaginationResponse<List<UsageRecord>>>>

    @GET(EndPoint.GET_FILTER_USERS)
    suspend fun getFilterUsers(): Response<ApiResponse<List<User>>>

    @GET(EndPoint.GET_EVENT)
    suspend fun getEventDetails(@Path("event_id") eventId: Int): Response<ApiResponse<List<UsageRecord>>>

    @GET(EndPoint.GET_EVENT_CATEGORIES)
    suspend fun getEventCategories(@Path("event_id") eventId: Int): Response<ApiResponse<List<EventCategory>>>

    @GET(EndPoint.GET_EVENT_RULES)
    suspend fun getEventRules(@Path("event_id") eventId: Int): Response<ApiResponse<List<EventRule>>>

    @GET(EndPoint.GET_EVENT_LOGS)
    suspend fun getEventLogs(@Path("event_id") eventId: Int): Response<ApiResponse<List<EventLog>>>

    companion object EndPoint {
        const val GET_FILTERED_EVENTS = "events/filter"
        const val GET_EVENT = "events/{event_id}"
        const val GET_EVENT_CATEGORIES = "events/get_event_category/{event_id}"
        const val GET_EVENT_RULES = "events/get_event_rules/{event_id}"
        const val GET_EVENT_LOGS = "events/get_event_log/{event_id}"
        const val GET_FILTER_USERS = "users?pagination=false&role=true"
    }
}