package com.piprapay.companionplus.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.data.QueuedSms
import com.piprapay.companionplus.ui.components.EmptyState
import com.piprapay.companionplus.ui.components.PillButton
import com.piprapay.companionplus.ui.components.RefCard
import com.piprapay.companionplus.ui.components.RefTopBar
import com.piprapay.companionplus.ui.components.StatusFilterRow
import com.piprapay.companionplus.ui.components.StatusPill
import com.piprapay.companionplus.ui.icons.Iconsax
import com.piprapay.companionplus.ui.theme.Primary
import com.piprapay.companionplus.ui.theme.StadiumShape
import com.piprapay.companionplus.ui.theme.TextPrimary
import com.piprapay.companionplus.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val timeFormat = SimpleDateFormat("MMM d, yyyy · hh:mm a", Locale.getDefault())

/**
 * Payments screen — reference design:
 * white top bar (logo + greeting) / filter card (Pending Stored Used Error) /
 * message cards with solid pill badges / bottom sheet on tap.
 */
@Composable
fun MessagesTab(
    viewModel: MainViewModel,
    adminName: String,
    permissionGranted: Boolean,
    onRequestPermissions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val messages by viewModel.recentMessages.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableStateOf("Pending") }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalContext.current.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val haptics = LocalHapticFeedback.current
    var sheetSms by remember { mutableStateOf<QueuedSms?>(null) }

    // Map app states to the server's reference vocabulary
    fun statusWord(s: QueuedSms) = when (s.status) {
        QueuedSms.STATUS_SYNCED -> "Stored"
        QueuedSms.STATUS_FAILED -> "Error"
        else -> "Pending"
    }
    val counts = listOf(
        "Pending" to messages.count { it.status == QueuedSms.STATUS_PENDING },
        "Stored" to messages.count { it.status == QueuedSms.STATUS_SYNCED },
        "Error" to messages.count { it.status == QueuedSms.STATUS_FAILED },
    )
    val visible = when (filter) {
        "Stored" -> messages.filter { it.status == QueuedSms.STATUS_SYNCED }
        "Error" -> messages.filter { it.status == QueuedSms.STATUS_FAILED }
        else -> messages.filter { it.status == QueuedSms.STATUS_PENDING }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // White top bar: logo + greeting (reference screenshot layout)
        RefTopBar {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Iconsax.CardTick,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "PipraPay",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                if (permissionGranted) {
                    Text(
                        "Sync now",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Primary,
                        modifier = Modifier.clickable { viewModel.syncNow() },
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "${greeting()}, ${adminName.ifEmpty { "Admin" }}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }

        LazyColumn(
            Modifier.fillMaxSize().weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        ) {
            if (!permissionGranted) {
                item {
                    RefCard {
                        Text(
                            "SMS access is required to record payments. " +
                                "It stays on this phone and syncs to your server.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                        )
                        Spacer(Modifier.height(12.dp))
                        PillButton(
                            text = "Allow SMS access",
                            onClick = onRequestPermissions,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Filter card — reference: Pending / Stored / Error (Used kept for server parity)
            item {
                StatusFilterRow(
                    filters = counts,
                    selected = filter,
                    onSelect = { filter = it },
                )
            }

            // Quiet row of secondary actions with icons
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Icon(
                        Iconsax.RefreshLeft,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        "Import inbox",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Primary,
                        modifier = Modifier.clickable { viewModel.importInbox() },
                    )
                    if (filter == "Error" && counts[2].second > 0) {
                        Text(
                            "Retry failed",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Primary,
                            modifier = Modifier.clickable { viewModel.retryFailed() },
                        )
                    }
                }
            }

            if (visible.isEmpty()) {
                item {
                    EmptyState(
                        icon = {
                            Icon(
                                Iconsax.MessageText,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(40.dp),
                            )
                        },
                        line = if (messages.isEmpty()) "No payment messages yet"
                        else "No ${filter.lowercase()} messages",
                    )
                }
            } else {
                items(visible, key = { it.id }) { sms ->
                    MessageCard(
                        sms = sms,
                        statusWord = statusWord(sms),
                        onClick = { sheetSms = sms },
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

    // Bottom sheet — payment details (reference: Message Details sheet)
    sheetSms?.let { sms ->
        MessageDetailSheet(
            sms = sms,
            statusWord = statusWord(sms),
            onDismiss = { sheetSms = null },
            onCopy = {
                clipboard.setPrimaryClip(ClipData.newPlainText("SMS", sms.message))
                scope.launch { snackbar.showSnackbar("Message copied") }
            },
        )
    }
}

private fun greeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        in 17..20 -> "Good Evening"
        else -> "Good Night"
    }
}

/** One payment entry in a white card — reference: bkash · sim:1 · date + body + pill. */
@Composable
private fun MessageCard(
    sms: QueuedSms,
    statusWord: String,
    onClick: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RefCard(
        modifier = modifier.combinedClickableCompat(onClick, onCopy),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                sms.sender,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
            )
            StatusPill(status = statusWord)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "sim:${if (sms.simSlot.isBlank()) "—" else sms.simSlot} · ${timeFormat.format(Date(sms.timestamp))}",
            fontSize = 10.5.sp,
            color = TextSecondary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            sms.message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            maxLines = 3,
        )
        sms.amount?.let {
            Spacer(Modifier.height(6.dp))
            Text(
                "৳ $it",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
            )
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
private fun Modifier.combinedClickableCompat(onClick: () -> Unit, onLongClick: () -> Unit): Modifier =
    this.then(
        this.combinedClickable(onClick = onClick, onLongClick = onLongClick)
    )
