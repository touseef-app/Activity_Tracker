package com.example.weatec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.weatec.features.drawer.Drawer
import com.example.weatec.navigation.RootNavHost
import com.example.weatec.ui.theme.WeatecTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            WeatecTheme {
                val navController = rememberNavController()

                CompositionLocalProvider(LocalRootNavController provides navController) {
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


val LocalRootNavController = staticCompositionLocalOf<NavHostController> {
    error("Root NavController not provided")
}



@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    WeatecTheme {
        Text("Android")
    }
}