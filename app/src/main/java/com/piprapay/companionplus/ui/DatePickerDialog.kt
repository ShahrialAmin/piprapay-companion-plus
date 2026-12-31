package com.piprapay.companionplus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.piprapay.companionplus.ui.miuix.MiuixButton
import com.piprapay.companionplus.ui.miuix.MiuixButtonStyle
import com.piprapay.companionplus.ui.miuix.MiuixIconButton
import com.piprapay.companionplus.ui.theme.DialogShape
import com.piprapay.companionplus.ui.theme.LocalMiuixExtras
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val pickerMonthFormat = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
private val WEEKDAYS = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")

/** Custom calendar dialog (not the system picker) used by the Summary date range. */
@Composable
fun MiuixDatePickerDialog(
    title: String,
    initialDate: LocalDate,
    onPick: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalMiuixExtras.current
    var month by remember { mutableStateOf(YearMonth.from(initialDate)) }
    var selected by remember { mutableStateOf(initialDate) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(extras.sheetScrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(DialogShape)
                    .background(colors.surface)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(18.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                Spacer(Modifier.height(8.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    MiuixIconButton(
                        icon = MiuixIcons.Symbol.ChevronBackward,
                        contentDescription = "Previous month",
                        onClick = { month = month.minusMonths(1) },
                        style = MiuixButtonStyle.Text,
                        tint = colors.onSurface,
                        size = 36.dp,
                    )
                    Text(
                        month.format(pickerMonthFormat),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    MiuixIconButton(
                        icon = MiuixIcons.Symbol.ChevronForward,
                        contentDescription = "Next month",
                        onClick = { month = month.plusMonths(1) },
                        style = MiuixButtonStyle.Text,
                        tint = colors.onSurface,
                        size = 36.dp,
                    )
                }
                Spacer(Modifier.height(6.dp))

                Row(Modifier.fillMaxWidth()) {
                    WEEKDAYS.forEach { day ->
                        Text(
                            day,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))

                val leading = month.atDay(1).dayOfWeek.value - 1
                val daysInMonth = month.lengthOfMonth()
                val cells = (0 until 42).map { index ->
                    val day = index - leading + 1
                    if (day in 1..daysInMonth) month.atDay(day) else null
                }
                cells.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { date ->
                            Box(
                                modifier = Modifier.weight(1f).height(40.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (date != null) {
                                    val allowed = (minDate == null || !date.isBefore(minDate)) &&
                                        (maxDate == null || !date.isAfter(maxDate))
                                    val isSelected = date == selected
                                    val isToday = date == LocalDate.now()
                                    val bg = when {
                                        isSelected -> colors.primary
                                        isToday -> colors.primary.copy(alpha = 0.10f)
                                        else -> Color.Transparent
                                    }
                                    val fg = when {
                                        !allowed -> colors.onSurfaceVariant.copy(alpha = 0.35f)
                                        isSelected -> colors.onPrimary
                                        isToday -> colors.primary
                                        else -> colors.onSurface
                                    }
                                    Box(
                                        Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(bg)
                                            .clickable(enabled = allowed) { selected = date },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            date.dayOfMonth.toString(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                                            color = fg,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiuixButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        style = MiuixButtonStyle.Tonal,
                        modifier = Modifier.weight(1f),
                    )
                    MiuixButton(
                        text = "Select",
                        onClick = { onPick(selected) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
