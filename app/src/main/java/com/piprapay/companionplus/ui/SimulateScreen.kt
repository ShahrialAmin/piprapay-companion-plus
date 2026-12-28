package com.piprapay.companionplus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.UiState
import com.piprapay.companionplus.ui.icons.Iconsax
import com.piprapay.companionplus.ui.theme.Green
import com.piprapay.companionplus.ui.theme.HairlineColor
import com.piprapay.companionplus.ui.theme.Ink
import com.piprapay.companionplus.ui.theme.InkMuted
import com.piprapay.companionplus.ui.theme.StadiumShape
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val simTime = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)

/**
 * Test-payment composer — same pipeline as a real SMS (capture→queue→upload).
 * TrxID randomized per visit so the server treats each attempt as new.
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

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.material3.IconButton(onClick = onClose) {
                Icon(Iconsax.ArrowBack, contentDescription = "Back", tint = Ink)
            }
            Spacer(Modifier.width(4.dp))
            Text(
                "Simulate payment",
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
                modifier = Modifier.weight(1f),
            )
        }
        HorizontalDivider(color = HairlineColor)

        Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text(
                "Composes a valid payment message and runs it through the same pipeline as a real SMS — for testing the server end without a live payment.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
            )
            Spacer(Modifier.height(18.dp))

            // Sender picker — quiet dropdown (Iconsax arrow rotated)
            OutlinedTextField(
                value = sender,
                onValueChange = {},
                readOnly = true,
                label = { Text("Sender") },
                trailingIcon = {
                    androidx.compose.material3.IconButton(onClick = { senderMenu = true }) {
                        Icon(
                            Iconsax.ArrowBack,
                            contentDescription = "Select sender",
                            tint = InkMuted,
                            modifier = Modifier.rotate(270f),
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            androidx.compose.material3.DropdownMenu(expanded = senderMenu, onDismissRequest = { senderMenu = false }) {
                paired.whitelist.forEach { option ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            sender = option
                            senderMenu = false
                        },
                    )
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
            Spacer(Modifier.height(18.dp))

            Text("Preview", style = MaterialTheme.typography.labelMedium, color = InkMuted)
            Spacer(Modifier.height(6.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = Ink,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(12.dp))
                    .padding(14.dp),
            )
            Spacer(Modifier.height(18.dp))

            Button(
                onClick = {
                    busy = true
                    result = null
                    scope.launch {
                        result = viewModel.simulatePayment(sender, message)
                        busy = false
                    }
                },
                enabled = !busy && amount.isNotBlank() && payer.isNotBlank(),
                shape = StadiumShape,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (busy) "Sending…" else "Queue test payment") }

            result?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium, color = Green)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "A random TrxID keeps each attempt unique. Press Sync now on Payments to upload immediately.",
                fontSize = 11.sp,
                color = InkMuted,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
