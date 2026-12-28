package com.piprapay.companionplus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piprapay.companionplus.BuildConfig
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.UiState
import com.piprapay.companionplus.ui.components.MintCard
import com.piprapay.companionplus.ui.theme.Green
import com.piprapay.companionplus.ui.theme.HairlineColor
import com.piprapay.companionplus.ui.theme.Ink
import com.piprapay.companionplus.ui.theme.InkMuted
import com.piprapay.companionplus.ui.theme.MintSurfaceDeep
import com.piprapay.companionplus.ui.theme.StadiumShape
import com.piprapay.companionplus.ui.theme.ThemeMode

/**
 * Settings as a quiet ledger: grouped mint blocks with hairline rows.
 * Overlays (logger, simulate, unpair dialog) render above the scroll.
 */
@Composable
fun SettingsTab(
    paired: UiState.Paired,
    viewModel: MainViewModel,
    onUnpair: () -> Unit,
    onCaptureToggle: (Boolean) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    currentTheme: ThemeMode,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var confirmUnpair by remember { mutableStateOf(false) }
    var showLog by remember { mutableStateOf(false) }
    var showSimulate by remember { mutableStateOf(false) }

    Box(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Settings",
                style = MaterialTheme.typography.headlineSmall,
                color = Ink,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            )

            // Account block
            MintCard(Modifier.padding(horizontal = 20.dp)) {
                Text(
                    paired.adminName.ifEmpty { "Admin" },
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                )
                Text(
                    paired.adminEmail.ifEmpty { "Account owner" },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
            }

            // Sync master switch
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("PipraPay sync", style = MaterialTheme.typography.titleSmall, color = Ink)
                    Text(
                        "Capture, upload, keep the device connected",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                }
                Switch(
                    checked = paired.captureEnabled,
                    onCheckedChange = onCaptureToggle,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = Green,
                        checkedThumbColor = Color.White,
                        uncheckedTrackColor = MintSurfaceDeep,
                        uncheckedThumbColor = Color.White,
                    ),
                )
            }
            HorizontalDivider(color = HairlineColor, modifier = Modifier.padding(horizontal = 20.dp))

            // Info rows
            SettingRow("Server", paired.serverUrl)
            HorizontalDivider(color = HairlineColor, modifier = Modifier.padding(horizontal = 20.dp))
            SettingRow("Device", paired.deviceName.ifEmpty { "This device" })
            HorizontalDivider(color = HairlineColor, modifier = Modifier.padding(horizontal = 20.dp))
            SettingRow("App version", BuildConfig.VERSION_NAME)

            // Theme
            Text(
                "Theme",
                style = MaterialTheme.typography.titleSmall,
                color = Ink,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp).padding(top = 14.dp),
            )
            ThemeMode.entries.forEach { mode ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onThemeChange(mode) }
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        mode.label,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (currentTheme == mode) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (currentTheme == mode) Ink else InkMuted,
                        modifier = Modifier.weight(1f),
                    )
                    RadioButton(selected = currentTheme == mode, onClick = { onThemeChange(mode) })
                }
            }

            // Advanced — quiet text actions
            Text(
                "Advanced",
                style = MaterialTheme.typography.titleSmall,
                color = Ink,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp).padding(top = 14.dp),
            )
            Text(
                "View logger",
                style = MaterialTheme.typography.labelLarge,
                color = Green,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clickable { showLog = true },
            )
            Text(
                "Simulate payment",
                style = MaterialTheme.typography.labelLarge,
                color = Green,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clickable { showSimulate = true },
            )

            Spacer(Modifier.height(24.dp))
            Text(
                "Unpair this device",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        confirmUnpair = true
                    },
            )
            Spacer(Modifier.height(24.dp))
        }

        if (showLog) {
            LoggerScreen(onClose = { showLog = false })
        }
        if (showSimulate) {
            SimulateScreen(viewModel = viewModel, onClose = { showSimulate = false })
        }
    }

    if (confirmUnpair) {
        AlertDialog(
            onDismissRequest = { confirmUnpair = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Unpair this device?", fontWeight = FontWeight.Bold, color = Ink) },
            text = {
                Text(
                    "The server session will be cleared from this phone. You will need the admin One-Time Password to pair again.",
                    color = InkMuted,
                )
            },
            confirmButton = {
                Button(
                    onClick = { confirmUnpair = false; onUnpair() },
                    shape = StadiumShape,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                    ),
                ) { Text("Unpair") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { confirmUnpair = false }) {
                    Text("Cancel", color = InkMuted)
                }
            },
        )
    }
}

@Composable
private fun SettingRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkMuted, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Ink)
    }
}
