package com.piprapay.companionplus.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.sp
import com.piprapay.companionplus.PairUi
import com.piprapay.companionplus.ui.EyeIcon
import com.piprapay.companionplus.ui.EyeOffIcon
import com.piprapay.companionplus.ui.scanner.ScannerScreen
import com.piprapay.companionplus.ui.theme.Green
import com.piprapay.companionplus.ui.theme.Ink
import com.piprapay.companionplus.ui.theme.InkMuted
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

@Composable
fun PairScreen(pairUi: PairUi, onPair: (String, String) -> Unit, modifier: Modifier = Modifier) {
    var url by rememberSaveable { mutableStateOf("") }
    var otp by rememberSaveable { mutableStateOf("") }
    var otpVisible by rememberSaveable { mutableStateOf(false) }
    var scanning by rememberSaveable { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    if (scanning) {
        BackHandler { scanning = false }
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
            .imePadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(64.dp))
        // Brand block — one dominant type moment
        Text(
            "PipraPay\nCompanion+",
            style = MaterialTheme.typography.displaySmall,
            color = Ink,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Pair this device with your PipraPay server to start recording payments.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
        )
        Spacer(Modifier.height(40.dp))

        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("Server URL") },
            placeholder = { Text("https://your-piprapay-server.com") },
            singleLine = true,
            enabled = !pairUi.busy,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next, keyboardType = KeyboardType.Uri),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = otp,
            onValueChange = { otp = it },
            label = { Text("One-time password") },
            singleLine = true,
            enabled = !pairUi.busy,
            visualTransformation = if (otpVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { otpVisible = !otpVisible }) {
                    Icon(
                        imageVector = if (otpVisible) EyeOffIcon else EyeIcon,
                        contentDescription = if (otpVisible) "Hide password" else "Show password",
                        tint = InkMuted,
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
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
                modifier = Modifier.padding(top = 10.dp),
            )
        }
        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onPair(url, otp)
            },
            enabled = !pairUi.busy && url.isNotBlank() && otp.isNotBlank(),
            shape = com.piprapay.companionplus.ui.theme.StadiumShape,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Pair device") }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = { scanning = true },
            enabled = !pairUi.busy,
            shape = com.piprapay.companionplus.ui.theme.StadiumShape,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Scan QR code") }

        Spacer(Modifier.height(28.dp))
        Text(
            "Get both values from PipraPay admin → Devices → Connect device.",
            fontSize = 11.sp,
            color = InkMuted,
        )
        Spacer(Modifier.height(32.dp))
    }
}
