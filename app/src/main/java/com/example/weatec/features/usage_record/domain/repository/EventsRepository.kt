package com.example.weatec.features.usage_record.domain.repository

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.User
import com.example.weatec.features.usage_record.data.EventCategory
import com.example.weatec.features.usage_record.data.EventLog
import com.example.weatec.features.usage_record.data.EventRule
import com.example.weatec.features.usage_record.data.Event
import com.example.weatec.features.usage_record.data.api.GetAppEventsRequest
import com.example.weatec.features.usage_record.data.api.GetEventsCountRequest
import com.example.weatec.features.usage_record.data.api.GetEventsRequest


interface EventsRepository {

    suspend fun getFilteredEvents(params: GetEventsRequest): Result<PaginationResponse<List<Event>>>

    suspend fun getFilterUsers(): Result<List<User>>

    suspend fun getEventDetails(eventId: Int): Result<Event>

    suspend fun getEventCategories(eventId: Int): Result<List<EventCategory>>

    suspend fun getEventRules(eventId: Int): Result<List<EventRule>>

    suspend fun getEventLogs(eventId: Int): Result<List<EventLog>>

    suspend fun getEventsCount(params: GetEventsCountRequest): Result<Int>

    suspend fun getAppEvents(params: GetAppEventsRequest): Result<List<Event>>
}