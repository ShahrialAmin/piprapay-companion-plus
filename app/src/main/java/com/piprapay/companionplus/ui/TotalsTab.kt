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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.data.QueuedSms
import com.piprapay.companionplus.ui.icons.Iconsax
import com.piprapay.companionplus.ui.theme.Green
import com.piprapay.companionplus.ui.theme.HairlineColor
import com.piprapay.companionplus.ui.theme.Ink
import com.piprapay.companionplus.ui.theme.InkMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val dayFormat = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())

/**
 * Money summary — taste rule: "trace sums to rows; distinguish zero, missing
 * and pending; never add unlike units." Every figure here comes from synced
 * payments only, with the count and the most recent entry visible beside it.
 */
@Composable
fun TotalsTab(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val messages by viewModel.recentMessages.collectAsStateWithLifecycle()
    val syncedPayments = messages.filter { it.status == QueuedSms.STATUS_SYNCED && it.amount != null }

    data class SenderTotal(val count: Int, val sum: Double, val lastAt: Long?)

    val perSender = syncedPayments
        .groupBy { it.sender }
        .map { (sender, list) ->
            sender to SenderTotal(
                count = list.size,
                sum = list.sumOf { it.amount!!.replace(",", "").toDoubleOrNull() ?: 0.0 },
                lastAt = list.maxOfOrNull { it.timestamp },
            )
        }
        .sortedByDescending { it.second.sum }

    val grand = perSender.sumOf { it.second.sum }
    val count = perSender.sumOf { it.second.count }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Headline figure — the one dominant number
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text("Received", style = MaterialTheme.typography.bodySmall, color = InkMuted)
            Text(
                "৳%,.2f".format(grand),
                style = MaterialTheme.typography.displaySmall,
                color = Green,
            )
            Text(
                "$count payments synced",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
            )
        }

        // Per-sender ledger rows — sum traces to its count + last entry
        perSender.forEach { (sender, totals) ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(sender, style = MaterialTheme.typography.titleSmall, color = Ink)
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        androidx.compose.material3.Icon(
                            imageVector = Iconsax.Clock,
                            contentDescription = null,
                            tint = InkMuted,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            buildString {
                                append("${totals.count} payments")
                                totals.lastAt?.let { append(" · last ${dayFormat.format(Date(it))}") }
                            },
                            fontSize = 11.5.sp,
                            color = InkMuted,
                        )
                    }
                }
                Text(
                    "৳%,.2f".format(totals.sum),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                )
            }
            HorizontalDivider(
                color = HairlineColor,
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        if (perSender.isEmpty()) {
            Spacer(Modifier.height(40.dp))
            Text(
                "No synced payments yet — totals appear here after messages sync.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        Spacer(Modifier.height(20.dp))
        Text(
            "Synced payments only · last 200 captured messages",
            fontSize = 10.5.sp,
            color = InkMuted,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
    }
}
