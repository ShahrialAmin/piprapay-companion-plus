package com.piprapay.companionplus.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.MainViewModel
import com.piprapay.companionplus.UiState
import com.piprapay.companionplus.ui.miuix.MiuixButton
import com.piprapay.companionplus.ui.miuix.MiuixIcon
import com.piprapay.companionplus.ui.miuix.MiuixTextField
import com.piprapay.companionplus.ui.miuix.MiuixTopBar
import com.piprapay.companionplus.ui.theme.InnerShape
import com.piprapay.companionplus.ui.theme.LocalMiuixExtras
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ArrowDown
import top.yukonga.miuix.kmp.icon.symbol.BankCard
import top.yukonga.miuix.kmp.icon.symbol.Contacts
import top.yukonga.miuix.kmp.icon.symbol.Error1
import top.yukonga.miuix.kmp.icon.symbol.Messages
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Profile
import top.yukonga.miuix.kmp.icon.symbol.Send
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val simTime = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)

/**
 * Test-payment composer — same pipeline as a real SMS (capture → queue → upload).
 * TrxID is randomized per visit so the server treats each attempt as new.
 */
@Composable
fun SimulateScreen(viewModel: MainViewModel, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalMiuixExtras.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val paired = state as? UiState.Paired ?: return
    // System back / gesture closes this screen instead of leaving the app.
    BackHandler { onClose() }
    val scope = rememberCoroutineScope()

    // The generated sample is a bKash message, so default to bKash when the
    // server whitelist has it (otherwise the test payment is rejected as Code 101).
    var sender by remember {
        mutableStateOf(paired.whitelist.firstOrNull { it.equals("bkash", ignoreCase = true) } ?: paired.whitelist.firstOrNull() ?: "bkash")
    }
    var senderMenu by remember { mutableStateOf(false) }
    var amount by remember { mutableStateOf("500.00") }
    var payer by remember { mutableStateOf("01712345678") }
    var result by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    val generatedTrx = remember { "SIM" + UUID.randomUUID().toString().take(8).uppercase() }
    val message = "You have received Tk $amount from $payer. " +
        "Fee Tk 0.00. Balance Tk 1,000.00. TrxID $generatedTrx at ${simTime.format(Date())}"

    Column(modifier.fillMaxSize().background(colors.background)) {
        MiuixTopBar(title = "Simulate", onBack = onClose)

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(6.dp))

            // Sender picker — borderless field inside a clickable box, anchored menu
            Box(Modifier.fillMaxWidth()) {
                Box(Modifier.fillMaxWidth().clickable { senderMenu = true }) {
                    MiuixTextField(
                        value = sender,
                        onValueChange = {},
                        placeholder = "Sender",
                        leadingIcon = MiuixIcons.Symbol.Contacts,
                        enabled = false,
                        trailing = {
                            MiuixIcon(
                                MiuixIcons.Symbol.ArrowDown,
                                null,
                                Modifier.size(18.dp),
                                tint = colors.onSurfaceVariant,
                            )
                        },
                    )
                }
                DropdownMenu(
                    expanded = senderMenu,
                    onDismissRequest = { senderMenu = false },
                    containerColor = colors.surface,
                ) {
                    paired.whitelist.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option, style = MaterialTheme.typography.bodyLarge) },
                            onClick = {
                                sender = option
                                senderMenu = false
                            },
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            MiuixTextField(
                value = amount,
                onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                placeholder = "Amount (৳)",
                leadingIcon = MiuixIcons.Symbol.BankCard,
            )
            Spacer(Modifier.height(10.dp))
            MiuixTextField(
                value = payer,
                onValueChange = { payer = it.filter { c -> c.isDigit() }.take(11) },
                placeholder = "Payer number",
                leadingIcon = MiuixIcons.Symbol.Profile,
            )

            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(InnerShape)
                    .background(colors.surfaceVariant)
                    .padding(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                MiuixIcon(
                    MiuixIcons.Symbol.Messages,
                    null,
                    Modifier.padding(top = 2.dp).size(16.dp),
                    tint = colors.onSurfaceVariant,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Preview", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    Spacer(Modifier.height(3.dp))
                    Text(message, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                }
            }

            Spacer(Modifier.height(16.dp))
            MiuixButton(
                text = "Send test payment",
                icon = MiuixIcons.Symbol.Send,
                loading = busy,
                loadingText = "Sending",
                onClick = {
                    busy = true
                    result = null
                    scope.launch {
                        result = viewModel.simulatePayment(sender, message)
                        busy = false
                    }
                },
                enabled = !busy && amount.isNotBlank() && payer.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            )

            AnimatedVisibility(
                visible = result != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                val text = result ?: return@AnimatedVisibility
                val ok = !text.startsWith("Failed")
                val tint = if (ok) extras.success else colors.error
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(InnerShape)
                        .background(tint.copy(alpha = 0.12f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MiuixIcon(
                        if (ok) MiuixIcons.Symbol.Ok else MiuixIcons.Symbol.Error1,
                        null,
                        Modifier.size(18.dp),
                        tint = tint,
                        filled = true,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(text, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = tint)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
