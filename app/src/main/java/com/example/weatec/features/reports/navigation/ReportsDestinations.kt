package com.example.weatec.features.reports.navigation

import kotlinx.serialization.Serializable


@Serializable object ReportsGraph

@Serializable object ReportTypesList

@Serializable data class IncidentAnalysis(val requestData: String)

@Serializable data class ScoreAdjustmentAnalysis(val requestData: String)

