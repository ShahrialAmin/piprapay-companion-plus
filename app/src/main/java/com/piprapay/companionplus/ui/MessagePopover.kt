package com.piprapay.companionplus.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.piprapay.companionplus.data.QueuedSms
import com.piprapay.companionplus.ui.miuix.MiuixButton
import com.piprapay.companionplus.ui.miuix.MiuixIcon
import com.piprapay.companionplus.ui.miuix.MiuixStatusPill
import com.piprapay.companionplus.ui.miuix.PillTone
import com.piprapay.companionplus.ui.theme.DialogShape
import com.piprapay.companionplus.ui.theme.InnerShape
import com.piprapay.companionplus.ui.theme.LocalMiuixExtras
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Error1
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Profile
import top.yukonga.miuix.kmp.icon.symbol.Schedule
import top.yukonga.miuix.kmp.icon.symbol.Send
import top.yukonga.miuix.kmp.icon.symbol.Signal
import top.yukonga.miuix.kmp.icon.symbol.Tags
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val popoverTime = SimpleDateFormat("MMM d, yyyy · hh:mm a", Locale.getDefault())

/**
 * Payment popover: opens from a message card as a floating rounded card that
 * scales in and expands to show the full message and every detail.
 */
@Composable
fun MessagePopover(
    sms: QueuedSms,
    statusWord: String,
    tone: PillTone,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
) {
    // System back / gesture dismisses the popover instead of leaving the app.
    BackHandler { onDismiss() }
    val colors = MaterialTheme.colorScheme
    val extras = LocalMiuixExtras.current
    val statusIcon = when (tone) {
        PillTone.Success -> MiuixIcons.Symbol.Ok
        PillTone.Error -> MiuixIcons.Symbol.Error1
        else -> MiuixIcons.Symbol.Schedule
    }
    // `shown` drives both enter and exit. Closing flips it to false and the
    // parent is told to remove the popover only after the exit animation ends.
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val close = { shown = false }
    LaunchedEffect(shown) {
        if (!shown) {
            delay(260)
            onDismiss()
        }
    }
    Dialog(
        onDismissRequest = { if (shown) close() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val scrim by animateColorAsState(
            targetValue = if (shown) extras.sheetScrim else Color.Transparent,
            animationSpec = tween(220),
            label = "popoverScrim",
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { if (shown) close() },
                )
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visible = shown,
                enter = fadeIn(tween(180)) + scaleIn(tween(280), initialScale = 0.82f),
                exit = fadeOut(tween(180)) + scaleOut(tween(220), targetScale = 0.85f),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 580.dp)
                        .clip(DialogShape)
                        .background(colors.surface)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                sms.sender,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (sms.amount != null) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "৳ ${sms.amount}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface,
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        MiuixStatusPill(statusWord, tone, icon = statusIcon)
                    }

                    Spacer(Modifier.height(14.dp))
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(InnerShape)
                            .background(colors.surfaceVariant)
                            .padding(14.dp),
                    ) {
                        Text("Message", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text(sms.message, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
                    }

                    Spacer(Modifier.height(14.dp))
                    PopoverRow(MiuixIcons.Symbol.Schedule, "Time", popoverTime.format(Date(sms.timestamp)))
                    PopoverRow(
                        MiuixIcons.Symbol.Signal,
                        "SIM",
                        if (sms.simSlot.isBlank() || sms.simSlot == "0") "—" else "SIM ${sms.simSlot}",
                    )
                    // Sender / TrxID / From rows are long-press copyable (hint icon at the end).
                    PopoverRow(MiuixIcons.Symbol.Send, "Sender", sms.sender, copyable = true)
                    sms.trxId?.let {
                        PopoverRow(MiuixIcons.Symbol.Tags, "TrxID", it, copyable = true)
                    }
                    sms.payerNumber?.let {
                        PopoverRow(MiuixIcons.Symbol.Profile, "From", it, copyable = true)
                    }

                    Spacer(Modifier.height(18.dp))
                    MiuixButton(
                        text = "Copy message",
                        icon = MiuixIcons.Symbol.Copy,
                        onClick = {
                            onCopy()
                            close()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun PopoverRow(
    icon: VariableSymbol,
    label: String,
    value: String,
    copyable: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalMiuixExtras.current
    var flashed by remember { mutableStateOf(false) }
    val clipboard = LocalContext.current.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(flashed) {
        if (flashed) {
            delay(1300)
            flashed = false
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .then(
                if (copyable) {
                    // Hold the row: the value goes straight to the clipboard.
                    // (This Compose version wants interactionSource/indication/onClick
                    // passed explicitly — same pattern the scrim/card clicks use;
                    // feedback comes from the haptic + green-check flash.)
                    Modifier.combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                        onLongClick = {
                            clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            flashed = true
                        },
                    )
                } else {
                    Modifier
                },
            )
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MiuixIcon(icon, null, Modifier.size(18.dp), tint = colors.primary)
        Spacer(Modifier.width(12.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.width(52.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (copyable) {
            Spacer(Modifier.width(8.dp))
            // Long-press hint — flips to a green check right after copying.
            MiuixIcon(
                if (flashed) MiuixIcons.Symbol.Ok else MiuixIcons.Symbol.Copy,
                null,
                Modifier.size(15.dp),
                tint = if (flashed) extras.success else colors.onSurfaceVariant,
            )
        }
    }
}
