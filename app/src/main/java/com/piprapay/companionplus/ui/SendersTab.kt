package com.piprapay.companionplus.ui

import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.piprapay.companionplus.ui.icons.Iconsax
import com.piprapay.companionplus.ui.theme.Charcoal
import com.piprapay.companionplus.ui.theme.Indigo
import com.piprapay.companionplus.ui.theme.Slate
import com.piprapay.companionplus.ui.theme.StadiumShape
import com.piprapay.companionplus.ui.theme.SurfaceSoft
import com.piprapay.companionplus.ui.theme.SwitchOff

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
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Sender IDs", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Charcoal)
                Spacer(Modifier.height(2.dp))
                Text(
                    "Pulled from the server. Only enabled senders are captured.",
                    fontSize = 12.sp,
                    color = Slate,
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(Iconsax.RefreshLeft, contentDescription = "Refresh senders from server", tint = Charcoal)
            }
        }
        Spacer(Modifier.height(16.dp))

        // Cards list: soft tonal rows, 12dp gap, indigo switches
        paired.whitelist.forEach { sender ->
            val isOn = sender in enabled
            androidx.compose.material3.Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                shape = RoundedCornerShape(16.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = SurfaceSoft),
                elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    ) {
                        Text(
                            sender.take(1).uppercase(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        sender,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Charcoal,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = isOn,
                        onCheckedChange = { onToggle(sender, it) },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = Indigo,
                            checkedThumbColor = androidx.compose.ui.graphics.Color.White,
                            uncheckedTrackColor = SwitchOff,
                            uncheckedThumbColor = androidx.compose.ui.graphics.Color.White,
                        ),
                    )
                }
            }
        }
    }
}
