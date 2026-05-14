package com.example.activitytracker.domain.repository

import com.example.activitytracker.domain.model.PendingScreenTextUpload

interface ScreenTextUploadGateway {
    suspend fun upload(payload: PendingScreenTextUpload): Boolean
}

