package pl.kuras.motolog.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.ui.i18n.tr
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotoLogDateRangeDialog(
    initialFromEpochDay: Long?,
    initialToEpochDay: Long?,
    onDismiss: () -> Unit,
    onConfirm: (Long?, Long?) -> Unit
) {
    val pickerState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialFromEpochDay?.let(::epochDayToUtcMillis),
        initialSelectedEndDateMillis = initialToEpochDay?.let(::epochDayToUtcMillis)
    )
    val startEpoch = pickerState.selectedStartDateMillis?.let(::utcMillisToEpochDay)
    val endEpoch = pickerState.selectedEndDateMillis?.let(::utcMillisToEpochDay)
    val colors = DatePickerDefaults.colors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        headlineContentColor = MaterialTheme.colorScheme.onSurface,
        weekdayContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        subheadContentColor = MaterialTheme.colorScheme.onSurface,
        dayContentColor = MaterialTheme.colorScheme.onSurface,
        todayContentColor = MaterialTheme.colorScheme.primary,
        todayDateBorderColor = MaterialTheme.colorScheme.primary,
        selectedDayContainerColor = MaterialTheme.colorScheme.primary,
        selectedDayContentColor = MaterialTheme.colorScheme.onPrimary,
        dayInSelectionRangeContainerColor = MaterialTheme.colorScheme.primaryContainer,
        dayInSelectionRangeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        shape = MaterialTheme.shapes.extraLarge,
        colors = colors,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .widthIn(max = 460.dp),
        confirmButton = {
            Button(
                onClick = { onConfirm(startEpoch, endEpoch) },
                enabled = startEpoch != null && endEpoch != null
            ) {
                Text(tr("OK", "OK"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Anuluj", "Cancel"))
            }
        }
    ) {
        DateRangePicker(
            state = pickerState,
            showModeToggle = false,
            colors = colors,
            title = {
                Text(
                    text = tr("Wybierz zakres dat", "Select date range"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 4.dp)
                )
            },
            headline = {
                val startText = startEpoch?.let { DateUtils.formatDate(it) } ?: tr("Od", "Start")
                val endText = endEpoch?.let { DateUtils.formatDate(it) } ?: tr("Do", "End")
                Text(
                    text = "$startText – $endText",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(456.dp)
        )
    }
}

private fun epochDayToUtcMillis(epochDay: Long): Long =
    LocalDate.ofEpochDay(epochDay).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun utcMillisToEpochDay(millis: Long): Long =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
