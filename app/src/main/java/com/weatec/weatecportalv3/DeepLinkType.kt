package com.weatec.weatecportalv3

sealed class DeepLinkType {

    data class EditIncident(val incidentId: Int) : DeepLinkType()

    data class EditMyIncident(val incidentId: Int) : DeepLinkType()

    data class Comment(
        val incidentId: Int,
        val contactLinkId: Int
    ) : DeepLinkType()

    object Unknown : DeepLinkType()
}
