package com.weatec.weatecportalv3.features.reports.navigation

import kotlinx.serialization.Serializable


@Serializable object ReportsGraph

@Serializable object ReportTypesList

@Serializable data class IncidentAnalysis(val requestData: String)

@Serializable data class ScoreAdjustmentAnalysis(val requestData: String)

@Serializable data class WmrcResponseTime(val requestData: String)

@Serializable data class UserListReport(val requestData: String)

@Serializable data class ReviewsByCongregation(val requestData: String)

@Serializable data class ProcessedIncidents(val requestData: String)

@Serializable data class CurrentOrNewUserReport(val requestData: String)

@Serializable data class SystemReport(val requestData: String)

@Serializable object AlternateIncident

@Serializable data class SpecificAppUserReport(val requestData: String)

@Serializable data class AppListReport(val requestData: String)

@Serializable data class UrlsVsIncidentsReport(val requestData: String)

@Serializable data class WmrcAverageResponseTimeReport(val requestData: String)

@Serializable data class CommentRequestReport(val requestData: String)

@Serializable data class OpenIncPerWmrcReport(val requestData: String)

@Serializable data class IncidentCountWmrcGroupReport(val requestData: String)
