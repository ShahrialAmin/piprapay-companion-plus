package com.piprapay.companionplus.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.UiState
import com.piprapay.companionplus.sync.SyncService

private val tabIcons = listOf(
    Icons.Filled.Email,
    Icons.Filled.List,
    Icons.Filled.ShoppingCart,
    Icons.Filled.Settings,
)
private val tabLabels = listOf("Messages", "Senders", "Totals", "Settings")

@Composable
fun MainTabs(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val paired = state as? UiState.Paired ?: return

    var granted by remember { mutableStateOf(hasCorePermissions(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted = hasCorePermissions(context) }

    // Prompt once when the paired screen first shows, then start the persistent service.
    LaunchedEffect(paired.serverUrl) {
        if (!granted) permissionLauncher.launch(requiredPermissions())
    }
    LaunchedEffect(granted, paired.captureEnabled) {
        // Service runs only when SMS reading is on AND permissions are granted.
        if (granted && paired.captureEnabled) {
            SyncService.start(context)
        } else if (!paired.captureEnabled) {
            SyncService.stop(context)
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            Column {
                if (!granted) {
                    Text(
                        "SMS permissions missing — capture disabled. Open Settings tab.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
                    )
                }
                TabRow(selectedTabIndex = selectedTab) {
                    tabLabels.forEachIndexed { index, label ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(label) },
                            icon = { Icon(tabIcons[index], contentDescription = label) },
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> MessagesTab(
                viewModel = viewModel,
                adminName = paired.adminName,
                permissionGranted = granted,
                onRequestPermissions = { permissionLauncher.launch(requiredPermissions()) },
                modifier = Modifier.padding(innerPadding),
            )
            1 -> SendersTab(
                paired = paired,
                onToggle = viewModel::toggleSender,
                onRefresh = viewModel::refreshSenders,
                modifier = Modifier.padding(innerPadding),
            )
            2 -> TotalsTab(viewModel, Modifier.padding(innerPadding))
            else -> SettingsTab(
                paired = paired,
                viewModel = viewModel,
                onUnpair = viewModel::unpair,
                onCaptureToggle = viewModel::setSyncEnabled,
                onThemeChange = viewModel::setThemeMode,
                currentTheme = viewModel.themeMode.collectAsStateWithLifecycle().value,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

private fun requiredPermissions(): Array<String> = buildList {
    add(Manifest.permission.RECEIVE_SMS)
    add(Manifest.permission.READ_SMS)
    if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
}.toTypedArray()

private fun hasCorePermissions(context: Context): Boolean =
    requiredPermissions().all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }
