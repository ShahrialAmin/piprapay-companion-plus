package com.piprapay.companionplus.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.piprapay.companionplus.PairUi
import com.piprapay.companionplus.ui.scanner.ScannerScreen

@Composable
fun PairScreen(pairUi: PairUi, onPair: (String, String) -> Unit, modifier: Modifier = Modifier) {
    var url by rememberSaveable { mutableStateOf("") }
    var otp by rememberSaveable { mutableStateOf("") }
    var otpVisible by rememberSaveable { mutableStateOf(false) }
    var scanning by rememberSaveable { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    if (scanning) {
        androidx.activity.compose.BackHandler { scanning = false }
        androidx.compose.material3.Surface(modifier = Modifier.fillMaxSize()) {
            ScannerScreen(
                onDecoded = { text ->
                    val parts = text.split("----", limit = 2).map { it.trim() }
                    if (parts.size == 2) {
                        url = parts[0]
                        otp = parts[1]
                    } else {
                        otp = text
                    }
                    scanning = false
                },
                onClose = { scanning = false },
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("PipraPay Companion+", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Get the Base URL and One-Time Password from PipraPay admin → Devices → Connect Device. "
                + "Pasting the full QR text (baseUrl----otp) into the OTP field also works.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("Server Base URL") },
            placeholder = { Text("https://your-piprapay-server.com") },
            singleLine = true,
            enabled = !pairUi.busy,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next, keyboardType = KeyboardType.Uri),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = otp,
            onValueChange = { otp = it },
            label = { Text("One-Time Password") },
            singleLine = true,
            enabled = !pairUi.busy,
            visualTransformation = if (otpVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { otpVisible = !otpVisible }) {
                    Icon(
                        imageVector = if (otpVisible) EyeOffIcon else EyeIcon,
                        contentDescription = if (otpVisible) "Hide password" else "Show password",
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        AnimatedVisibility(visible = pairUi.busy) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        AnimatedVisibility(visible = pairUi.error != null) {
            Text(
                pairUi.error.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onPair(url, otp)
            },
            enabled = !pairUi.busy && url.isNotBlank() && otp.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Pair device")
        }
        Spacer(Modifier.height(8.dp))
        androidx.compose.material3.OutlinedButton(
            onClick = { scanning = true },
            enabled = !pairUi.busy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Scan QR code")
        }
    }
}
