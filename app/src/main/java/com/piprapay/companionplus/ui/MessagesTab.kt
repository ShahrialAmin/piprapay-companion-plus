package com.piprapay.companionplus.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.data.QueuedSms
import com.piprapay.companionplus.ui.icons.Iconsax
import com.piprapay.companionplus.ui.components.MetaLabel
import com.piprapay.companionplus.ui.components.MoneyAmount
import com.piprapay.companionplus.ui.components.StatusDot
import com.piprapay.companionplus.ui.theme.Green
import com.piprapay.companionplus.ui.theme.HairlineColor
import com.piprapay.companionplus.ui.theme.Ink
import com.piprapay.companionplus.ui.theme.InkMuted
import com.piprapay.companionplus.ui.theme.MintSurfaceDeep
import com.piprapay.companionplus.ui.theme.StadiumShape
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val timeFormat = SimpleDateFormat("MMM d · HH:mm", Locale.getDefault())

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
        // Passbook header — name + today's synced total
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text(greeting(), style = MaterialTheme.typography.bodySmall, color = InkMuted)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    adminName.ifEmpty { "Administrator" },
                    style = MaterialTheme.typography.headlineSmall,
                    color = Ink,
                    modifier = Modifier.weight(1f),
                )
                val todayTotal = synced.filter { isToday(it.timestamp) }
                    .sumOf { it.amount?.replace(",", "")?.toDoubleOrNull() ?: 0.0 }
                Column(horizontalAlignment = Alignment.End) {
                    Text("today", fontSize = 10.5.sp, color = InkMuted)
                    Text(
                        "৳%,.0f".format(todayTotal),
                        style = MaterialTheme.typography.titleLarge,
                        color = Green,
                    )
                }
            }
        }

        if (!permissionGranted) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text("SMS permissions are required to capture payments.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                Button(onClick = onRequestPermissions, shape = StadiumShape) { Text("Grant permissions") }
            }
        } else {
            // Quiet text actions
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Text(
                    "Import inbox",
                    style = MaterialTheme.typography.labelLarge,
                    color = Green,
                    modifier = Modifier.clickable { viewModel.importInbox() },
                )
                Text(
                    "Sync now",
                    style = MaterialTheme.typography.labelLarge,
                    color = Green,
                    modifier = Modifier.clickable { viewModel.syncNow() },
                )
            }
        }

        // Segmented filter — mint container, white active segment
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .background(MintSurfaceDeep, RoundedCornerShape(12.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            listOf(
                Triple("all", "All", messages.size),
                Triple("synced", "Synced", synced.size),
                Triple("queued", "Queue", queued.size),
                Triple("failed", "Failed", failed.size),
            ).forEach { (key, label, count) ->
                val active = filter == key
                Text(
                    "$label $count",
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) Ink else InkMuted,
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (active) MaterialTheme.colorScheme.surface else androidx.compose.ui.graphics.Color.Transparent,
                            RoundedCornerShape(9.dp),
                        )
                        .clickable { filter = key }
                        .padding(vertical = 7.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }

        AnimatedVisibility(visible = filter == "failed" && failed.isNotEmpty()) {
            Text(
                "Retry all failed",
                style = MaterialTheme.typography.labelLarge,
                color = Green,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clickable { viewModel.retryFailed() },
            )
        }

        if (visible.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(56.dp))
                androidx.compose.material3.Icon(
                    imageVector = Iconsax.MessageText,
                    contentDescription = null,
                    tint = InkMuted,
                    modifier = Modifier.size(34.dp),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    if (messages.isEmpty()) "No payments yet" else "Nothing here",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (messages.isEmpty())
                        "Incoming payment SMS will be recorded here like a passbook. Tap Import inbox to fetch older messages."
                    else
                        "No messages match this filter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                )
            }
        } else {
            // Ledger list — hairline dividers between rows
            LazyColumn(Modifier.fillMaxSize().weight(1f)) {
                items(visible, key = { it.id }) { sms ->
                    LedgerRow(
                        sms = sms,
                        onCopy = {
                            clipboard.setPrimaryClip(ClipData.newPlainText("SMS", sms.message))
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            scope.launch { snackbar.showSnackbar("Copied to clipboard") }
                        },
                    )
                    HorizontalDivider(
                        color = HairlineColor,
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }
        }
        SnackbarHost(hostState = snackbar)
    }
}

private fun isToday(millis: Long): Boolean {
    val cal = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = millis }
    return cal.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR) &&
        cal.get(Calendar.YEAR) == then.get(Calendar.YEAR)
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

/**
 * One passbook entry: status dot + sender + amount right-aligned,
 * meta line (From/TrxID/SIM/time) beneath. Long-press copies the SMS.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun LedgerRow(sms: QueuedSms, onCopy: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(onClick = {}, onLongClick = onCopy)
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusDot(
                synced = sms.status == QueuedSms.STATUS_SYNCED,
                failed = sms.status == QueuedSms.STATUS_FAILED,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                sms.sender,
                style = MaterialTheme.typography.titleSmall,
                color = Ink,
                modifier = Modifier.weight(1f),
            )
            MoneyAmount(amount = sms.amount)
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            MetaLabel("From", sms.payerNumber ?: "—")
            MetaLabel("TrxID", sms.trxId ?: "—")
            MetaLabel("SIM", if (sms.simSlot == "0" || sms.simSlot.isBlank()) "—" else sms.simSlot)
            Spacer(Modifier.weight(1f))
            Text(
                timeFormat.format(Date(sms.timestamp)),
                fontSize = 11.sp,
                color = InkMuted,
            )
        }
    }
}
