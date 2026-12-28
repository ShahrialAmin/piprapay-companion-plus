package com.piprapay.companionplus.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.UiState
import com.piprapay.companionplus.sync.SyncService
import com.piprapay.companionplus.ui.icons.Iconsax
import com.piprapay.companionplus.ui.theme.Green
import com.piprapay.companionplus.ui.theme.HairlineColor
import com.piprapay.companionplus.ui.theme.Ink
import com.piprapay.companionplus.ui.theme.InkMuted

@Composable
fun MainTabs(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val paired = state as? UiState.Paired ?: return

    var granted by remember { mutableStateOf(hasCorePermissions(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted = hasCorePermissions(context) }

    LaunchedEffect(paired.serverUrl) {
        if (!granted) permissionLauncher.launch(requiredPermissions())
    }
    LaunchedEffect(granted, paired.captureEnabled) {
        if (granted && paired.captureEnabled) {
            SyncService.start(context)
        } else if (!paired.captureEnabled) {
            SyncService.stop(context)
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }

    data class NavItem(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
    val nav = listOf(
        NavItem("Payments", Iconsax.MessageNotif),
        NavItem("Senders", Iconsax.ProfileCircle),
        NavItem("Totals", Iconsax.CardTick),
        NavItem("Settings", Iconsax.Setting2),
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                HorizontalDivider(color = HairlineColor, thickness = 1.dp)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    nav.forEachIndexed { index, item ->
                        val active = selectedTab == index
                        val scale by animateFloatAsState(
                            targetValue = if (active) 1.08f else 1f,
                            animationSpec = tween(160),
                            label = "navscale",
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) { selectedTab = index },
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (active) Green else InkMuted,
                                modifier = Modifier
                                    .size(22.dp)
                                    .scale(scale),
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                item.label,
                                fontSize = 10.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) Green else InkMuted,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Crossfade(
            targetState = selectedTab,
            animationSpec = tween(200),
            label = "tabcontent",
        ) { tab ->
            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                when (tab) {
                    0 -> MessagesTab(
                        viewModel = viewModel,
                        adminName = paired.adminName,
                        permissionGranted = granted,
                        onRequestPermissions = { permissionLauncher.launch(requiredPermissions()) },
                    )
                    1 -> SendersTab(
                        paired = paired,
                        onToggle = viewModel::toggleSender,
                        onRefresh = viewModel::refreshSenders,
                    )
                    2 -> TotalsTab(viewModel)
                    else -> SettingsTab(
                        paired = paired,
                        viewModel = viewModel,
                        onUnpair = viewModel::unpair,
                        onCaptureToggle = viewModel::setSyncEnabled,
                        onThemeChange = viewModel::setThemeMode,
                        currentTheme = viewModel.themeMode.collectAsStateWithLifecycle().value,
                    )
                }
            }
        }
    }
}

private fun requiredPermissions(): Array<String> = buildList {
    add(Manifest.permission.RECEIVE_SMS)
    add(Manifest.permission.READ_SMS)
    if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
}.toTypedArray()

private fun hasCorePermissions(context: Context): Boolean =
    requiredPermissions().all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }
