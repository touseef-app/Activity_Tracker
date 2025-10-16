package com.weatec.weatecportalv3.features.devices.navigation

import kotlinx.serialization.Serializable

@Serializable object DevicesGraph

@Serializable object DevicesList

@Serializable object DevicesFilter

@Serializable data class AddDeviceToUser(val userId: Int)

@Serializable data class DeviceDetails(val id: Int)
