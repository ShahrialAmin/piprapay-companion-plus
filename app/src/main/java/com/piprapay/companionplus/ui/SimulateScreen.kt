package com.piprapay.companionplus.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.data.AppLog
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val simTime = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)

/**
 * Test-payment composer: fills a real bKash-style message with custom data and
 * runs it through the exact capture→queue→upload pipeline. The TrxID is randomized
 * so the server treats each attempt as a new transaction.
 */
@Composable
fun SimulateScreen(viewModel: MainViewModel, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val paired = state as? UiState.Paired ?: return
    val scope = rememberCoroutineScope()

    var sender by remember { mutableStateOf(paired.whitelist.firstOrNull() ?: "bkash") }
    var senderMenu by remember { mutableStateOf(false) }
    var amount by remember { mutableStateOf("500.00") }
    var payer by remember { mutableStateOf("01712345678") }
    var result by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    val generatedTrx = remember { "SIM" + UUID.randomUUID().toString().take(8).uppercase() }

    val message = "You have received Tk $amount from $payer. " +
        "Fee Tk 0.00. Balance Tk 1,000.00. TrxID $generatedTrx at ${simTime.format(Date())}"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Simulate payment") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                "Composes a valid MFS message and pushes it through the same capture→queue→upload pipeline as a real SMS. Use it to test the server end without waiting for a live payment.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))

            ExposedDropdownMenuBox(expanded = senderMenu, onExpandedChange = { senderMenu = it }) {
                OutlinedTextField(
                    value = sender,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Sender") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(senderMenu) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                )
                ExposedDropdownMenu(expanded = senderMenu, onDismissRequest = { senderMenu = false }) {
                    paired.whitelist.forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = {
                            sender = option
                            senderMenu = false
                        })
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Amount (Tk)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = payer,
                onValueChange = { payer = it.filter { c -> c.isDigit() }.take(11) },
                label = { Text("Payer number") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))

            Text("Message preview", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(4.dp))
            androidx.compose.material3.Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp),
                )
            }
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    busy = true
                    result = null
                    scope.launch {
                        val outcome = viewModel.simulatePayment(sender, message)
                        result = when (outcome) {
                            null -> "Queued — will upload on next Sync now"
                            else -> outcome
                        }
                        busy = false
                    }
                },
                enabled = !busy && amount.isNotBlank() && payer.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (busy) "Sending…" else "Queue test payment") }

            result?.let {
                Spacer(Modifier.height(12.dp))
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "TrxID $generatedTrx is randomized each visit so the server accepts it as a new transaction. Press Sync now (Messages) to upload immediately.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
