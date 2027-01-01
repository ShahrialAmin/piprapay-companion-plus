package com.piprapay.companionplus.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.UiState
import com.piprapay.companionplus.data.QueuedSms
import com.piprapay.companionplus.data.ServerReachability
import com.piprapay.companionplus.data.serverReachability
import com.piprapay.companionplus.ui.miuix.AppToast
import com.piprapay.companionplus.ui.miuix.BrandMark
import com.piprapay.companionplus.ui.miuix.MiuixButton
import com.piprapay.companionplus.ui.miuix.MiuixButtonStyle
import com.piprapay.companionplus.ui.miuix.MiuixCard
import com.piprapay.companionplus.ui.miuix.MiuixChip
import com.piprapay.companionplus.ui.miuix.MiuixEmptyState
import com.piprapay.companionplus.ui.miuix.MiuixIcon
import com.piprapay.companionplus.ui.miuix.MiuixIconButton
import com.piprapay.companionplus.ui.miuix.MiuixSegmented
import com.piprapay.companionplus.ui.miuix.MiuixSnackbarHost
import com.piprapay.companionplus.ui.miuix.MiuixStatusPill
import com.piprapay.companionplus.ui.miuix.MiuixTextAction
import com.piprapay.companionplus.ui.miuix.MiuixTextField
import com.piprapay.companionplus.ui.miuix.PillTone
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.BillBankStatement
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Error1
import top.yukonga.miuix.kmp.icon.symbol.Import
import top.yukonga.miuix.kmp.icon.symbol.Messages
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Schedule
import top.yukonga.miuix.kmp.icon.symbol.Signal
import top.yukonga.miuix.kmp.icon.symbol.UploadCloud
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val timeFormat = SimpleDateFormat("MMM d, yyyy · hh:mm a", Locale.getDefault())

private val FILTERS = listOf("Pending", "Stored", "Error")

/** Which inline action is running; drives the spinning icon and the "…ing" label. */
private enum class HomeBusy(val label: String) {
    Refreshing("Refreshing"),
    Importing("Importing"),
    Retrying("Retrying"),
}

private fun busyIcon(action: HomeBusy): VariableSymbol = when (action) {
    HomeBusy.Importing -> MiuixIcons.Symbol.Import
    else -> MiuixIcons.Symbol.Refresh
}

/**
 * Home screen — logo + greeting + admin name with sync and retry actions,
 * sliding icon filter tabs with live counters, an action row and the SMS
 * cards. Tapping a card opens an expanding popover with the full message.
 */
@Composable
fun HomeTab(
    viewModel: MainViewModel,
    adminName: String,
    permissionGranted: Boolean,
    onRequestPermissions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val messages by viewModel.recentMessages.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableStateOf("Pending") }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalContext.current.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val haptics = LocalHapticFeedback.current
    var popoverSms by remember { mutableStateOf<QueuedSms?>(null) }
    var busy by remember { mutableStateOf<HomeBusy?>(null) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val searchFocus = remember { FocusRequester() }

    fun statusWord(s: QueuedSms) = when (s.status) {
        QueuedSms.STATUS_SYNCED -> "Stored"
        QueuedSms.STATUS_FAILED -> "Error"
        else -> "Pending"
    }
    fun toneOf(s: QueuedSms) = when (s.status) {
        QueuedSms.STATUS_SYNCED -> PillTone.Success
        QueuedSms.STATUS_FAILED -> PillTone.Error
        else -> PillTone.Neutral
    }
    val errors = messages.count { it.status == QueuedSms.STATUS_FAILED }
    val pending = messages.count { it.status == QueuedSms.STATUS_PENDING }
    val counts = mapOf(
        "Pending" to pending,
        "Stored" to messages.count { it.status == QueuedSms.STATUS_SYNCED },
        "Error" to errors,
    )
    val base = when (filter) {
        "Stored" -> messages.filter { it.status == QueuedSms.STATUS_SYNCED }
        "Error" -> messages.filter { it.status == QueuedSms.STATUS_FAILED }
        else -> messages.filter { it.status == QueuedSms.STATUS_PENDING }
    }
    val q = query.trim()
    val visible = if (q.isEmpty()) base else messages.filter { s ->
        s.sender.contains(q, ignoreCase = true) ||
            s.message.contains(q, ignoreCase = true) ||
            (s.amount?.contains(q, ignoreCase = true) ?: false)
    }
    val emptyTitle = when {
        q.isNotEmpty() -> "No results for \"$q\""
        messages.isEmpty() -> "No payment messages yet"
        else -> "No ${filter.lowercase(Locale.ROOT)} messages"
    }
    val emptySubtitle = when {
        q.isNotEmpty() -> "Try another word."
        messages.isEmpty() -> "New payment SMS will appear here."
        else -> "Switch the filter to see other payments."
    }
    val emptyIcon = if (q.isEmpty() && messages.isEmpty()) MiuixIcons.Symbol.BillBankStatement else MiuixIcons.Symbol.Search

    // Runs the action, then keeps the busy feedback visible for a short beat.
    fun runAction(action: HomeBusy, block: () -> Unit) {
        if (busy != null) return
        busy = action
        block()
        scope.launch {
            delay(1500)
            if (busy == action) busy = null
        }
    }

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
        // Header: logo, greeting + admin name, sync icon button
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandMark(size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    greeting(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                )
                Text(
                    adminName.ifEmpty { "Admin" },
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            if (!searching) {
                MiuixIconButton(
                    icon = MiuixIcons.Symbol.Search,
                    contentDescription = "Search messages",
                    style = MiuixButtonStyle.Tonal,
                    onClick = { searching = true },
                )
                Spacer(Modifier.width(6.dp))
            }
            MiuixIconButton(
                icon = MiuixIcons.Symbol.Refresh,
                contentDescription = "Sync now",
                style = MiuixButtonStyle.Filled,
                enabled = permissionGranted && (busy == null || busy == HomeBusy.Refreshing),
                loading = busy == HomeBusy.Refreshing,
                onClick = { runAction(HomeBusy.Refreshing) { viewModel.syncNow() } },
            )
        }

        // Action-row pill: RED when the SERVER is unreachable (text says why),
        // AMBER when only the device lost internet but a local server is still
        // reachable (e.g. localhost with Wi-Fi off).
        val pairedState = uiState as? UiState.Paired
        val offlinePill = pairedState?.let { s ->
            val serverDown =
                serverReachability(s.serverLastOk, s.serverLastTry) == ServerReachability.OFFLINE
            when {
                serverDown && s.serverFailKind == "device" ->
                    Triple("No internet", PillTone.Error, MiuixIcons.Symbol.Error1)
                serverDown -> Triple("Server offline", PillTone.Error, MiuixIcons.Symbol.Error1)
                !s.deviceOnline -> Triple("No internet", PillTone.Warning, MiuixIcons.Symbol.Signal)
                else -> null
            }
        }

        // Collapsible search bar — opens with a slide + fade, closes back to the icon
        LaunchedEffect(searching) {
            if (searching) {
                delay(120)
                runCatching { searchFocus.requestFocus() }
            }
        }
        AnimatedVisibility(
            visible = searching,
            enter = expandVertically(tween(220)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(140)),
        ) {
            MiuixTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search sender, amount, message",
                leadingIcon = MiuixIcons.Symbol.Search,
                trailing = {
                    MiuixIconButton(
                        icon = MiuixIcons.Symbol.Close1,
                        contentDescription = "Close search",
                        style = MiuixButtonStyle.Text,
                        tint = colors.onSurfaceVariant,
                        size = 32.dp,
                        onClick = {
                            query = ""
                            searching = false
                        },
                    )
                },
                modifier = Modifier
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp)
                    .focusRequester(searchFocus),
            )
        }

        MiuixSegmented(
            options = FILTERS,
            selected = filter,
            onSelect = { filter = it },
            label = { it },
            icon = { key ->
                when (key) {
                    "Stored" -> MiuixIcons.Symbol.Ok
                    "Error" -> MiuixIcons.Symbol.Error1
                    else -> MiuixIcons.Symbol.Schedule
                }
            },
            count = { key -> counts[key] ?: 0 },
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp),
        )

        // Action row — morphs into the busy chip (spinning icon + "Refreshing…" etc.)
        Box(
            Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 10.dp)
                .height(40.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            AnimatedContent(
                targetState = busy,
                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(110)) },
                label = "homeActions",
            ) { action ->
                if (action != null) {
                    MiuixChip(
                        text = action.label,
                        icon = busyIcon(action),
                        onClick = {},
                        loading = true,
                        loadingText = action.label,
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        MiuixChip(
                            text = "Import",
                            icon = MiuixIcons.Symbol.Import,
                            onClick = { runAction(HomeBusy.Importing) { viewModel.importInbox() } },
                        )
                        if (errors > 0) {
                            MiuixChip(
                                text = "Retry",
                                icon = MiuixIcons.Symbol.Refresh,
                                onClick = { runAction(HomeBusy.Retrying) { viewModel.retryFailed() } },
                            )
                        }
                        if (pending > 0) {
                            MiuixTextAction(
                                text = "Upload",
                                icon = MiuixIcons.Symbol.UploadCloud,
                                onClick = { runAction(HomeBusy.Retrying) { viewModel.syncNow() } },
                            )
                        }
                    }
                }
            }
            // Offline status sits at the right end of this row (under the filter
            // tabs, beside the action chips) — it costs no extra vertical space.
            offlinePill?.let { (label, tone, icon) ->
                MiuixStatusPill(
                    text = label,
                    tone = tone,
                    icon = icon,
                    modifier = Modifier.align(Alignment.CenterEnd),
                )
            }
        }

        if (visible.isEmpty() && permissionGranted) {
            Box(
                Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                MiuixEmptyState(
                    icon = emptyIcon,
                    title = emptyTitle,
                    subtitle = emptySubtitle,
                )
            }
        } else {
            LazyColumn(
                Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 104.dp),
            ) {
                if (!permissionGranted) {
                    item {
                        MiuixCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MiuixIcon(MiuixIcons.Symbol.Messages, null, Modifier.size(22.dp), tint = colors.error, filled = true)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("SMS access needed", style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                                    Text(
                                        "Read payment messages from this phone.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            MiuixButton(
                                text = "Allow SMS access",
                                onClick = onRequestPermissions,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                if (visible.isEmpty()) {
                    item {
                        MiuixEmptyState(
                            icon = emptyIcon,
                            title = emptyTitle,
                            subtitle = emptySubtitle,
                        )
                    }
                } else {
                    items(visible, key = { it.id }) { sms ->
                        SmsCard(
                            sms = sms,
                            statusWord = statusWord(sms),
                            tone = toneOf(sms),
                            onClick = { popoverSms = sms },
                            onCopy = {
                                clipboard.setPrimaryClip(ClipData.newPlainText("SMS", sms.message))
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch { snackbar.showSnackbar(AppToast("Message copied", PillTone.Success)) }
                            },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
        }
        // Snackbar floats ABOVE the bottom nav bar — as the last child of a Column
        // it rendered behind the bar and was invisible.
        MiuixSnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 92.dp),
        )
    }

    popoverSms?.let { sms ->
        MessagePopover(
            sms = sms,
            statusWord = statusWord(sms),
            tone = toneOf(sms),
            onDismiss = { popoverSms = null },
            onCopy = {
                clipboard.setPrimaryClip(ClipData.newPlainText("SMS", sms.message))
                scope.launch { snackbar.showSnackbar(AppToast("Message copied", PillTone.Success)) }
            },
        )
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

/** One payment entry: sender + status pill, amount + time, short preview, SIM row. */
@Composable
private fun SmsCard(
    sms: QueuedSms,
    statusWord: String,
    tone: PillTone,
    onClick: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val statusIcon = when (tone) {
        PillTone.Success -> MiuixIcons.Symbol.Ok
        PillTone.Error -> MiuixIcons.Symbol.Error1
        else -> MiuixIcons.Symbol.Schedule
    }
    MiuixCard(
        modifier = modifier,
        onClick = onClick,
        onLongClick = onCopy,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                sms.sender,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(10.dp))
            MiuixStatusPill(statusWord, tone, icon = statusIcon)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            if (sms.amount != null) {
                Text(
                    "৳ ${sms.amount}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                )
                Spacer(Modifier.width(10.dp))
            }
            Spacer(Modifier.weight(1f))
            Text(
                timeFormat.format(Date(sms.timestamp)),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            sms.message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface.copy(alpha = 0.78f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            MiuixIcon(MiuixIcons.Symbol.Signal, null, Modifier.size(14.dp), tint = colors.onSurfaceVariant)
            Spacer(Modifier.width(5.dp))
            Text(
                "SIM ${if (sms.simSlot.isBlank() || sms.simSlot == "0") "—" else sms.simSlot}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            MiuixIcon(MiuixIcons.Symbol.ChevronForward, null, Modifier.size(16.dp), tint = colors.onSurfaceVariant)
        }
    }
}
