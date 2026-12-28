package com.piprapay.companionplus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.data.AppLog
import com.piprapay.companionplus.ui.icons.Iconsax
import com.piprapay.companionplus.ui.theme.Green
import com.piprapay.companionplus.ui.theme.HairlineColor
import com.piprapay.companionplus.ui.theme.Ink
import com.piprapay.companionplus.ui.theme.InkMuted

/** Full-page log ledger. Newest first, hairline rows, copy/clear text actions. */
@Composable
fun LoggerScreen(onClose: () -> Unit, modifier: Modifier = Modifier) {
    val entries by AppLog.entries.collectAsStateWithLifecycle()
    var copied by remember { mutableStateOf(false) }

    Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            // Header with back + copy/clear text actions
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(Iconsax.ArrowBack, contentDescription = "Back", tint = Ink)
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    "Logger",
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    if (copied) "Copied" else "Copy",
                    style = MaterialTheme.typography.labelLarge,
                    color = Green,
                    modifier = Modifier
                        .clickable {
                            if (AppLog.copyToClipboard()) copied = true
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                )
                Text(
                    "Clear",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkMuted,
                    modifier = Modifier
                        .clickable { AppLog.clear() }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                )
            }
            HorizontalDivider(color = HairlineColor)

            Text(
                "${entries.size} entries · newest first",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )

            if (entries.isEmpty()) {
                Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.padding(top = 48.dp))
                    Text("No events yet.", style = MaterialTheme.typography.titleMedium, color = Ink)
                    Text(
                        "Pairing, capture, upload and service events appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                    )
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(entries) { entry ->
                        val color = when (entry.level) {
                            AppLog.LEVEL_OK -> Green
                            AppLog.LEVEL_ERROR -> MaterialTheme.colorScheme.error
                            else -> InkMuted
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text(
                                AppLog.formatTime(entry),
                                fontSize = 10.5.sp,
                                color = color,
                                modifier = Modifier.width(78.dp),
                            )
                            Text(
                                "${entry.tag} · ${entry.message}",
                                fontSize = 12.sp,
                                color = Ink,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        HorizontalDivider(
                            color = HairlineColor.copy(alpha = 0.5f),
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                }
            }
        }
    }
}
