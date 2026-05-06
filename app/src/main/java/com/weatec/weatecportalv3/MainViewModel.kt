package com.weatec.weatecportalv3

import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatec.weatecportalv3.core.domain.PreferencesRepository
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.domain.state.Module
import com.weatec.weatecportalv3.core.domain.state.PermissionsManager
import com.weatec.weatecportalv3.core.domain.use_case.LogoutUseCase
import com.weatec.weatecportalv3.features.auth.domain.use_case.GetCurrentUserUseCase
import com.weatec.weatecportalv3.features.drawer.presentation.DrawerItem
import com.weatec.weatecportalv3.features.settings.domain.usecase.GetRefLevelsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase,
    private val preferencesRepository: PreferencesRepository,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val getRefLevelsUseCase: GetRefLevelsUseCase
) : ViewModel() {
    private val _scope: CoroutineScope = viewModelScope
    private var _mainViewState: MutableStateFlow<MainViewState> =
        MutableStateFlow(MainViewState.Default)
    var mainViewState: MutableStateFlow<MainViewState> = _mainViewState

    private val _drawerItems = MutableStateFlow<List<DrawerItem>>(emptyList())
    val drawerItems: StateFlow<List<DrawerItem>> = _drawerItems.asStateFlow()

    private val _adminPanelItems = MutableStateFlow<List<DrawerItem>>(emptyList())
    val adminPanelItems: StateFlow<List<DrawerItem>> = _adminPanelItems.asStateFlow()

    private val _settingsItems = MutableStateFlow<List<DrawerItem>>(emptyList())
    val settingsItems: StateFlow<List<DrawerItem>> = _settingsItems.asStateFlow()

    init {
        println("MainViewModel init")

        preferencesRepository.getUserToken()
            .distinctUntilChanged()
            .onEach { userToken ->
                AppState.userToken = userToken.orEmpty()
                if (userToken.isNullOrEmpty()) {
                    updateMainViewState(MainViewState.LoggedOut)
                } else if (AppState.userToken.isNotEmpty()) {
                    getCurrentUser()
                } else {
                    updateMainViewState(MainViewState.LoggedOut)
                }
            }
            .launchIn(_scope)
        getRefLevels()
//        preferencesRepository.run {
//            getUserToken()
////                .combine(getUser()) { userToken, currentUser ->
////                    Pair(userToken, currentUser)
////                }
//                    .onEach { userToken /*(userToken, currentUser)*/ ->
//                    AppState.userToken = userToken.orEmpty()
////                    AppState.setCurrentUser(currentUser)
//
////                    val viewState = when {
////                        userToken.isNullOrEmpty() -> MainViewState.LoggedOut
////                        else -> MainViewState.Loading
////                    }
////                    updateMainViewState(viewState)
//                    if (userToken.isNullOrEmpty()) {
//                        updateMainViewState(MainViewState.LoggedOut)
//                    } else if (AppState.userToken.isNotEmpty()) {
//                        getCurrentUser()
//                    } else {
//                        updateMainViewState(MainViewState.LoggedOut)
//                    }
//                }
//                .launchIn(_scope)
//        }

        /*viewModelScope.launch(Dispatchers.IO) {
            preferencesRepository.getUserToken()
                .collectLatest { userToken ->
                    AppState.userToken = userToken ?: ""
                    Log.d("MainClass", "MainViewModel userToken = $userToken")
                    val viewState = when {
                        userToken.isNullOrEmpty() -> MainViewState.LoggedOut
                        else -> MainViewState.LoggedIn
                    }
                    withContext(Dispatchers.Main) {
                        updateMainViewState(viewState)
                    }
                }
            preferencesRepository.getUser().collectLatest { currentUser ->
                AppState.currentUser = currentUser
            }
        }*/


        /*preferencesRepository.getUserToken()
            .flowOn(Dispatchers.IO)
            .onEach { userToken ->
                AppState.userToken = userToken ?: ""
                val viewState = when {
                    userToken.isNullOrEmpty() -> MainViewState.LoggedOut
                    else -> MainViewState.LoggedIn
                }
                Log.d("MainClass", "Going to call.. $viewState")
                updateMainViewState(viewState)
            }
            .launchIn(_scope)*/
    }

    fun isDeepLink(url: String): Boolean {
        return try {
            val baseUri = BuildConfig.BASE_URL.toUri()
            val incomingUri = url.toUri()

            val allowedHost = baseUri.host
            val incomingHost = incomingUri.host

            if (allowedHost != incomingHost) return false

            val pathSegments = incomingUri.pathSegments

            if (pathSegments.size < 2) return false

            val first = pathSegments[0]
            val second = pathSegments[1]

            (first == "incidents" && second.startsWith("editincident")) ||
                    (first == "myincidents" && second.startsWith("editmyincident"))
        } catch (e: Exception) {
            false
        }
    }

    fun parseDeepLink(url: String): DeepLinkType {
        return try {
            val baseUri = BuildConfig.BASE_URL.toUri()
            val incomingUri = url.toUri()

            if (baseUri.host != incomingUri.host) {
                return DeepLinkType.Unknown
            }

            val pathSegments = incomingUri.pathSegments

            if (
                pathSegments.size >= 2 &&
                pathSegments[0] == "incidents" &&
                pathSegments[1].startsWith("editincident")
            ) {
                val id = incomingUri.lastPathSegment?.toIntOrNull()
                return id?.let { DeepLinkType.EditIncident(it) }
                    ?: DeepLinkType.Unknown
            }

            if (
                pathSegments.size >= 2 &&
                pathSegments[0] == "myincidents" &&
                pathSegments[1].startsWith("editmyincident")
            ) {
                val id = incomingUri.lastPathSegment?.toIntOrNull()
                return id?.let { DeepLinkType.EditMyIncident(it) }
                    ?: DeepLinkType.Unknown
            }

            if (incomingUri.path?.contains("commentsOnIncident") == true) {

                val incidentId = incomingUri
                    .getQueryParameter("incidentId")
                    ?.toIntOrNull()

                val contactLinkId = incomingUri
                    .getQueryParameter("contactLinkId")
                    ?.toIntOrNull()

                return incidentId?.let {
                    DeepLinkType.Comment(
                        incidentId = it,
                        contactLinkId = contactLinkId ?: -1
                    )
                } ?: DeepLinkType.Unknown
            }

            DeepLinkType.Unknown

        } catch (e: Exception) {
            DeepLinkType.Unknown
        }
    }

    private fun getRefLevels() {
        viewModelScope.launch {
            getRefLevelsUseCase.invoke().onSuccess { result ->
                AppState.refLevels = result
            }.onFailure { error ->
            }
        }
    }

    private fun generateDrawerItems() {
        viewModelScope.launch(Dispatchers.Default) {
            val drawerItemsList = listOf(
                DrawerItem.Dashboard,
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.UnreviewedFlags.List)) DrawerItem.UnreviewedFlags else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.MyIncidents.List)) DrawerItem.MyIncidents else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.Contacts.List)) DrawerItem.Contacts else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.Apps.List)) DrawerItem.Apps else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.Apps.CategorizeApp)) DrawerItem.CategorizeNewApp else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.Apps.List)) DrawerItem.AppInformation else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.CheckApps.List)) DrawerItem.CheckApps else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.Reports.List)) DrawerItem.Reports else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.Dashboard.List) && PermissionsManager.canViewModule(
                        Module.MyAccount.List
                    )
                ) DrawerItem.MyAccount else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.DeviceCount.List)) DrawerItem.DeviceCount else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.AppCategory.List)) DrawerItem.AppCategoriesList else null
            )
            _drawerItems.value = drawerItemsList


            val adminPanelList = /*listOfNotNull(
                if (PermissionsManager.canViewModule(Module.DevicesHighScoring.List)) DrawerItem.DevicesHighScoring else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.CongregationDefaults.List)) DrawerItem.CongregationDefaults else null
            ) +*/ listOfNotNull(
                if (PermissionsManager.canViewModule(Module.InstallerSource.List)) DrawerItem.InstallerSource else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.EmailTemplates.List)) DrawerItem.EmailTemplates else null
            )+ listOfNotNull(
                if (PermissionsManager.canViewModule(Module.EmailTemplates.ViewHistory)) DrawerItem.EmailHistory else null
            )+ listOfNotNull(
                if (PermissionsManager.canViewModule(Module.SmsHistory.List)) DrawerItem.SmsHistory else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.CloseMultipleIncidents.List)) DrawerItem.CloseMultipleIncident else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.Groups.List)) DrawerItem.UserGroups else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.Rules.List)) DrawerItem.SystemRules else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.Categories.List)) DrawerItem.Categories else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.Roles.List)) DrawerItem.Roles else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.ScoringDashboard.List)) DrawerItem.ScoringDashboard else null
            )


            _adminPanelItems.value = adminPanelList

            val settingsList = listOfNotNull(
                if (PermissionsManager.canViewModule(Module.SystemSettings.List)) DrawerItem.SystemSettings else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.RefLevels.List)) DrawerItem.RefLevels else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.RefCategoryLevels.List)) DrawerItem.RefCategoryLevels else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.ScoreAdjustmentReasons.List)) DrawerItem.ScoreAdjustmentReasons else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.ContactTypes.List)) DrawerItem.ContactTypes else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.HeaderQuickLinks.List)) DrawerItem.HeaderLinks else null
            ) + listOfNotNull(
                if (PermissionsManager.canViewModule(Module.QuickScoreAdjustments.List)) DrawerItem.ScoreAdjustmentFlags else null
            )

            _settingsItems.value = settingsList
        }
    }

    private fun updateMainViewState(state: MainViewState) {
        val current = _mainViewState.value
        if (current != state) {
            Log.d("MainClass", "Updating mainViewState = $state")
            _mainViewState.value = state

        } else {
            Log.d("MainClass", "State is already $state, skipping update")
        }
    }

    private fun getCurrentUser() {
        viewModelScope.launch {
            getCurrentUserUseCase.invoke()
                .onSuccess {
                    it.currentUser?.let {
                        AppState.setCurrentUser(it)
                    }
                    it.permissions?.let {
                        PermissionsManager.setCurrentUserPermissions(it)
                        generateDrawerItems()
                    }
                    updateMainViewState(MainViewState.LoggedIn)
                }
                .onFailure {
                    println("Logout -> Failed: ${it.message}")
                    updateMainViewState(MainViewState.LoggedOut)
                }
        }
    }

    fun logOutUser() {
        viewModelScope.launch(Dispatchers.IO) {
            logoutUseCase.invoke()
                .onSuccess {
                    println("Logout -> Success: $it")
                    PermissionsManager.setCurrentUserPermissions(emptyList())
                    updateMainViewState(MainViewState.LoggedOut)
                }
                .onFailure {
                    println("Logout -> Failed: ${it.message}")
                    updateMainViewState(MainViewState.LoggedOut)
                }
        }
    }


}

sealed class MainViewState {
    data object Default : MainViewState()
    data object LoggedIn : MainViewState()
    data object LoggedOut : MainViewState()
}