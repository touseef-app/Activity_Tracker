package com.example.activitytracker.data.upload

import com.example.activitytracker.domain.model.PendingUsageUpload
import com.example.activitytracker.domain.repository.UploadGateway
import kotlinx.coroutines.delay

class UploadGatewayNoOp : UploadGateway {
    override suspend fun upload(payload: PendingUsageUpload): Boolean {
        // Simulate lightweight processing so the pipeline behavior is testable.
        delay(150)
        return true
    }
}
