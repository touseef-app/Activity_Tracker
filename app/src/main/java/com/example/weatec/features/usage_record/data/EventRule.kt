package com.example.weatec.features.usage_record.data

data class EventRule(
    val ruleType: String = "Category",
    val eachRulePoints: String = "5.00",
    val maxPoints: String = "100.0",
    val totalPoints: String = "400.0",
    val timesSeen: String = "1.00",
    val pointsType: String = "PERCENT",
    val url: String = "High Green: NewApp",
    val startTime: String = "22-03-2025 11:59 PM",
    val endTime: String = "22-03-2025 11:59 PM",
    val createdDate: String = "22-03-2025 11:59 PM",
) {
}