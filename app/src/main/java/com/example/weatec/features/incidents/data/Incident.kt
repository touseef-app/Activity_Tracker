package com.example.weatec.features.incidents.data

import kotlinx.serialization.Serializable

@Serializable
data class Incident(
    val id: String = "1234",
    val name: String = "Google",
    val description: String = "87655334 | RELAY | eParts and 15 more pages - Work - Microsoft? 87655334 | RELAY | eParts and 15 more pages - Work - Microsoft? 87655334 | RELAY | eParts and 15 more pages - Work - Microsoft?",
    val score: String = "1234.0",
    val status: String = "AWAITING_DEACON",
    val userName: String = "Jay Zimmerman",
    val deviceName: String = "LAVON-PC-2024",
    val congregation: String = "Bethel",
    val createdAt: String = "22-03-2025 11:59 PM",
    val image: String? = null
) {
}