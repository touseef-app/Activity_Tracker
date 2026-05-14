package com.example.activitytracker.data.upload

import com.example.activitytracker.domain.model.PendingScreenTextUpload
import com.example.activitytracker.domain.repository.ScreenTextUploadGateway
import kotlinx.coroutines.delay

class ScreenTextUploadGatewayNoOp : ScreenTextUploadGateway {
    override suspend fun upload(payload: PendingScreenTextUpload): Boolean {
        delay(150)
        return true
    }
}

