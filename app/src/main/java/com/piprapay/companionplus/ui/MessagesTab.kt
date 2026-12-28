package com.piprapay.companionplus.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.data.QueuedSms
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val timeFormat = SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault())

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessagesTab(
    viewModel: MainViewModel,
    adminName: String,
    permissionGranted: Boolean,
    onRequestPermissions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val messages by viewModel.recentMessages.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableStateOf("all") }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalContext.current.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val haptics = LocalHapticFeedback.current

    val synced = messages.filter { it.status == QueuedSms.STATUS_SYNCED }
    val failed = messages.filter { it.status == QueuedSms.STATUS_FAILED }
    val queued = messages.filter { it.status == QueuedSms.STATUS_PENDING }
    val visible = when (filter) {
        "synced" -> synced
        "failed" -> failed
        "queued" -> queued
        else -> messages
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                greeting(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                adminName.ifEmpty { "Administrator" },
                style = MaterialTheme.typography.headlineSmall,
            )
        }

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
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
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

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = filter == "all",
                onClick = { filter = "all" },
                label = { Text("All · ${messages.size}") },
            )
            FilterChip(
                selected = filter == "synced",
                onClick = { filter = "synced" },
                label = { Text("Synced · ${synced.size}") },
            )
            FilterChip(
                selected = filter == "queued",
                onClick = { filter = "queued" },
                label = { Text("Queue · ${queued.size}") },
            )
            FilterChip(
                selected = filter == "failed",
                onClick = { filter = "failed" },
                label = { Text("Failed · ${failed.size}") },
            )
        }

        if (filter == "failed" && failed.isNotEmpty()) {
            OutlinedButton(
                onClick = viewModel::retryFailed,
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Retry all failed")
            }
        }

        if (visible.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(48.dp))
                Text("No messages here", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (messages.isEmpty())
                        "New payment SMS will appear here. Press Import inbox to fetch existing messages."
                    else
                        "Nothing matches this filter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().weight(1f)) {
                items(visible, key = { it.id }) { sms ->
                    MessageCard(
                        sms = sms,
                        onCopy = {
                            clipboard.setPrimaryClip(ClipData.newPlainText("SMS", sms.message))
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            scope.launch { snackbar.showSnackbar("Message copied") }
                        },
                    )
                }
            }
        }
        SnackbarHost(hostState = snackbar)
    }
}

private fun greeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..20 -> "Good evening"
        else -> "Good night"
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageCard(sms: QueuedSms, onCopy: () -> Unit, modifier: Modifier = Modifier) {
    val (icon, tint, label) = when (sms.status) {
        QueuedSms.STATUS_SYNCED -> Triple(Icons.Filled.CheckCircle, MaterialTheme.colorScheme.primary, "Synced")
        QueuedSms.STATUS_FAILED -> Triple(Icons.Filled.Warning, MaterialTheme.colorScheme.error, "Failed")
        else -> Triple(Icons.Filled.DateRange, MaterialTheme.colorScheme.onSurfaceVariant, "Pending")
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .combinedClickable(onClick = {}, onLongClick = onCopy),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                Text(label, style = MaterialTheme.typography.labelMedium, color = tint)
            }

            sms.amount?.let {
                Spacer(Modifier.height(8.dp))
                Text("৳ $it", style = MaterialTheme.typography.headlineSmall)
            }

            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Field("From", sms.payerNumber ?: "—")
                Field("TrxID", sms.trxId ?: "—")
                Field("SIM", if (sms.simSlot == "0" || sms.simSlot.isBlank()) "—" else "SIM ${sms.simSlot}")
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
