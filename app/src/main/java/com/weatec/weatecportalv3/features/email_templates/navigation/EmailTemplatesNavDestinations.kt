package com.weatec.weatecportalv3.features.email_templates.navigation

import kotlinx.serialization.Serializable

@Serializable object EmailTemplatesGraph

@Serializable object EmailTemplates

@Serializable data class EditEmailTemplate(val templateJson: String?)

@Serializable object EmailHistoryList

@Serializable object EmailHistoryFilter