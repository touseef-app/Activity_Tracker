package com.example.weatec.features.dashboard.presentation.openIncidents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.weatec.LocalRootNavController

@Composable
fun OpenIncidentsScreen() {

    val rootNavController = LocalRootNavController.current

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Button({
            rootNavController.popBackStack()
        }) {
            Text("Back")
        }

    }
}