package com.example.weatec.features.contacts.navigation

import kotlinx.serialization.Serializable


@Serializable object ContactsGraph

@Serializable object ContactsList

@Serializable object ContactsFilter

@Serializable object NewContact

@Serializable data class ContactDetails(val id: Int)