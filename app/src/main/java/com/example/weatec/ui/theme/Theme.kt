package com.example.weatec.ui.theme

import android.R.attr.horizontalDivider
import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Primary70,
    secondary = Primary20,
    tertiary = Primary10
)

private val LightColorScheme = lightColorScheme(
    primary = Primary70, // main dark blue

    primaryContainer = Primary20, // medium blue for container
    secondaryContainer = Primary10,// light blue for container


    tertiaryContainer = Primary80,  // dashboard top header bg for now . deal conflict later


    background = Color.White, // background for screens
    surface = Color.White, // makes tab bar white


//    onSurface = Primary40,// tab bar label selected
//    onSecondaryContainer = Primary40,// tab bar icon selected
//    onSurfaceVariant = Grey20,// tab un selected


    surfaceContainerLow = Color.White // Elevated Card bg

    /* Other default colors to override
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun WeatecTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val customColors = if (darkTheme) DarkCustomColors else LightCustomColors

    CompositionLocalProvider(LocalColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Immutable
data class MyColors(
    val tabItem: Color,
    val tabItemUnSelected: Color,
    val horizontalDivider: Color,
    val dialogColor: Color
)

val LightCustomColors = MyColors(
    tabItem = Primary40,
    tabItemUnSelected = Grey20,
    horizontalDivider = DividerLine,
    dialogColor = Grey60
)

val DarkCustomColors = MyColors(
    tabItem = Primary40,
    tabItemUnSelected = Grey20,
    horizontalDivider = DividerLine,
    dialogColor = Grey60
)

val LocalColors = staticCompositionLocalOf { LightCustomColors }

