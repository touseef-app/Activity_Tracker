package com.example.weatec.features.apps.navigation

import kotlinx.serialization.Serializable


@Serializable object AppsGraph

@Serializable object AppsList

@Serializable object AppsFilter

@Serializable object AppGroups

@Serializable object AppGroupsFilter

@Serializable data class EditApp(val id: Int)

@Serializable object AppCategories

@Serializable object AppCategoriesFilter

@Serializable object AppNewCategory

@Serializable object UnacceptableIncidentSetting
