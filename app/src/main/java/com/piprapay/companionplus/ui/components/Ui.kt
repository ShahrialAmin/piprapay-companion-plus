package com.piprapay.companionplus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.piprapay.companionplus.ui.theme.BgApp
import com.piprapay.companionplus.ui.theme.ErrorRed
import com.piprapay.companionplus.ui.theme.PillGray
import com.piprapay.companionplus.ui.theme.Primary
import com.piprapay.companionplus.ui.theme.Success
import com.piprapay.companionplus.ui.theme.TextPrimary
import com.piprapay.companionplus.ui.theme.TextSecondary
import com.piprapay.companionplus.ui.theme.UsedBlue

/**
 * PipraPay reference components: white grouped cards, solid pill status badges,
 * raised filter pills, purple pill buttons. One grammar on every screen.
 */

/** White grouped card — 14dp radius, subtle shadow, 16dp inner padding. */
@Composable
fun RefCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

/** Soft-tinted card (kept for screens not yet migrated to the reference design). */
@Composable
fun MintCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

/** Solid pill status badge — STORED green, USED purple, PENDING gray, FAILED red. */
@Composable
fun StatusPill(status: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status.uppercase()) {
        "STORED", "SYNCED" -> Success to Color.White
        "USED" -> UsedBlue to Color.White
        "FAILED", "ERROR" -> ErrorRed to Color.White
        else -> PillGray to TextSecondary   // PENDING / QUEUE
    }
    Text(
        status.uppercase(),
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = fg,
        modifier = modifier
            .background(bg, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

/**
 * Status filter row — white card container, selected segment raised
 * (primary fill, white text). Reference: "Pending Stored Used Error".
 */
@Composable
fun StatusFilterRow(
    filters: List<Pair<String, Int>>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(Modifier.padding(6.dp)) {
            filters.forEach { (key, count) ->
                val active = selected == key
                Text(
                    if (count > 0 || key != selected) "$key $count" else key,
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (active) Color.White else TextSecondary,
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (active) Primary else Color.Transparent,
                            RoundedCornerShape(10.dp),
                        )
                        .padding(vertical = 8.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

/** Purple filled pill button — primary action. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: @Composable (() -> Unit)? = null,
) {
    androidx.compose.material3.Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = Primary,
            contentColor = Color.White,
        ),
        modifier = modifier,
    ) {
        icon?.invoke()
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

/** White top bar with logo slot and soft shadow — main screens. */
@Composable
fun RefTopBar(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .shadow(4.dp)
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) { content() }
    }
}

/** Centered empty state: outline icon + one short line. */
@Composable
fun EmptyState(icon: @Composable () -> Unit, line: String) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
    ) {
        icon()
        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 10.dp))
        Text(
            line,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary,
        )
    }
}
