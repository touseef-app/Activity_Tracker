package com.example.weatec.features.usage_record.data

import android.content.Context
import com.example.weatec.features.usage_record.data.Event
import com.example.weatec.features.usage_record.data.EventCategory
import com.example.weatec.features.usage_record.data.EventRule
import com.example.weatec.core.data.api.PaginationResponse
import com.example.weatec.core.data.api.User
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.usage_record.data.api.GetEventsRequest
import com.example.weatec.features.usage_record.data.api.EventsService
import com.example.weatec.features.usage_record.data.api.GetAppEventsRequest
import com.example.weatec.features.usage_record.data.api.GetEventsCountRequest
import com.example.weatec.features.usage_record.domain.repository.EventsRepository


class EventsRepositoryImpl(
    private val context: Context,
    private val service: EventsService
) : EventsRepository, BaseRepository(context = context) {

    override suspend fun getFilteredEvents(params: GetEventsRequest): Result<PaginationResponse<List<Event>>> {
        return getResult(
            apiCall = { service.getFilteredEvents(params) },
            mapper = { it.data }
        )
    }

    override suspend fun getFilterUsers(): Result<List<User>> {
        return getResult(
            apiCall = { service.getFilterUsers() },
            mapper = { it.data }
        )
    }

    override suspend fun getEventDetails(eventId: Int): Result<Event> {
        return getResult(
            apiCall = { service.getEventDetails(eventId) },
            mapper = { it.data.first() }
        )
    }

    override suspend fun getEventCategories(eventId: Int): Result<List<EventCategory>> {
        return getResult(
            apiCall = { service.getEventCategories(eventId) },
            mapper = { it.data }
        )
    }

    override suspend fun getEventRules(eventId: Int): Result<List<EventRule>> {
        return getResult(
            apiCall = { service.getEventRules(eventId) },
            mapper = { it.data }
        )
    }

    override suspend fun getEventLogs(eventId: Int): Result<List<EventLog>> {
        return getResult(
            apiCall = { service.getEventLogs(eventId) },
            mapper = { it.data }
        )
    }

    override suspend fun getEventsCount(params: GetEventsCountRequest):Result<Int> {
        return getResult(
            apiCall = { service.getEventsCount(
                categoryType = params.categoryTypeNr,
                appPackageName = params.appPackageName,
                appPlatform = params.appPlatform
            ) },
            mapper = { it.data.count }
        )
    }

    override suspend fun getAppEvents(params: GetAppEventsRequest): Result<List<Event>> {
        return getResult(
            apiCall = { service.getAppEvents(
                appTitle = params.appTitle,
                appPackageName = params.appPackageName,
                appPlatform = params.appPlatform,
                limit = params.limit
            ) },
            mapper = { it.data }
        )
    }
}