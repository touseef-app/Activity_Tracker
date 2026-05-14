package com.example.activitytracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.activitytracker.data.permission.AccessibilitySettingsGate
import com.example.activitytracker.data.permission.UsageAccessPermissionGate
import com.example.activitytracker.presentation.model.ScreenMonitorUiState
import com.example.activitytracker.presentation.model.UsageUiState
import com.example.activitytracker.presentation.viewmodel.ScreenMonitorViewModel
import com.example.activitytracker.presentation.viewmodel.ScreenMonitorViewModelFactory
import com.example.activitytracker.presentation.viewmodel.UsageViewModel
import com.example.activitytracker.presentation.viewmodel.UsageViewModelFactory
import com.example.activitytracker.ui.theme.ActivityTrackerTheme
import com.example.activitytracker.worker.UsageWorkScheduler

class MainActivity : ComponentActivity() {
    private val viewModel: UsageViewModel by viewModels {
        UsageViewModelFactory((application as ActivityTrackerApp).appContainer)
    }
    private val screenMonitorViewModel: ScreenMonitorViewModel by viewModels {
        ScreenMonitorViewModelFactory((application as ActivityTrackerApp).appContainer)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UsageWorkScheduler.enqueuePeriodic(this)
        enableEdgeToEdge()
        setContent {
            ActivityTrackerTheme {
                val uiState by viewModel.uiState.collectAsState()
                val screenUiState by screenMonitorViewModel.uiState.collectAsState()
                UsageScreen(
                    uiState = uiState,
                    screenUiState = screenUiState,
                    onOpenUsageSettings = { startActivity(UsageAccessPermissionGate.createUsageAccessSettingsIntent()) },
                    onOpenAccessibilitySettings = { startActivity(AccessibilitySettingsGate.createAccessibilitySettingsIntent()) },
                    onRefreshPermission = { viewModel.refreshPermissionState() },
                    onRefreshAccessibility = { screenMonitorViewModel.refreshAccessibilityState() },
                    onCollectNow = {
                        viewModel.collectNow()
                        UsageWorkScheduler.enqueueCollectNow(this)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionState()
        screenMonitorViewModel.refreshAccessibilityState()
    }
}

@Composable
fun UsageScreen(
    uiState: UsageUiState,
    screenUiState: ScreenMonitorUiState,
    onOpenUsageSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onRefreshPermission: () -> Unit,
    onRefreshAccessibility: () -> Unit,
    onCollectNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Parental Control - Usage Tracker",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = if (uiState.hasUsagePermission) {
                "Usage Access: Granted"
            } else {
                "Usage Access: Not granted"
            }
        )
        Button(
            onClick = onOpenUsageSettings,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Open Usage Access Settings")
        }
        Button(
            onClick = onRefreshPermission,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Refresh Permission Status")
        }
        Button(
            onClick = onCollectNow,
            enabled = uiState.hasUsagePermission && !uiState.isCollecting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Collect App Usage Now")
        }
        if (uiState.isCollecting) {
            CircularProgressIndicator()
        }
        if (uiState.lastCollectionMessage.isNotBlank()) {
            Text(uiState.lastCollectionMessage)
        }

        Text(
            text = "Recent Sessions",
            style = MaterialTheme.typography.titleMedium
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(uiState.recentUsageRows) { row ->
                Text(text = row, modifier = Modifier.padding(vertical = 4.dp))
            }
        }

        Text(
            text = "Screen Text Monitor (Accessibility)",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = if (screenUiState.isAccessibilityEnabled) {
                "Accessibility Service: Enabled"
            } else {
                "Accessibility Service: Disabled"
            }
        )
        Button(
            onClick = onOpenAccessibilitySettings,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Open Accessibility Settings")
        }
        Button(
            onClick = onRefreshAccessibility,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Refresh Accessibility Status")
        }
        Text(
            text = "Recent Screen Text (sanitized)",
            style = MaterialTheme.typography.titleMedium
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(screenUiState.recentRows) { row ->
                Text(text = row, modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UsageScreenPreview() {
    ActivityTrackerTheme {
        UsageScreen(
            uiState = UsageUiState(
                hasUsagePermission = true,
                lastCollectionMessage = "Collected 12 sessions, 5 daily rows",
                recentUsageRows = listOf(
                    "WhatsApp (com.whatsapp) at 2026-05-04 10:12:00 for 35s",
                    "YouTube (com.google.android.youtube) at 2026-05-04 10:18:25 for 240s"
                )
            ),
            screenUiState = ScreenMonitorUiState(
                isAccessibilityEnabled = true,
                recentRows = listOf(
                    "com.whatsapp at 2026-05-06 12:00:00: Hello how are you",
                    "com.google.android.youtube at 2026-05-06 12:03:10: Suggested videos..."
                )
            ),
            onOpenUsageSettings = {},
            onOpenAccessibilitySettings = {},
            onRefreshPermission = {},
            onRefreshAccessibility = {},
            onCollectNow = {}
        )
    }
}