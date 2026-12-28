package com.piprapay.companionplus.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piprapay.companionplus.UiState
import com.piprapay.companionplus.ui.theme.Green
import com.piprapay.companionplus.ui.theme.Ink
import com.piprapay.companionplus.ui.theme.InkMuted
import com.piprapay.companionplus.ui.theme.MintSurfaceDeep

/**
 * Sender ledger: one row per whitelisted sender with an inline switch.
 * Quiet text header with a refresh action — no card chrome, no avatars.
 */
@Composable
fun SendersTab(
    paired: UiState.Paired,
    onToggle: (String, Boolean) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = paired.enabledSenders ?: paired.whitelist.toSet()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Senders", style = MaterialTheme.typography.headlineSmall, color = Ink)
                Spacer(Modifier.height(2.dp))
                Text(
                    "Only enabled senders are captured and synced.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
            }
            Text(
                "Refresh",
                style = MaterialTheme.typography.labelLarge,
                color = Green,
                modifier = Modifier.clickable { onRefresh() },
            )
        }

        // Inline count line instead of card chrome
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "${enabled.size} of ${paired.whitelist.size} active",
                fontSize = 12.sp,
                color = InkMuted,
                modifier = Modifier.weight(1f),
            )
        }

        paired.whitelist.forEach { sender ->
            val isOn = sender in enabled
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(sender, !isOn) }
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Sender status dot — active = green, off = hollow
                Box(
                    Modifier
                        .size(8.dp)
                        .background(
                            if (isOn) Green else MintSurfaceDeep,
                            CircleShape,
                        )
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    sender,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isOn) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isOn) Ink else InkMuted,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = isOn,
                    onCheckedChange = { onToggle(sender, it) },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = Green,
                        checkedThumbColor = androidx.compose.ui.graphics.Color.White,
                        uncheckedTrackColor = MintSurfaceDeep,
                        uncheckedThumbColor = androidx.compose.ui.graphics.Color.White,
                    ),
                )
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}
