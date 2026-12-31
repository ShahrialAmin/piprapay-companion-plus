package com.piprapay.companionplus.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piprapay.companionplus.PairUi
import com.piprapay.companionplus.ui.miuix.BrandBackdrop
import com.piprapay.companionplus.ui.miuix.BrandMark
import com.piprapay.companionplus.ui.miuix.MiuixButton
import com.piprapay.companionplus.ui.miuix.MiuixButtonStyle
import com.piprapay.companionplus.ui.miuix.MiuixIcon
import com.piprapay.companionplus.ui.miuix.MiuixIconButton
import com.piprapay.companionplus.ui.miuix.MiuixTextField
import com.piprapay.companionplus.ui.scanner.ScannerScreen
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Error1
import top.yukonga.miuix.kmp.icon.symbol.Hide
import top.yukonga.miuix.kmp.icon.symbol.Key
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.QrCode
import top.yukonga.miuix.kmp.icon.symbol.Show

/**
 * Pair screen — MIUIX onboarding: brand mark, title, borderless fields,
 * a filled Pair button with an in-button loader ("Pairing..."), an OR divider
 * and the Scan QR action.
 */
@Composable
fun PairScreen(pairUi: PairUi, onPair: (String, String) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    var url by rememberSaveable { mutableStateOf("") }
    var otp by rememberSaveable { mutableStateOf("") }
    var otpVisible by rememberSaveable { mutableStateOf(false) }
    var scanning by rememberSaveable { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    if (scanning) {
        BackHandler { scanning = false }
    }

    AnimatedContent(
        targetState = scanning,
        modifier = modifier.fillMaxSize(),
        transitionSpec = {
            if (targetState) {
                (slideInHorizontally(tween(300)) { it } + fadeIn(tween(200))) togetherWith
                    fadeOut(tween(150))
            } else {
                fadeIn(tween(220)) togetherWith
                    (slideOutHorizontally(tween(250)) { it } + fadeOut(tween(180)))
            }
        },
        label = "pairScan",
    ) { isScanning ->
        if (isScanning) {
            ScannerScreen(
                onDecoded = { text ->
                    val parts = text.split("----", limit = 2).map { it.trim() }
                    if (parts.size == 2) {
                        url = parts[0]
                        otp = parts[1]
                    } else {
                        otp = text
                    }
                    scanning = false
                },
                onClose = { scanning = false },
            )
        } else {
            Box(Modifier.fillMaxSize().background(colors.background)) {
                BrandBackdrop()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(64.dp))
                    BrandMark(size = 78.dp)

                    Spacer(Modifier.height(20.dp))
                    Text(
                        "PipraPay Companion+",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onBackground,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Connect to your server",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )

                    Spacer(Modifier.height(28.dp))
                    MiuixTextField(
                        value = url,
                        onValueChange = { url = it },
                        placeholder = "Server URL",
                        leadingIcon = MiuixIcons.Symbol.Link,
                        enabled = !pairUi.busy,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next, keyboardType = KeyboardType.Uri),
                    )
                    Spacer(Modifier.height(10.dp))
                    MiuixTextField(
                        value = otp,
                        onValueChange = { otp = it },
                        placeholder = "One-time password",
                        leadingIcon = MiuixIcons.Symbol.Key,
                        enabled = !pairUi.busy,
                        visualTransformation = if (otpVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = KeyboardType.Password),
                        trailing = {
                            MiuixIconButton(
                                icon = if (otpVisible) MiuixIcons.Symbol.Hide else MiuixIcons.Symbol.Show,
                                contentDescription = if (otpVisible) "Hide password" else "Show password",
                                style = MiuixButtonStyle.Text,
                                tint = colors.onSurfaceVariant,
                                size = 32.dp,
                                onClick = { otpVisible = !otpVisible },
                            )
                        },
                    )

                    AnimatedVisibility(
                        visible = pairUi.error != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.errorContainer)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MiuixIcon(
                                MiuixIcons.Symbol.Error1,
                                null,
                                Modifier.size(18.dp),
                                tint = colors.error,
                                filled = true,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                pairUi.error.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onErrorContainer,
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    MiuixButton(
                        text = "Pair device",
                        icon = MiuixIcons.Symbol.Link,
                        loading = pairUi.busy,
                        loadingText = "Pairing",
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPair(url, otp)
                        },
                        enabled = url.isNotBlank() && otp.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    // OR divider
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HorizontalDivider(Modifier.weight(1f), thickness = 1.dp, color = colors.outline)
                        Text(
                            "OR",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                        HorizontalDivider(Modifier.weight(1f), thickness = 1.dp, color = colors.outline)
                    }

                    MiuixButton(
                        text = "Scan QR",
                        icon = MiuixIcons.Symbol.QrCode,
                        style = MiuixButtonStyle.Tonal,
                        onClick = { scanning = true },
                        enabled = !pairUi.busy,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(28.dp))
                }
            }
        }
    }
}
