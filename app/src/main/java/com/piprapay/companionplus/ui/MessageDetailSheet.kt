package com.piprapay.companionplus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piprapay.companionplus.data.QueuedSms
import com.piprapay.companionplus.ui.components.PillButton
import com.piprapay.companionplus.ui.components.StatusPill
import com.piprapay.companionplus.ui.theme.PillGray
import com.piprapay.companionplus.ui.theme.SheetShape
import com.piprapay.companionplus.ui.theme.TextPrimary
import com.piprapay.companionplus.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val sheetTime = SimpleDateFormat("MMM d, yyyy · hh:mm a", Locale.getDefault())

/**
 * Message Details bottom sheet — reference layout:
 * drag handle, sender + Status pill, Message block, then icon rows for
 * Timestamp / Sim Slot / Sender, and a copy action.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageDetailSheet(
    sms: QueuedSms,
    statusWord: String,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = SheetShape,
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 10.dp, bottom = 14.dp)
                    .size(width = 44.dp, height = 5.dp)
                    .background(PillGray, RoundedCornerShape(50)),
            )
        },
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Message Details",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                StatusPill(status = statusWord)
            }
            Spacer(Modifier.height(14.dp))

            Text("Message", fontSize = 10.5.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            Text(
                sms.message,
                fontSize = 13.sp,
                color = TextPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PillGray, RoundedCornerShape(12.dp))
                    .padding(14.dp),
            )
            Spacer(Modifier.height(16.dp))

            DetailRow(label = "Timestamp", value = sheetTime.format(Date(sms.timestamp)))
            DetailRow(label = "Sim Slot", value = if (sms.simSlot.isBlank() || sms.simSlot == "0") "—" else "SIM ${sms.simSlot}")
            DetailRow(label = "Sender", value = sms.sender)
            sms.trxId?.let { DetailRow(label = "TrxID", value = it) }
            sms.payerNumber?.let { DetailRow(label = "From", value = it) }

            Spacer(Modifier.height(20.dp))
            PillButton(
                text = "Copy message",
                onClick = {
                    onCopy()
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextSecondary, modifier = Modifier.width(90.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, modifier = Modifier.weight(1f))
    }
}
