package com.example.weatec.features.apps.navigation

import kotlinx.serialization.Serializable


@Serializable object AppsGraph

@Serializable object AppsList

@Serializable object AppsFilter

@Serializable object AppGroups

@Serializable object AppGroupsFilter

@Serializable data class EditApp(val id: Int?, val userAppList: Boolean? = null)

@Serializable data class AppCategories(val fromDrawer: Boolean? = null)

@Serializable object AppCategoriesFilter

@Serializable object AppNewCategory

@Serializable data class ViewAndUpdateAppGuidelineCategory(val appGuideLine: String)

@Serializable object UnacceptableIncidentSetting

@Serializable data class UserAppsList(val userAppList: Boolean? = null)

@Serializable data class UserAppsFilter(val userAppList: Boolean? = null)

@Serializable data class EditAppGroup(val appGroupId: Int)

@Serializable object CheckApps