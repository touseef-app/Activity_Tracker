package com.weatec.weatecportalv3.features.usage_record.data.api

import com.weatec.weatecportalv3.core.data.api.ApiResponse
import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.features.system_rules.data.Rule
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.data.EventCategory
import com.weatec.weatecportalv3.features.usage_record.data.EventLog
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query


interface EventsService {

    @POST(EndPoint.GET_FILTERED_EVENTS)
    suspend fun getFilteredEvents(
        @Body body: GetEventsRequest
    ): Response<ApiResponse<PaginationResponse<List<Event>>>>

    @GET(EndPoint.GET_FILTER_USERS)
    suspend fun getFilterUsers(): Response<ApiResponse<List<User>>>

    @GET(EndPoint.GET_EVENT)
    suspend fun getEventDetails(@Path("event_id") eventId: Int): Response<ApiResponse<List<Event>>>

    @GET(EndPoint.GET_EVENT_CATEGORIES)
    suspend fun getEventCategories(@Path("event_id") eventId: Int): Response<ApiResponse<List<EventCategory>>>

    @GET(EndPoint.GET_EVENT_RULES)
    suspend fun getEventRules(@Path("event_id") eventId: Int): Response<ApiResponse<List<Rule>>>

    @GET(EndPoint.GET_EVENT_LOGS)
    suspend fun getEventLogs(@Path("event_id") eventId: Int): Response<ApiResponse<List<EventLog>>>

    @GET(EndPoint.GET_EVENTS_COUNT)
    suspend fun getEventsCount(
        @Query("category_type_nr") categoryType: Int,
        @Query("app_package_name") appPackageName: String,
        @Query("app_platform_tx") appPlatform: String,
    ): Response<ApiResponse<GetEventsCountResponse>>

    @GET(EndPoint.GET_APP_EVENTS)
    suspend fun getAppEvents(
        @Query("app_title") appTitle: String,
        @Query("app_package_name") appPackageName: String,
        @Query("app_platform_tx") appPlatform: String,
        @Query("limit") limit: Int,
    ): Response<ApiResponse<List<Event>>>

    companion object EndPoint {
        const val GET_FILTERED_EVENTS = "events/filter"
        const val GET_EVENT = "events/{event_id}"
        const val GET_EVENT_CATEGORIES = "events/get_event_category/{event_id}"
        const val GET_EVENT_RULES = "events/get_event_rules/{event_id}"
        const val GET_EVENT_LOGS = "events/get_event_log/{event_id}"
        const val GET_FILTER_USERS = "users?pagination=false&role=true&order=asc&sort=name_tx"
        const val GET_EVENTS_COUNT = "events/get_events_count"
        const val GET_APP_EVENTS = "events/get_app_events"
    }
}