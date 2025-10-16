package com.weatec.weatecportalv3.features.splash.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.weatec.weatecportalv3.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onLoginSuccess: () -> Unit, onLogin: () -> Unit) {

    LaunchedEffect(Unit) {
        delay(500)
        val isLoggedIn = false
        if (isLoggedIn) {
            onLoginSuccess()
        } else {
            onLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.tertiaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painterResource(R.drawable.weatec),
            contentDescription = "",
            modifier = Modifier.size(288.dp),
            contentScale = ContentScale.FillBounds
        )
    }
}