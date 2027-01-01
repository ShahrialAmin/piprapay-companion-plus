package com.piprapay.companionplus.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Popup
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piprapay.companionplus.BuildConfig
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.UiState
import com.piprapay.companionplus.data.ServerReachability
import com.piprapay.companionplus.data.formatAgo
import com.piprapay.companionplus.data.serverReachability
import com.piprapay.companionplus.ui.miuix.BrandLockup
import com.piprapay.companionplus.ui.miuix.MiuixAlertDialog
import com.piprapay.companionplus.ui.miuix.MiuixCard
import com.piprapay.companionplus.ui.miuix.MiuixDivider
import com.piprapay.companionplus.ui.miuix.MiuixIcon
import com.piprapay.companionplus.ui.miuix.MiuixLargeHeader
import com.piprapay.companionplus.ui.miuix.MiuixRow
import com.piprapay.companionplus.ui.miuix.MiuixSectionLabel
import com.piprapay.companionplus.ui.miuix.MiuixSegmented
import com.piprapay.companionplus.ui.miuix.MiuixSwitch
import com.piprapay.companionplus.ui.theme.CardShape
import com.piprapay.companionplus.ui.theme.LocalMiuixExtras
import com.piprapay.companionplus.ui.theme.StadiumShape
import com.piprapay.companionplus.ui.theme.ThemeMode
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.CloudService
import top.yukonga.miuix.kmp.icon.symbol.Document
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.LightDarkMode
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.PhoneIcon
import top.yukonga.miuix.kmp.icon.symbol.Power
import top.yukonga.miuix.kmp.icon.symbol.Profile
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Send

/**
 * Settings screen — MIUIX grouped cards: profile, sync switch, device info,
 * appearance segments, advanced actions and the danger zone. Overlays slide in.
 */
@Composable
fun SettingsTab(
    paired: UiState.Paired,
    viewModel: MainViewModel,
    onUnpair: () -> Unit,
    onCaptureToggle: (Boolean) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    currentTheme: ThemeMode,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    var confirmUnpair by remember { mutableStateOf(false) }
    var showLog by remember { mutableStateOf(false) }
    var showSimulate by remember { mutableStateOf(false) }

    Box(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 104.dp)
        ) {
            MiuixLargeHeader(title = "Settings")

            // Profile card
            MiuixCard(Modifier.padding(horizontal = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(colors.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            paired.adminName.trim().firstOrNull()?.uppercase() ?: "A",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimaryContainer,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            paired.adminName.ifEmpty { "Admin" },
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            paired.adminEmail.ifEmpty { "Account owner" },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }

            // Sync master switch
            MiuixSectionLabel("SYNC")
            MiuixCard(Modifier.padding(horizontal = 20.dp), contentPadding = PaddingValues(0.dp)) {
                MiuixRow(
                    title = "PipraPay sync",
                    icon = MiuixIcons.Symbol.Refresh,
                    trailing = {
                        MiuixSwitch(
                            checked = paired.captureEnabled,
                            onCheckedChange = onCaptureToggle,
                        )
                    },
                )
            }

            // Device + server info
            MiuixSectionLabel("DEVICE")
            MiuixCard(Modifier.padding(horizontal = 20.dp), contentPadding = PaddingValues(0.dp)) {
                MiuixRow(
                    title = "Server",
                    subtitle = paired.serverUrl,
                    icon = MiuixIcons.Symbol.CloudService,
                    trailing = {
                        ServerStatusDot(
                            paired.serverLastOk,
                            paired.serverLastTry,
                            paired.serverFailKind,
                            onCheckNow = { viewModel.probeServerNow(force = true) },
                        )
                    },
                )
                MiuixDivider()
                MiuixRow(
                    title = "Device",
                    subtitle = paired.deviceName.ifEmpty { "This device" },
                    icon = MiuixIcons.Symbol.PhoneIcon,
                )
                MiuixDivider()
                MiuixRow(
                    title = "Version",
                    subtitle = BuildConfig.VERSION_NAME,
                    icon = MiuixIcons.Symbol.Info,
                )
            }

            // Appearance
            MiuixSectionLabel("APPEARANCE")
            MiuixCard(Modifier.padding(horizontal = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MiuixIcon(
                        MiuixIcons.Symbol.LightDarkMode,
                        null,
                        Modifier.size(22.dp),
                        tint = colors.primary,
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(
                        "Theme",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface,
                    )
                }
                Spacer(Modifier.height(12.dp))
                MiuixSegmented(
                    options = ThemeMode.entries,
                    selected = currentTheme,
                    onSelect = onThemeChange,
                    label = { it.label },
                )
            }

            // Advanced
            MiuixSectionLabel("ADVANCED")
            MiuixCard(Modifier.padding(horizontal = 20.dp), contentPadding = PaddingValues(0.dp)) {
                MiuixRow(
                    title = "Logger",
                    icon = MiuixIcons.Symbol.Document,
                    trailing = { TrailingChevron() },
                    onClick = { showLog = true },
                )
                MiuixDivider()
                MiuixRow(
                    title = "Simulate payment",
                    icon = MiuixIcons.Symbol.Send,
                    trailing = { TrailingChevron() },
                    onClick = { showSimulate = true },
                )
            }

            // Account / danger zone
            MiuixSectionLabel("ACCOUNT")
            MiuixCard(Modifier.padding(horizontal = 20.dp), contentPadding = PaddingValues(0.dp)) {
                MiuixRow(
                    title = "Unpair this device",
                    titleColor = colors.error,
                    icon = MiuixIcons.Symbol.Power,
                    iconTint = colors.error,
                    trailing = { TrailingChevron(tint = colors.error) },
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        confirmUnpair = true
                    },
                )
            }

            // Credits
            MiuixSectionLabel("CREDITS")
            MiuixCard(Modifier.padding(horizontal = 20.dp), contentPadding = PaddingValues(0.dp)) {
                MiuixRow(
                    title = "Developer",
                    subtitle = "Shahrial Amin",
                    icon = MiuixIcons.Symbol.Profile,
                    trailing = { TrailingChevron() },
                    onClick = { openLink(context, "https://github.com/ShahrialAmin") },
                )
                MiuixDivider()
                MiuixRow(
                    title = "Source code",
                    subtitle = "github.com/ShahrialAmin/piprapay-companion-plus",
                    icon = MiuixIcons.Symbol.Link,
                    trailing = { TrailingChevron() },
                    onClick = { openLink(context, "https://github.com/ShahrialAmin/piprapay-companion-plus") },
                )
            }

            Spacer(Modifier.height(26.dp))
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BrandLockup(markSize = 26.dp, titleSize = 14)
                Spacer(Modifier.height(6.dp))
                Text(
                    "v${BuildConfig.VERSION_NAME} · MIT",
                    fontSize = 11.sp,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        AnimatedVisibility(
            visible = showLog,
            enter = slideInHorizontally(tween(300)) { it } + fadeIn(tween(200)),
            exit = slideOutHorizontally(tween(240)) { it } + fadeOut(tween(180)),
        ) {
            LoggerScreen(onClose = { showLog = false })
        }
        AnimatedVisibility(
            visible = showSimulate,
            enter = slideInHorizontally(tween(300)) { it } + fadeIn(tween(200)),
            exit = slideOutHorizontally(tween(240)) { it } + fadeOut(tween(180)),
        ) {
            SimulateScreen(viewModel = viewModel, onClose = { showSimulate = false })
        }
    }

    if (confirmUnpair) {
        MiuixAlertDialog(
            title = "Unpair this device?",
            text = "The server session will be cleared from this phone. You will need the admin One-Time Password to pair again.",
            confirmText = "Unpair",
            destructive = true,
            onConfirm = {
                confirmUnpair = false
                onUnpair()
            },
            onDismiss = { confirmUnpair = false },
        )
    }
}

/**
 * Small green/red/grey dot at the right end of the Server row. Tap it for a
 * rounded MIUIX-style tooltip: Online/Offline + when the server was last
 * checked, with a "Check now" action that forces an immediate probe.
 */
@Composable
private fun ServerStatusDot(lastOk: Long, lastTry: Long, failKind: String, onCheckNow: () -> Unit) {
    val extras = LocalMiuixExtras.current
    val colors = MaterialTheme.colorScheme
    val reach = serverReachability(lastOk, lastTry)
    var expanded by remember { mutableStateOf(false) }
    val dotColor = when (reach) {
        ServerReachability.ONLINE -> extras.success
        ServerReachability.OFFLINE -> colors.error
        ServerReachability.UNKNOWN -> colors.onSurfaceVariant
    }
    val statusWord = when (reach) {
        ServerReachability.ONLINE -> "Online"
        ServerReachability.OFFLINE -> "Offline"
        ServerReachability.UNKNOWN -> "Not checked"
    }
    // Specific: WHO is unreachable — the device (no network for this URL) or the server.
    val subLine = when (reach) {
        ServerReachability.ONLINE -> "Last checked ${formatAgo(lastOk)}"
        ServerReachability.OFFLINE ->
            if (failKind == "device") "No internet on this device · last check ${formatAgo(lastTry)}"
            else "Server unreachable · last check ${formatAgo(lastTry)}"
        ServerReachability.UNKNOWN -> "Tap Check now to test the connection"
    }
    Box(
        Modifier
            .size(30.dp)
            .semantics { contentDescription = "$statusWord — $subLine" }
            .clickable { expanded = !expanded },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(dotColor))
        if (expanded) {
            // MIUIX rich tooltip: same surface idiom as MiuixCard (theme surface +
            // CardShape + soft shadow) so it stays consistent in light AND dark
            // mode instead of inverting. Fade + scale pop-in, floats below the
            // dot, auto-hides after 4 s, tap-outside dismisses. No Material widgets.
            val pop = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                pop.animateTo(1f, tween(200))
                delay(4_000)
                expanded = false
            }
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(0, with(LocalDensity.current) { 13.dp.roundToPx() }),
            ) {
                // A Popup window CLIPS anything drawn outside its content bounds —
                // the outer padding gives the shadow real room to render, so the
                // card floats above the page instead of blending into it.
                Box(Modifier.padding(14.dp)) {
                Column(
                    Modifier
                        .widthIn(max = 300.dp)
                        .graphicsLayer {
                            alpha = pop.value
                            val s = 0.92f + 0.08f * pop.value
                            scaleX = s
                            scaleY = s
                        }
                        .shadow(12.dp, CardShape, clip = false, ambientColor = extras.cardShadow, spotColor = extras.cardShadow.copy(alpha = 0.35f))
                        .clip(CardShape)
                        .background(colors.surface)
                        .border(1.dp, colors.onSurface.copy(alpha = 0.10f), CardShape)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            statusWord,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            subLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 2,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(12.dp))
                        // A real filled button — not plain text.
                        Box(
                            Modifier
                                .clip(StadiumShape)
                                .background(colors.primary)
                                .clickable {
                                    expanded = false
                                    onCheckNow()
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                "Check now",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onPrimary,
                            )
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun TrailingChevron(tint: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    MiuixIcon(MiuixIcons.Symbol.ChevronForward, null, Modifier.size(18.dp), tint = tint)
}

private fun openLink(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: Exception) {
        // no browser available
    }
}
