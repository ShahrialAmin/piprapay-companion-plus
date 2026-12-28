package com.piprapay.companionplus.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.piprapay.companionplus.BuildConfig
import com.piprapay.companionplus.UiState

@Composable
fun SettingsTab(
    paired: UiState.Paired,
    onUnpair: () -> Unit,
    onCaptureToggle: (Boolean) -> Unit,
    onUploadToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var confirmUnpair by remember { mutableStateOf(false) }
    var showLog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    paired.adminName.ifEmpty { "Admin" },
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    paired.adminEmail.ifEmpty { "Account owner" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        ToggleRow(
            title = "SMS reading",
            subtitle = "Capture incoming SMS from whitelisted senders",
            checked = paired.captureEnabled,
            onChange = onCaptureToggle,
        )
        ToggleRow(
            title = "Send to server",
            subtitle = "Upload captured messages to PipraPay",
            checked = paired.uploadEnabled,
            onChange = onUploadToggle,
        )

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        SettingRow("Server", paired.serverUrl)
        SettingRow("Device", paired.deviceName.ifEmpty { "This device" })
        SettingRow("App version", BuildConfig.VERSION_NAME)

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        Text("Advanced options", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        TextButton(onClick = { showLog = true }) { Text("View logger") }

        Spacer(Modifier.height(24.dp))

        TextButton(onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            confirmUnpair = true
        }) {
            Text("Unpair (logout)", color = MaterialTheme.colorScheme.error)
        }
    }

    if (confirmUnpair) {
        AlertDialog(
            onDismissRequest = { confirmUnpair = false },
            title = { Text("Unpair this device?") },
            text = {
                Text(
                    "The server session will be cleared from this phone. " +
                        "You will need the admin One-Time Password to pair again."
                )
            },
            confirmButton = {
                Button(onClick = {
                    confirmUnpair = false
                    onUnpair()
                }) { Text("Unpair") }
            },
            dismissButton = {
                TextButton(onClick = { confirmUnpair = false }) { Text("Cancel") }
            },
        )
    }

    if (showLog) {
        LoggerScreen(onClose = { showLog = false })
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SettingRow(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
