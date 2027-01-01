package com.piprapay.companionplus.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.data.AppLog
import com.piprapay.companionplus.ui.miuix.MiuixCard
import com.piprapay.companionplus.ui.miuix.MiuixEmptyState
import com.piprapay.companionplus.ui.miuix.MiuixIcon
import com.piprapay.companionplus.ui.miuix.MiuixIconButton
import com.piprapay.companionplus.ui.miuix.MiuixTopBar
import com.piprapay.companionplus.ui.theme.LocalMiuixExtras
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Error1
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Notes
import top.yukonga.miuix.kmp.icon.symbol.Ok

/** Full-screen log view: MIUIX top bar with icon actions, then one rounded card per event. */
@Composable
fun LoggerScreen(onClose: () -> Unit, modifier: Modifier = Modifier) {
    // System back / gesture closes this screen instead of leaving the app.
    BackHandler { onClose() }
    val colors = MaterialTheme.colorScheme
    val extras = LocalMiuixExtras.current
    val entries by AppLog.entries.collectAsStateWithLifecycle()
    var copied by remember { mutableStateOf(false) }

    Box(modifier.fillMaxSize().background(colors.background)) {
        Column(Modifier.fillMaxSize()) {
            MiuixTopBar(
                title = "Logger",
                onBack = onClose,
                actions = {
                    MiuixIconButton(
                        icon = if (copied) MiuixIcons.Symbol.Ok else MiuixIcons.Symbol.Copy,
                        contentDescription = if (copied) "Copied" else "Copy log",
                        filled = copied,
                        onClick = { if (AppLog.copyToClipboard()) copied = true },
                    )
                    Spacer(Modifier.width(8.dp))
                    MiuixIconButton(
                        icon = MiuixIcons.Symbol.Delete,
                        contentDescription = "Clear log",
                        onClick = { AppLog.clear() },
                    )
                },
            )

            if (entries.isEmpty()) {
                Box(
                    Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    MiuixEmptyState(
                        icon = MiuixIcons.Symbol.Notes,
                        title = "No events yet",
                        subtitle = "Activity appears here.",
                    )
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 24.dp),
                ) {
                    items(entries) { entry ->
                        val tint = when (entry.level) {
                            AppLog.LEVEL_OK -> extras.success
                            AppLog.LEVEL_ERROR -> colors.error
                            else -> colors.onSurfaceVariant
                        }
                        val icon = when (entry.level) {
                            AppLog.LEVEL_OK -> MiuixIcons.Symbol.Ok
                            AppLog.LEVEL_ERROR -> MiuixIcons.Symbol.Error1
                            else -> MiuixIcons.Symbol.Info
                        }
                        MiuixCard(contentPadding = PaddingValues(14.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                MiuixIcon(icon, null, Modifier.padding(top = 2.dp).size(16.dp), tint = tint, filled = true)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            entry.tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primary,
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            AppLog.formatTime(entry),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        entry.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
