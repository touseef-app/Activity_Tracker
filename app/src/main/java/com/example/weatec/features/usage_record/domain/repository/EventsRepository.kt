package com.example.weatec.features.usage_record.domain.repository

import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.User
import com.example.weatec.features.usage_record.data.EventCategory
import com.example.weatec.features.usage_record.data.EventLog
import com.example.weatec.features.usage_record.data.EventRule
import com.example.weatec.features.usage_record.data.UsageRecord
import com.example.weatec.features.usage_record.data.api.GetRecordsRequest


interface EventsRepository {

    suspend fun getFilteredEvents(params: GetRecordsRequest):Result<PaginationResponse<List<UsageRecord>>>

    suspend fun getFilterUsers():Result<List<User>>

    suspend fun getEventDetails(eventId: Int):Result<UsageRecord>

    suspend fun getEventCategories(eventId: Int):Result<List<EventCategory>>

    suspend fun getEventRules(eventId: Int):Result<List<EventRule>>

    suspend fun getEventLogs(eventId: Int):Result<List<EventLog>>
}