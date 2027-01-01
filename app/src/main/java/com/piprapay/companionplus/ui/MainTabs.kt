package com.piprapay.companionplus.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.UiState
import com.piprapay.companionplus.sync.SyncService
import com.piprapay.companionplus.ui.miuix.MiuixNavItem
import com.piprapay.companionplus.ui.miuix.MiuixNavigationBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Contacts
import top.yukonga.miuix.kmp.icon.symbol.Messages
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Wallet

@Composable
fun MainTabs(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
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

    // Probe the server the moment the app comes back to the foreground, so the
    // status dot reflects reality immediately instead of up to 5 minutes later.
    LifecycleResumeEffect(Unit) {
        viewModel.probeServerNow()
        onPauseOrDispose { }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val nav = listOf(
        MiuixNavItem("Home", MiuixIcons.Symbol.Messages),
        MiuixNavItem("Senders", MiuixIcons.Symbol.Contacts),
        MiuixNavItem("Summary", MiuixIcons.Symbol.Wallet),
        MiuixNavItem("Settings", MiuixIcons.Symbol.Settings),
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            MiuixNavigationBar(
                items = nav,
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
            )
        },
    ) { _ ->
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (slideInHorizontally(tween(280)) { full -> full / 5 * direction } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(220)) { full -> -full / 5 * direction } + fadeOut(tween(160)))
            },
            label = "tabContent",
        ) { tab ->
            Box(Modifier.fillMaxSize()) {
                when (tab) {
                    0 -> HomeTab(
                        viewModel = viewModel,
                        adminName = paired.adminName,
                        permissionGranted = granted,
                        onRequestPermissions = { permissionLauncher.launch(requiredPermissions()) },
                    )
                    1 -> SendersTab(
                        paired = paired,
                        sendersUi = viewModel.sendersUi.collectAsStateWithLifecycle().value,
                        onToggle = viewModel::toggleSender,
                        onRefresh = viewModel::refreshSenders,
                        onErrorConsumed = viewModel::clearSendersError,
                    )
                    2 -> SummaryTab(viewModel)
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
