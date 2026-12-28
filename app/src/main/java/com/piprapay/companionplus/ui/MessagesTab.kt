package com.piprapay.companionplus.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.data.QueuedSms
import com.piprapay.companionplus.ui.icons.Iconsax
import com.piprapay.companionplus.ui.theme.Charcoal
import com.piprapay.companionplus.ui.theme.Emerald
import com.piprapay.companionplus.ui.theme.Slate
import com.piprapay.companionplus.ui.theme.StadiumShape
import com.piprapay.companionplus.ui.theme.SurfaceSoft
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val timeFormat = SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault())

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
        // Header: greeting + admin (kept logic, new visual)
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                greeting(),
                fontSize = 13.sp,
                color = Slate,
            )
            Text(
                adminName.ifEmpty { "Administrator" },
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Charcoal,
            )
        }

        if (!permissionGranted) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                    "SMS permissions are required to capture payments.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Charcoal,
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onRequestPermissions, shape = StadiumShape) { Text("Grant permissions") }
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                androidx.compose.material3.OutlinedButton(
                    onClick = viewModel::importInbox,
                    shape = StadiumShape,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SurfaceSoft,
                        contentColor = Charcoal,
                    ),
                ) {
                    Icon(Iconsax.RefreshLeft, contentDescription = null, modifier = Modifier.height(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Import inbox", fontSize = 13.sp)
                }
                Button(onClick = viewModel::syncNow, shape = StadiumShape, modifier = Modifier.weight(1f)) {
                    Text("Sync now", fontSize = 13.sp)
                }
            }
        }

        // Segmented pill filter bar: soft container, white active pill
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .background(SurfaceSoft, RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(
                "all" to ("All" to messages.size),
                "synced" to ("Synced" to synced.size),
                "queued" to ("Queue" to queued.size),
                "failed" to ("Failed" to failed.size),
            ).forEach { (key, label) ->
                val active = filter == key
                Text(
                    "${label.first} · ${label.second}",
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) Charcoal else Slate,
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = if (active) MaterialTheme.colorScheme.surface else androidx.compose.ui.graphics.Color.Transparent,
                            shape = RoundedCornerShape(9.dp),
                        )
                        .clickable { filter = key }
                        .padding(vertical = 8.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }

        if (filter == "failed" && failed.isNotEmpty()) {
            androidx.compose.material3.OutlinedButton(
                onClick = viewModel::retryFailed,
                shape = StadiumShape,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceSoft,
                    contentColor = Charcoal,
                ),
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Icon(Iconsax.RefreshLeft, contentDescription = null, modifier = Modifier.height(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Retry all failed", fontSize = 13.sp)
            }
        }

        if (visible.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(48.dp))
                Text(
                    "No messages here",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Charcoal,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    if (messages.isEmpty())
                        "New payment SMS will appear here. Press Import inbox to fetch existing messages."
                    else
                        "Nothing matches this filter.",
                    fontSize = 13.sp,
                    color = Slate,
                )
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp,
                ),
            ) {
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
    val (badgeBg, badgeText) = when (sms.status) {
        QueuedSms.STATUS_SYNCED -> Emerald to "SYNCED"
        QueuedSms.STATUS_FAILED -> androidx.compose.ui.graphics.Color(0xFFFEE2E2) to "FAILED"
        else -> androidx.compose.ui.graphics.Color(0xFFE5E7EB) to "PENDING"
    }
    val badgeColor = if (sms.status == QueuedSms.STATUS_FAILED) androidx.compose.ui.graphics.Color(0xFFB91C1C) else Color.White

    // Soft tonal card: 16dp radius, zero elevation, no border (flat fintech surface)
    androidx.compose.material3.Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(onClick = {}, onLongClick = onCopy),
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = SurfaceSoft),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    sms.sender,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                // Status pill badge
                Text(
                    badgeText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    modifier = Modifier
                        .background(badgeBg, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            sms.amount?.let {
                Spacer(Modifier.height(10.dp))
                Text(
                    "৳ $it",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Charcoal,
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Field("From", sms.payerNumber ?: "—")
                Field("TrxID", sms.trxId ?: "—")
                Field("SIM", if (sms.simSlot == "0" || sms.simSlot.isBlank()) "—" else "SIM ${sms.simSlot}")
            }

            Spacer(Modifier.height(10.dp))
            Text(
                timeFormat.format(Date(sms.timestamp)),
                fontSize = 11.sp,
                color = Slate,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                sms.message,
                fontSize = 12.sp,
                color = Slate,
                maxLines = 3,
            )
        }
    }
}

@Composable
private fun Field(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, fontSize = 10.sp, color = Slate)
        Text(
            value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Charcoal,
        )
    }
}
