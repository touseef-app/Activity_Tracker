package com.weatec.weatecportalv3.core.data

import kotlinx.serialization.Serializable

@Serializable
data class DropdownItem(
     val label: String = "",
     var value: String = ""
)