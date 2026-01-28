package com.weatec.weatecportalv3.features.usage_record.domain.repository

import com.weatec.weatecportalv3.core.data.api.PaginationResponse
import com.weatec.weatecportalv3.core.data.api.User
import com.weatec.weatecportalv3.features.system_rules.data.Rule
import com.weatec.weatecportalv3.features.usage_record.data.EventCategory
import com.weatec.weatecportalv3.features.usage_record.data.EventLog
import com.weatec.weatecportalv3.features.usage_record.data.Event
import com.weatec.weatecportalv3.features.usage_record.data.api.GetAppEventsRequest
import com.weatec.weatecportalv3.features.usage_record.data.api.GetEventsCountRequest
import com.weatec.weatecportalv3.features.usage_record.data.api.GetEventsRequest


interface EventsRepository {

    suspend fun getFilteredEvents(params: GetEventsRequest): Result<PaginationResponse<List<Event>>>

    suspend fun getFilterUsers(selectFields: String?): Result<List<User>>

    suspend fun getEventDetails(eventId: Int): Result<Event>

    suspend fun getEventCategories(eventId: Int): Result<List<EventCategory>>

    suspend fun getEventRules(eventId: Int): Result<List<Rule>>

    suspend fun getEventLogs(eventId: Int): Result<List<EventLog>>

    suspend fun getEventsCount(params: GetEventsCountRequest): Result<Int>

    suspend fun getAppEvents(params: GetAppEventsRequest): Result<List<Event>>
}