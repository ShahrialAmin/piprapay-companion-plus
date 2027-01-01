package com.piprapay.companionplus.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.piprapay.companionplus.SendersUi
import com.piprapay.companionplus.UiState
import com.piprapay.companionplus.ui.miuix.MiuixCard
import com.piprapay.companionplus.ui.miuix.MiuixDivider
import com.piprapay.companionplus.ui.miuix.MiuixEmptyState
import com.piprapay.companionplus.ui.miuix.MiuixIconButton
import com.piprapay.companionplus.ui.miuix.MiuixLargeHeader
import com.piprapay.companionplus.ui.miuix.MiuixSnackbarHost
import com.piprapay.companionplus.ui.miuix.MiuixSwitch
import com.piprapay.companionplus.ui.miuix.PillTone
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Contacts
import top.yukonga.miuix.kmp.icon.symbol.Refresh

/**
 * Senders screen — large title with a spinning refresh icon action and one
 * grouped card of whitelisted senders, each with a MIUIX switch.
 *
 * Refresh state is owned by the ViewModel's [SendersUi]: the spinner follows the
 * real request, and failures surface as a snackbar instead of being swallowed.
 * The snackbar floats ABOVE the bottom nav bar — as the last child of a Column
 * it rendered behind the bar and was invisible.
 */
@Composable
fun SendersTab(
    paired: UiState.Paired,
    sendersUi: SendersUi,
    onToggle: (String, Boolean) -> Unit,
    onRefresh: () -> Unit,
    onErrorConsumed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val enabled = paired.enabledSenders ?: paired.whitelist.toSet()
    val snackbar = remember { SnackbarHostState() }
    val toastTone = remember { mutableStateOf(PillTone.Success) }

    // Every finished refresh (success or failure) bumps eventId -> show one
    // MIUIX toast (green check / red alert), then let the ViewModel clear it.
    LaunchedEffect(sendersUi.eventId) {
        val msg = sendersUi.message ?: return@LaunchedEffect
        snackbar.currentSnackbarData?.dismiss()  // replace any message still showing
        toastTone.value = if (sendersUi.isError) PillTone.Error else PillTone.Success
        snackbar.showSnackbar(msg)               // suspends until dismissed/timeout
        onErrorConsumed()
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            MiuixLargeHeader(
                title = "Senders",
                subtitle = if (sendersUi.busy) "Refreshing" else "${enabled.size} of ${paired.whitelist.size} active",
                loadingSubtitle = sendersUi.busy,
                trailing = {
                    MiuixIconButton(
                        icon = MiuixIcons.Symbol.Refresh,
                        contentDescription = "Refresh senders",
                        loading = sendersUi.busy,
                        onClick = onRefresh,
                    )
                },
            )

            if (paired.whitelist.isEmpty()) {
                Box(
                    Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    MiuixEmptyState(
                        icon = MiuixIcons.Symbol.Contacts,
                        title = "No senders yet",
                        subtitle = if (sendersUi.busy) "Refreshing…" else "Tap refresh to load the sender list.",
                    )
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 104.dp),
                ) {
                    item {
                        MiuixCard(contentPadding = PaddingValues(0.dp)) {
                            paired.whitelist.forEachIndexed { index, sender ->
                                val isOn = sender in enabled
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggle(sender, !isOn) }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        sender,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isOn) colors.onSurface else colors.onSurface.copy(alpha = 0.5f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    MiuixSwitch(
                                        checked = isOn,
                                        onCheckedChange = { onToggle(sender, it) },
                                    )
                                }
                                if (index < paired.whitelist.lastIndex) MiuixDivider()
                            }
                        }
                    }
                }
            }
        }

        MiuixSnackbarHost(
            hostState = snackbar,
            tone = toastTone,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 92.dp),
        )
    }
}