package com.weatec.weatecportalv3.features.apps.domain.usecase

import android.graphics.Bitmap
import com.weatec.weatecportalv3.core.data.api.GetImageBrowserlessRequest
import com.weatec.weatecportalv3.features.apps.data.AppScrapeData
import com.weatec.weatecportalv3.features.apps.domain.repository.AppsRepository

class GetAppScrapeDataUseCase(private val repository: AppsRepository) {
    suspend operator fun invoke(url: String): Result<AppScrapeData> {
        return repository.fetchScrapeDataForApp(url)
    }
}