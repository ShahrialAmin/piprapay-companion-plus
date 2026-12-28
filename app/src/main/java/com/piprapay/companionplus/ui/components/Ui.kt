package com.piprapay.companionplus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piprapay.companionplus.ui.theme.FailRed
import com.piprapay.companionplus.ui.theme.GreenBright
import com.piprapay.companionplus.ui.theme.Green
import com.piprapay.companionplus.ui.theme.HairlineColor
import com.piprapay.companionplus.ui.theme.Ink
import com.piprapay.companionplus.ui.theme.InkMuted

/**
 * Shared passbook primitives. One visual grammar everywhere:
 * status dots (not pills), hairline ledger dividers, mint surfaces.
 */

/** 8dp status dot — synced green, failed red, pending hollow. */
@Composable
fun StatusDot(synced: Boolean, failed: Boolean, modifier: Modifier = Modifier) {
    val color = when {
        synced -> GreenBright
        failed -> FailRed
        else -> HairlineColor
    }
    Box(
        modifier
            .size(8.dp)
            .background(color, CircleShape)
    )
}

/** Section title with optional trailing action slot. */
@Composable
fun SectionHeader(title: String, trailing: @Composable (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

/** Ledger divider inset to align with row text. */
@Composable
fun LedgerDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        color = HairlineColor,
        thickness = 1.dp,
        modifier = modifier.padding(start = 20.dp, end = 20.dp),
    )
}

/** Mint rounded surface for grouped blocks (settings groups, summary, forms). */
@Composable
fun MintCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(18.dp))
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

/** Right-aligned tabular money amount — the passbook signature element. */
@Composable
fun MoneyAmount(amount: String?, modifier: Modifier = Modifier, large: Boolean = false) {
    Text(
        text = amount?.let { "৳$it" } ?: "—",
        style = if (large) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Ink,
        modifier = modifier,
    )
}

/** Tiny square label for metadata (SIM, TrxID) — mono-ish caption. */
@Composable
fun MetaLabel(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, fontSize = 10.5.sp, color = InkMuted, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 13.sp, color = Ink, fontWeight = FontWeight.SemiBold)
    }
}
