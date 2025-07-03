package com.example.weatec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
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
import com.example.weatec.core.presentation.Loader
import com.example.weatec.features.drawer.presentation.Drawer
import com.example.weatec.navigation.AuthNav
import com.example.weatec.navigation.RootNavHost
import com.example.weatec.navigation.TabsNav
import com.example.weatec.ui.theme.WeatecTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { mainViewModel.mainViewState.value == MainViewState.Default }
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val viewState by mainViewModel.mainViewState.collectAsState()
            val insets = WindowInsets.navigationBars.asPaddingValues()

            CompositionLocalProvider(LocalActivity provides this@MainActivity) {
                WeatecTheme {

                    Box(
                        modifier = Modifier.background(MaterialTheme.colorScheme.background)
                    ) {
                        Column(
                            modifier = Modifier.padding(insets)
                        ) {
                            Scaffold(
                                modifier = Modifier.consumeWindowInsets(insets)
                            ) { p ->
                                when (viewState) {
                                    MainViewState.Default -> {
                                        // Custom Splash Screen for future use
                                    }

                                    MainViewState.LoggedIn -> {
                                        val navController = rememberNavController()
                                        Drawer(navController, mainViewModel) {
                                            RootNavHost(
                                                navController = navController,
                                                startDestination = TabsNav,
                                                modifier = Modifier.background(MaterialTheme.colorScheme.background)
                                            )
                                        }
                                    }

                                    MainViewState.LoggedOut -> {
                                        val navController = rememberNavController()
                                        Drawer(navController, mainViewModel) {
                                            RootNavHost(
                                                navController = navController,
                                                startDestination = AuthNav,
                                                modifier = Modifier.background(MaterialTheme.colorScheme.background)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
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