package pl.kuras.motolog.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons
import java.util.Calendar

@Composable
fun DateField(
    label: String,
    epochDay: Long?,
    onChange: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    TextField(
        value = epochDay?.let { DateUtils.formatDate(it) } ?: "",
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        shape = MaterialTheme.shapes.medium,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        trailingIcon = {
            IconButton(onClick = {
                val calendar = Calendar.getInstance()
                if (epochDay != null) {
                    val date = DateUtils.toLocalDate(epochDay)
                    calendar.set(date.year, date.monthValue - 1, date.dayOfMonth)
                }
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        onChange(java.time.LocalDate.of(year, month + 1, day).toEpochDay())
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            }) {
                Icon(painterResource(MotoIcons.DateRange), contentDescription = tr("Wybierz datę", "Pick date"))
            }
        },
        modifier = modifier.fillMaxWidth()
    )
}
