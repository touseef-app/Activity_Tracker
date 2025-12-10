package com.weatec.weatecportalv3.features.apps.domain.usecase

import android.graphics.Bitmap
import com.weatec.weatecportalv3.core.data.api.NoData
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class UploadAppImageUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(appId: Int, image: Bitmap): Result<NoData> {
        return repository.uploadAppImage(appId, image)
    }
}