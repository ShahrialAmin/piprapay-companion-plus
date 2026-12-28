package com.piprapay.companionplus.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piprapay.companionplus.BuildConfig
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.UiState
import com.piprapay.companionplus.ui.icons.Iconsax
import com.piprapay.companionplus.ui.theme.Charcoal
import com.piprapay.companionplus.ui.theme.Indigo
import com.piprapay.companionplus.ui.theme.Slate
import com.piprapay.companionplus.ui.theme.StadiumShape
import com.piprapay.companionplus.ui.theme.SurfaceSoft
import com.piprapay.companionplus.ui.theme.SwitchOff
import com.piprapay.companionplus.ui.theme.Hairline
import com.piprapay.companionplus.ui.theme.ThemeMode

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Settings", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Charcoal)
        Spacer(Modifier.height(16.dp))

        // Admin card with circular icon container (spec: 40dp circular soft container)
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                ) {
                    Icon(
                        Iconsax.ProfileCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        paired.adminName.ifEmpty { "Admin" },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Charcoal,
                    )
                    Text(
                        paired.adminEmail.ifEmpty { "Account owner" },
                        fontSize = 12.sp,
                        color = Slate,
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        // Master switch card
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("PipraPay sync", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Charcoal)
                    Text(
                        "Capture, upload and keep the device Connected. Off = app idles.",
                        fontSize = 12.sp,
                        color = Slate,
                    )
                }
                Switch(
                    checked = paired.captureEnabled,
                    onCheckedChange = onCaptureToggle,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = Indigo,
                        checkedThumbColor = androidx.compose.ui.graphics.Color.White,
                        uncheckedTrackColor = SwitchOff,
                        uncheckedThumbColor = androidx.compose.ui.graphics.Color.White,
                    ),
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        // Info card
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                SettingRow("Server", paired.serverUrl)
                HorizontalDivider(color = Hairline, modifier = Modifier.padding(vertical = 8.dp))
                SettingRow("Device", paired.deviceName.ifEmpty { "This device" })
                HorizontalDivider(color = Hairline, modifier = Modifier.padding(vertical = 8.dp))
                SettingRow("App version", BuildConfig.VERSION_NAME)
            }
        }
        Spacer(Modifier.height(12.dp))

        // Theme card
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Theme", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Charcoal)
                Spacer(Modifier.height(4.dp))
                ThemeMode.entries.forEach { mode ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(mode.label, fontSize = 14.sp, color = Charcoal, modifier = Modifier.weight(1f))
                        RadioButton(selected = currentTheme == mode, onClick = { onThemeChange(mode) })
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        // Advanced options
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Advanced options", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Charcoal)
                Spacer(Modifier.height(4.dp))
                TextButton(onClick = { showLog = true }) {
                    Text("View logger", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = { showSimulate = true }) {
                    Text("Simulate payment", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        // Unpair: stadium outline-danger
        androidx.compose.material3.OutlinedButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                confirmUnpair = true
            },
            shape = StadiumShape,
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                containerColor = SurfaceSoft,
                contentColor = MaterialTheme.colorScheme.error,
            ),
        ) { Text("Unpair (logout)", fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.height(24.dp))
    }

    if (confirmUnpair) {
        AlertDialog(
            onDismissRequest = { confirmUnpair = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Unpair this device?", fontWeight = FontWeight.Bold, color = Charcoal) },
            text = {
                Text(
                    "The server session will be cleared from this phone. " +
                        "You will need the admin One-Time Password to pair again.",
                    color = Slate,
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
                TextButton(onClick = { confirmUnpair = false }) { Text("Cancel", color = Slate) }
            },
        )
    }

    if (showLog) {
        androidx.compose.material3.Surface(modifier = Modifier.fillMaxSize()) {
            LoggerScreen(onClose = { showLog = false })
        }
    }
    if (showSimulate) {
        androidx.compose.material3.Surface(modifier = Modifier.fillMaxSize()) {
            SimulateScreen(viewModel = viewModel, onClose = { showSimulate = false })
        }
    }
}

@Composable
private fun SettingRow(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(label, fontSize = 11.sp, color = Slate)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Charcoal)
    }
}
