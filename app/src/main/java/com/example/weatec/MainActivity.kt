package com.example.weatec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.example.weatec.features.drawer.Drawer
import com.example.weatec.navigation.RootNavHost
import com.example.weatec.ui.theme.WeatecTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        mainViewModel.printMe()
        setContent {
            CompositionLocalProvider(LocalActivity provides this@MainActivity) {
                WeatecTheme {
                    val navController = rememberNavController()
                    Drawer(navController) {
                        RootNavHost(
                            navController,
                            modifier = Modifier.background(MaterialTheme.colorScheme.background)
                        )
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