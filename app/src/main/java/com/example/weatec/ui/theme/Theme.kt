package com.example.weatec.ui.theme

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
    primary = Primary70, // main dark blue
    secondary = Primary20,
    tertiary = Neutral100, //

    onSurface = Neutral100,
    onBackground = Neutral100,
    onSurfaceVariant = Neutral100,

    primaryContainer = Primary20, // medium blue for container
    secondaryContainer = Primary10,// light blue for container
    tertiaryContainer = Primary80,  // dashboard top header bg for now . deal conflict later

    background = Neutral0, // background for screens
    surface = Neutral0, // makes tab bar white
    surfaceContainerLow = Neutral0, // Elevated Card bg
    error = Color.Red, // for red buttons
    surfaceVariant = Neutral40, // grey text
    surfaceContainerHigh = Neutral0,
)

private val LightColorScheme = lightColorScheme(
    primary = Primary70, // main dark blue
    secondary = Primary20,
    tertiary = Neutral100, //

    onSurface = Neutral100,
    onBackground = Neutral100,
    onSurfaceVariant = Neutral100,

    primaryContainer = Primary20, // medium blue for container
    secondaryContainer = Primary10,// light blue for container
    tertiaryContainer = Primary80,  // dashboard top header bg for now . deal conflict later

    background = Neutral0, // background for screens
    surface = Neutral0, // makes tab bar white
    surfaceContainerLow = Neutral0, // Elevated Card bg
    error = Color.Red, // for red buttons
    surfaceVariant = Neutral40, // grey text
    surfaceContainerHigh = Neutral0,

//    onSurface = Primary40,// tab bar label selected
//    onSecondaryContainer = Primary40,// tab bar icon selected
//    onSurfaceVariant = Grey20,// tab un selected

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
    val tabItemSelected: Color,
    val tabItemUnSelected: Color,
    val horizontalDivider: Color,
    val dialogColor: Color,
    val textFieldHint: Color
)

val LightCustomColors = MyColors(
    tabItemSelected = Primary40,
    tabItemUnSelected = Neutral20,
    horizontalDivider = DividerLine,
    dialogColor = Neutral60,
    textFieldHint = Neutral60
)

val DarkCustomColors = MyColors(
    tabItemSelected = Primary40,
    tabItemUnSelected = Neutral20,
    horizontalDivider = DividerLine,
    dialogColor = Neutral60,
    textFieldHint = Neutral60
)

val LocalColors = staticCompositionLocalOf { LightCustomColors }

