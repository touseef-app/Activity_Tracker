package com.weatec.weatecportalv3.features.apps.domain.usecase

import android.graphics.Bitmap
import com.weatec.weatecportalv3.core.data.api.GetImageBrowserlessRequest
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class GenerateAppImageUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(url: String): Result<Bitmap> {
        return repository.generateImageForApp(url)
    }
}