package com.weatec.weatecportalv3.features.contacts.navigation

import kotlinx.serialization.Serializable


@Serializable object ContactsGraph

@Serializable object ContactsList

@Serializable object ContactsFilter

@Serializable data class NewContact(val contactJson: String? = null)

@Serializable data class ContactDetails(val id: Int)