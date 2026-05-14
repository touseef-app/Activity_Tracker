package com.example.activitytracker.data.repository

import com.example.activitytracker.data.local.dao.ScreenTextEventDao
import com.example.activitytracker.data.local.entity.ScreenTextEventEntity
import com.example.activitytracker.data.mapper.toDomain
import com.example.activitytracker.domain.model.PendingScreenTextUpload
import com.example.activitytracker.domain.model.ScreenTextEvent
import com.example.activitytracker.domain.repository.ScreenTextRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ScreenTextRepositoryImpl(
    private val dao: ScreenTextEventDao
) : ScreenTextRepository {
    override suspend fun insertEvent(event: ScreenTextEvent) {
        dao.insert(
            ScreenTextEventEntity(
                packageName = event.packageName,
                className = event.className,
                eventType = event.eventType,
                capturedAt = event.capturedAt,
                windowTitle = event.windowTitle,
                screenText = event.screenText,
                synced = false
            )
        )
    }

    override fun observeRecent(limit: Int): Flow<List<ScreenTextEvent>> {
        return dao.observeRecent(limit).map { it.map { e -> e.toDomain() } }
    }

    override suspend fun getPendingUpload(limit: Int): PendingScreenTextUpload {
        return PendingScreenTextUpload(
            events = dao.getUnsynced(limit).map { it.toDomain() }
        )
    }

    override suspend fun markUploaded(ids: List<Long>) {
        if (ids.isNotEmpty()) dao.markSynced(ids)
    }
}

