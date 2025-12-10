package com.weatec.weatecportalv3.features.apps.navigation

import kotlinx.serialization.Serializable


@Serializable object AppsGraph

@Serializable object AppsList

@Serializable object AppsFilter

@Serializable object AppGroups

@Serializable object AppGroupsFilter

@Serializable data class EditApp(val id: Int? = null, val userAppList: Boolean? = null, val isUnCategorizedApp: Boolean = false, val isFromNewAppSearch: Boolean = false,val fromDrawer: Boolean = false)

@Serializable data class AppCategories(val fromDrawer: Boolean? = null)

@Serializable object AppCategoriesFilter

@Serializable object AppNewCategory

@Serializable data class ViewAndUpdateAppGuidelineCategory(val appGuideLine: String)

@Serializable object UnacceptableIncidentSetting

@Serializable data class FilteredAppsList(val userAppList: Boolean? = null, val newAppList: Boolean? = null)

@Serializable data class FilteredAppsFilter(val userAppList: Boolean? = null, val newAppList: Boolean? = null)

@Serializable data class EditAppGroup(val appGroupId: Int)

@Serializable object CheckApps

@Serializable object AppUsageLengthPanel

@Serializable object AppUsageLengthPanelFilters

@Serializable object AppsInformationList

@Serializable object AppsInformationFilter