package com.piprapay.companionplus.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.data.QueuedSms
import com.piprapay.companionplus.ui.miuix.MiuixCard
import com.piprapay.companionplus.ui.miuix.MiuixDivider
import com.piprapay.companionplus.ui.miuix.MiuixEmptyState
import com.piprapay.companionplus.ui.miuix.MiuixIcon
import com.piprapay.companionplus.ui.miuix.MiuixLargeHeader
import com.piprapay.companionplus.ui.miuix.MiuixSegmented
import com.piprapay.companionplus.ui.theme.InnerShape
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Schedule
import top.yukonga.miuix.kmp.icon.symbol.Wallet
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

private val dayFormat = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
private val rangeFieldFormat = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())
private val rangeShortFormat = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())

private val RANGE_OPTIONS = listOf("Today", "7 days", "30 days", "Range")

private enum class DateField { From, To }

/**
 * Summary screen — MIUIX hero card with the one dominant figure, a custom
 * date filter (Today / 7 days / 30 days / custom range) and one row per
 * sender. Every figure comes from synced payments.
 */
@Composable
fun SummaryTab(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val messages by viewModel.recentMessages.collectAsStateWithLifecycle()

    var preset by rememberSaveable { mutableStateOf("Today") }
    var fromEpoch by rememberSaveable { mutableLongStateOf(LocalDate.now().minusDays(6).toEpochDay()) }
    var toEpoch by rememberSaveable { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    var picker by remember { mutableStateOf<DateField?>(null) }

    val today = LocalDate.now()
    val fromDate = LocalDate.ofEpochDay(fromEpoch)
    val toDate = LocalDate.ofEpochDay(toEpoch)
    val startDate: LocalDate
    val endDate: LocalDate
    when (preset) {
        "7 days" -> {
            startDate = today.minusDays(6)
            endDate = today
        }
        "30 days" -> {
            startDate = today.minusDays(29)
            endDate = today
        }
        "Range" -> {
            startDate = fromDate
            endDate = toDate
        }
        else -> {
            startDate = today
            endDate = today
        }
    }
    val zone = ZoneId.systemDefault()
    val startMs = startDate.atStartOfDay(zone).toInstant().toEpochMilli()
    val endMs = endDate.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()

    val rangeLabel = if (startDate == endDate) {
        if (startDate == today) "Today" else startDate.format(rangeShortFormat)
    } else {
        "${startDate.format(rangeShortFormat)} – ${endDate.format(rangeShortFormat)}"
    }

    val inRange = messages.filter {
        it.status == QueuedSms.STATUS_SYNCED && it.amount != null && it.timestamp in startMs until endMs
    }

    data class SenderTotal(val count: Int, val sum: Double, val lastAt: Long?)

    val perSender = inRange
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

    Column(modifier = modifier.fillMaxSize()) {
        MiuixLargeHeader(title = "Summary")

        // Custom date filter — segmented presets plus a custom calendar range (no white container)
        MiuixSegmented(
            options = RANGE_OPTIONS,
            selected = preset,
            onSelect = { preset = it },
            label = { it },
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        AnimatedVisibility(
            visible = preset == "Range",
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Row(
                Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RangeField(
                    label = "From",
                    date = fromDate,
                    modifier = Modifier.weight(1f),
                    onClick = { picker = DateField.From },
                )
                RangeField(
                    label = "To",
                    date = toDate,
                    modifier = Modifier.weight(1f),
                    onClick = { picker = DateField.To },
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Hero card — one dominant number on the brand colour
        MiuixCard(
            modifier = Modifier.padding(horizontal = 20.dp),
            containerColor = colors.primary,
            contentPadding = PaddingValues(20.dp),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Total received · $rangeLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "৳%,.2f".format(grand),
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "$count payments synced",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
                MiuixIcon(
                    MiuixIcons.Symbol.Wallet,
                    null,
                    Modifier.size(30.dp),
                    tint = Color.White.copy(alpha = 0.9f),
                    filled = true,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (perSender.isEmpty()) {
            Box(
                Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                MiuixEmptyState(
                    icon = MiuixIcons.Symbol.Wallet,
                    title = "No payments in this range",
                    subtitle = "Pick another date or sync new payments.",
                )
            }
        } else {
            LazyColumn(
                Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 104.dp),
            ) {
                item {
                    MiuixCard(contentPadding = PaddingValues(0.dp)) {
                        perSender.forEachIndexed { index, (sender, totals) ->
                            Row(
                                Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        sender,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        buildString {
                                            append("${totals.count} payments")
                                            totals.lastAt?.let { append(" · ${dayFormat.format(Date(it))}") }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "৳%,.2f".format(totals.sum),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface,
                                )
                            }
                            if (index < perSender.lastIndex) MiuixDivider()
                        }
                    }
                }
            }
        }
    }

    picker?.let { field ->
        val initial = if (field == DateField.From) fromDate else toDate
        MiuixDatePickerDialog(
            title = if (field == DateField.From) "From date" else "To date",
            initialDate = initial,
            minDate = if (field == DateField.To) fromDate else null,
            maxDate = if (field == DateField.From) toDate else today,
            onPick = { picked ->
                val epoch = picked.toEpochDay()
                if (field == DateField.From) {
                    fromEpoch = epoch
                    if (toEpoch < epoch) toEpoch = epoch
                } else {
                    toEpoch = epoch
                    if (fromEpoch > epoch) fromEpoch = epoch
                }
                picker = null
            },
            onDismiss = { picker = null },
        )
    }
}

@Composable
private fun RangeField(
    label: String,
    date: LocalDate,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(InnerShape)
            .background(colors.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MiuixIcon(MiuixIcons.Symbol.Schedule, null, Modifier.size(14.dp), tint = colors.primary)
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
        Spacer(Modifier.height(2.dp))
        Text(
            date.format(rangeFieldFormat),
            style = MaterialTheme.typography.titleSmall,
            color = colors.onSurface,
            maxLines = 1,
        )
    }
}
