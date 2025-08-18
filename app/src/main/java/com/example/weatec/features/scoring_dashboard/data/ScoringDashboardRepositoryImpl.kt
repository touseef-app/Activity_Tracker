package com.example.weatec.features.scoring_dashboard.data

import android.content.Context
import com.example.weatec.core.domain.repository.BaseRepository
import com.example.weatec.features.scoring_dashboard.data.api.ScoringDashboardService
import com.example.weatec.features.scoring_dashboard.domain.repository.ScoringDashboardRepository


class ScoringDashboardRepositoryImpl(
    private val context: Context,
    private val service: ScoringDashboardService
) : ScoringDashboardRepository, BaseRepository(context = context) {


}