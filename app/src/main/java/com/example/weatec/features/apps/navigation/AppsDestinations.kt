package com.example.weatec.features.apps.navigation

import kotlinx.serialization.Serializable


@Serializable object AppsGraph

@Serializable object AppsList

@Serializable object AppsFilter

@Serializable object AppGroups

@Serializable object AppGroupsFilter

@Serializable data class EditApp(val id: Int?, val userAppList: Boolean? = null)

@Serializable object AppCategories

@Serializable object AppCategoriesFilter

@Serializable object AppNewCategory

@Serializable object UnacceptableIncidentSetting

@Serializable data class NewAppSetting(val settingId: Int, val settingTitle: Int)

@Serializable data class UserAppsList(val userAppList: Boolean? = null)

@Serializable data class UserAppsFilter(val userAppList: Boolean? = null)

@Serializable data class EditAppGroup(val appGroupId: Int)