package com.weatec.weatecportalv3

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.weatec.weatecportalv3.features.drawer.presentation.Drawer
import com.weatec.weatecportalv3.navigation.AuthNav
import com.weatec.weatecportalv3.navigation.RootNavHost
import com.weatec.weatecportalv3.navigation.TabsNav
import com.weatec.weatecportalv3.ui.theme.WeatecTheme
import dagger.hilt.android.AndroidEntryPoint
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.InstallStatus
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import com.weatec.weatecportalv3.core.domain.state.AppState
import com.weatec.weatecportalv3.core.utils.AppToast
import com.weatec.weatecportalv3.features.incidents.navigation.DeepLinkIncidentDetails
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.weatec.weatecportalv3.features.incidents.navigation.DeepLinkCommentOnIncident

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()
    private lateinit var appUpdateManager: AppUpdateManager
    private lateinit var updateLauncher: ActivityResultLauncher<Intent>
    private lateinit var defaultBrowserLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        savedInstanceState?.clear()
        installSplashScreen().setKeepOnScreenCondition { mainViewModel.mainViewState.value == MainViewState.Default }
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        AppState.incomingUrl = intent?.dataString

        defaultBrowserLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            // Optional: handle result if user changed default browser
        }
        appUpdateManager = AppUpdateManagerFactory.create(this)
        updateLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode != RESULT_OK) {
                // Update canceled or failed
            }
        }
        setContent {
            AppState.incomingUrl = extractRealUrl(AppState.incomingUrl ?: "")
            AppState.deepLink = mainViewModel.parseDeepLink(AppState.incomingUrl ?: "")
            val viewState by mainViewModel.mainViewState.collectAsState()
            val insets = WindowInsets.navigationBars.asPaddingValues()
            val navController = rememberNavController() // Create a single NavController here

            var showDefaultBrowserDialog by remember { mutableStateOf(!isDefaultBrowser()) }
            val context = LocalContext.current
            var showUpdateBottomSheet by remember { mutableStateOf(false) }
            var downloadProgress by remember { mutableFloatStateOf(0f) }

            // Sync User ID with Crashlytics
            val currentUser by AppState.currentUser.collectAsState()
            LaunchedEffect(currentUser) {
                currentUser?.userId?.let { id ->
                    runCatching {
                        FirebaseCrashlytics.getInstance().apply {
                            setUserId(id.toString())
                            setCustomKey("build_type", BuildConfig.BUILD_TYPE)
                            setCustomKey("environment", BuildConfig.FLAVOR)
                        }
                    }.onFailure { e ->
                        // Component not present, possibly due to missing google-services.json configuration
                        e.printStackTrace()
                    }
                }
            }

            // Check for updates
            LaunchedEffect(Unit) {
                checkForAppUpdates { progress ->
                    downloadProgress = progress
                    showUpdateBottomSheet = progress in 0f..99f
                }
                if (!isDefaultBrowser()) {
                    showDefaultBrowserDialog = true
                }
            }

            CompositionLocalProvider(LocalActivity provides this@MainActivity) {
                WeatecTheme {

                    Box(
                        modifier = Modifier.background(MaterialTheme.colorScheme.background)
                    ) {
                        Column(
                            modifier = Modifier.padding(insets)
                        ) {
                            Scaffold(
                                modifier = Modifier.consumeWindowInsets(insets),
                                contentWindowInsets = WindowInsets.systemBars
                            ) { p ->
                                if (!AppState.incomingUrl.isNullOrEmpty() && AppState.deepLink is DeepLinkType.Unknown) {
                                    // If app launched via a URL
                                    if (isUrlAllowed(context = context, AppState.incomingUrl ?: "")) {
                                        BrowserScreen(AppState.incomingUrl ?: "", modifier = Modifier.padding(p))
                                    } else {
                                        BlockedPageScreen(AppState.incomingUrl ?: "")
                                    }
                                } else {
                                    when (viewState) {
                                        MainViewState.Default -> {
                                            // Custom Splash Screen for future use
                                        }

                                        MainViewState.LoggedIn -> {
                                            Drawer(navController, mainViewModel) {
                                                RootNavHost(
                                                    navController = navController,
                                                    startDestination = TabsNav,
                                                    modifier = Modifier.background(MaterialTheme.colorScheme.background)
                                                )
                                            }
                                            LaunchedEffect(AppState.deepLink) {
                                                handleDeepLink(context = context, navController,AppState.deepLink)
                                            }
                                        }

                                        MainViewState.LoggedOut -> {
                                            Drawer(navController, mainViewModel) {
                                                RootNavHost(
                                                    navController = navController,
                                                    startDestination = AuthNav,
                                                    modifier = Modifier.background(MaterialTheme.colorScheme.background)
                                                )
                                            }

                                            LaunchedEffect(AppState.deepLink) {
                                                if(AppState.deepLink is DeepLinkType.Comment){
                                                    handleDeepLink(context = context, navController,AppState.deepLink)
                                                }
                                            }

                                        }
                                    }
                                }
                                if (showDefaultBrowserDialog) {
                                    DefaultBrowserPrompt(
                                        onAction = {
                                            requestDefaultBrowser()
                                            showDefaultBrowserDialog = false
                                        },
                                        onCancel = {
                                            showDefaultBrowserDialog = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    // Flexible update progress bottom sheet
                    if (showUpdateBottomSheet) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 36.dp, start = 16.dp, end = 16.dp),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            tonalElevation = 8.dp,
                            shadowElevation = 8.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Downloading Update...",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { downloadProgress },
                                    trackColor = MaterialTheme.colorScheme.surface
                                )
                            }
                        }
                    }
                }


            }
        }
    }

/*
    private fun handleDeepLink(context: Context, navController: NavHostController, url: String) {
        val uri = url.toUri()
        val pathSegments = uri.pathSegments

        when {
            pathSegments.size >= 2 && pathSegments[0] == "incidents" && pathSegments[1].startsWith("editincident") -> {
                val incidentId = uri.lastPathSegment?.toIntOrNull() ?: return
                navigateToIncident(context = context, navController, incidentId)
                /*
                if(PermissionsManager.canViewModule(Module.LocalIncidents.View)){
                    navigateToIncident(context = context, navController, incidentId)
                } else{
                    AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_LONG)
                        .show()
                }
                */
            }

            pathSegments.size >= 2 && pathSegments[0] == "myincidents" && pathSegments[1].startsWith("editmyincident") -> {
                val incidentId = uri.lastPathSegment?.toIntOrNull() ?: return
                navigateToMyIncident(context = context, navController, incidentId)
                /*
                if(PermissionsManager.canViewModule(Module.MyIncidents.View)){
                    navigateToMyIncident(context = context, navController, incidentId)
                } else{
                    AppToast.makeText(context, R.string.access_denied_message, Toast.LENGTH_LONG)
                        .show()
                }
                */
            }
        }
        AppState.incomingUrl = null
    }
    */

    private fun handleDeepLink(context: Context, navController: NavHostController, deeplink: DeepLinkType) {

        when (deeplink) {
            is DeepLinkType.EditIncident -> {
                navigateToIncident(context = context, navController, deeplink.incidentId)
            }
            is DeepLinkType.EditMyIncident -> {
                navigateToMyIncident(context = context, navController, deeplink.incidentId)
            }
            is DeepLinkType.Comment -> {
                navController.navigate(DeepLinkCommentOnIncident(incidentId = deeplink.incidentId, contactLinkId = deeplink.contactLinkId))
            }
            is DeepLinkType.Unknown -> {}
        }

    AppState.deepLink = DeepLinkType.Unknown
    AppState.incomingUrl = null
    }

    private fun navigateToMyIncident(
        context: Context,
        rootNavController: NavHostController,
        incidentId: Int
    ) {
        val userId = AppState.currentUser.value?.userId
        runCatching {
            rootNavController.navigate(
                DeepLinkIncidentDetails(
                    idFromDeepLink = incidentId,
                    userIdFromState = userId
                )
            )
        }.onFailure {
            AppToast.makeText(context, R.string.failed_to_open_page_message, Toast.LENGTH_LONG)
                .show()
        }
    }

    private fun navigateToIncident(
        context: Context,
        rootNavController: NavHostController,
        incidentId: Int
    ) {
        runCatching {
            rootNavController.navigate(DeepLinkIncidentDetails(idFromDeepLink = incidentId))
        }.onFailure {
            AppToast.makeText(context, R.string.failed_to_open_page_message, Toast.LENGTH_LONG)
            .show()
        }
    }
    /**
     * Checks for in-app updates and triggers flexible or immediate update.
     */
    private fun checkForAppUpdates(onProgress: (Float) -> Unit) {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {

                // Flexible update
                if (info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
                    val options = AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                    appUpdateManager.startUpdateFlow(info, this, options)

                    // Track download progress
                    appUpdateManager.registerListener { state ->
                        if (state.installStatus() == InstallStatus.DOWNLOADING) {
                            val bytesDownloaded = state.bytesDownloaded()
                            val totalBytes = state.totalBytesToDownload()
                            if (totalBytes > 0) {
                                onProgress(bytesDownloaded.toFloat() / totalBytes)
                            }
                        }
                        if (state.installStatus() == InstallStatus.DOWNLOADED) {
                            appUpdateManager.completeUpdate()
                        }
                    }
                }

                // Immediate update
                else if (info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                    val options = AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                    appUpdateManager.startUpdateFlow(info, this, options)
                }
            }
        }
    }

    private fun requestDefaultBrowser() {
        val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
        defaultBrowserLauncher.launch(intent)
    }

    private fun isDefaultBrowser(): Boolean {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_VIEW, "http://".toUri())
        val resolveInfo = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolveInfo?.activityInfo?.packageName == packageName
    }

}

val LocalActivity = staticCompositionLocalOf<ComponentActivity> {
    error("LocalActivity is not present")
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    WeatecTheme {
        Text("Android")
    }
}