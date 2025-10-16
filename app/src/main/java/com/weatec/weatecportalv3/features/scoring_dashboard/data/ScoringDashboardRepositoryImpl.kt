package com.weatec.weatecportalv3.features.scoring_dashboard.data

import android.content.Context
import com.weatec.weatecportalv3.core.domain.repository.BaseRepository
import com.weatec.weatecportalv3.features.scoring_dashboard.data.api.ScoringDashboardService
import com.weatec.weatecportalv3.features.scoring_dashboard.domain.repository.ScoringDashboardRepository


class ScoringDashboardRepositoryImpl(
    private val context: Context,
    private val service: ScoringDashboardService
) : ScoringDashboardRepository, BaseRepository(context = context) {


}