package com.piprapay.companionplus.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piprapay.companionplus.data.AppLog

/** Full-page in-app logger (opened from Settings → Advanced options). */
@Composable
fun LoggerScreen(onClose: () -> Unit, modifier: Modifier = Modifier) {
    val entries by AppLog.entries.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Logger") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    val clipboardDone = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                    TextButton(onClick = {
                        if (AppLog.copyToClipboard()) clipboardDone.value = true
                    }) { Text(if (clipboardDone.value) "Copied" else "Copy") }
                    TextButton(onClick = { AppLog.clear() }) { Text("Clear") }
                },
            )
        },
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                Text(
                    "${entries.size} entries · newest first · tap Clear to reset",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (entries.isEmpty()) {
                Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.padding(top = 48.dp))
                    Text("No events yet.", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Pairing, capture, upload, service and app-start events appear here in real time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(entries) { entry ->
                        val color = when (entry.level) {
                            AppLog.LEVEL_OK -> MaterialTheme.colorScheme.primary
                            AppLog.LEVEL_ERROR -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text(
                                AppLog.formatTime(entry),
                                style = MaterialTheme.typography.labelSmall,
                                color = color,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "${entry.tag}: ${entry.message}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}
