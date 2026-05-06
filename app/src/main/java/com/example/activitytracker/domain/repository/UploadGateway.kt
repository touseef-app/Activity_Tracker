package com.example.activitytracker.domain.repository

import com.example.activitytracker.domain.model.PendingUsageUpload

interface UploadGateway {
    suspend fun upload(payload: PendingUsageUpload): Boolean
}
