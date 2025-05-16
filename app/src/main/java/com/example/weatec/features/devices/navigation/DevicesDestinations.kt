package com.example.weatec.features.devices.navigation

import kotlinx.serialization.Serializable

@Serializable object DevicesGraph

@Serializable object DevicesList

@Serializable object DevicesFilter

@Serializable object AddDeviceToUser

@Serializable data class DeviceDetails(val id: String)
