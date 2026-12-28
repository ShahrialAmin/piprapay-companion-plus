package com.piprapay.companionplus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.data.QueuedSms
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val timeFormat = SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault())

@Composable
fun MessagesTab(
    viewModel: MainViewModel,
    permissionGranted: Boolean,
    onRequestPermissions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val messages by viewModel.recentMessages.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        if (!permissionGranted) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                    "SMS permissions are required to capture payments.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onRequestPermissions) { Text("Grant permissions") }
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = viewModel::importInbox, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Import inbox")
                }
                Button(onClick = viewModel::syncNow, modifier = Modifier.weight(1f)) {
                    Text("Sync now")
                }
            }
        }

        if (messages.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(48.dp))
                Text("No messages captured yet", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "New payment SMS will appear here. Press Import inbox to fetch existing messages.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(messages, key = { it.id }) { sms ->
                    MessageCard(sms)
                }
            }
        }
    }
}

@Composable
private fun MessageCard(sms: QueuedSms, modifier: Modifier = Modifier) {
    val (icon, tint, label) = when (sms.status) {
        QueuedSms.STATUS_SYNCED -> Triple(Icons.Filled.CheckCircle, MaterialTheme.colorScheme.primary, "Synced")
        QueuedSms.STATUS_FAILED -> Triple(Icons.Filled.Warning, MaterialTheme.colorScheme.error, "Failed")
        else -> Triple(Icons.Filled.DateRange, MaterialTheme.colorScheme.onSurfaceVariant, "Pending")
    }

    androidx.compose.material3.Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = label, tint = tint)
                Spacer(Modifier.width(8.dp))
                Text(
                    sms.sender,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = tint,
                )
            }

            sms.amount?.let {
                Spacer(Modifier.height(8.dp))
                Text(
                    "৳ $it",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Field("From", sms.payerNumber ?: "—")
                Field("TrxID", sms.trxId ?: "—")
                Field("SIM", if (sms.simSlot == "0") "—" else "SIM ${sms.simSlot}")
            }

            Spacer(Modifier.height(8.dp))
            Text(
                timeFormat.format(Date(sms.timestamp)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                sms.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
            )
        }
    }
}

@Composable
private fun Field(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
