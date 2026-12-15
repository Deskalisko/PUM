package pl.kuras.motolog.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.logic.RecurrenceSchedule
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons

@Composable
fun RemindersScreen(
    vm: AppViewModel,
    onOpenExpense: (Long, ExpenseCategory) -> Unit
) {
    val reminders by vm.reminders.collectAsStateWithLifecycle()
    val entries by vm.allEntries.collectAsStateWithLifecycle()
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val sorted = reminders.sortedBy { it.date }

    GlowSurface {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Spacer(Modifier.height(4.dp))
                Text(tr("Przypomnienia", "Reminders"), style = MaterialTheme.typography.headlineMedium)
                Text(
                    tr("Aktywne: ", "Active: ") + reminders.size,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Row(
                        Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painterResource(MotoIcons.Info),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            tr(
                                "Godzinę i treść zmienisz w wydatku. Dotknij przypomnienia, aby otworzyć powiązany wydatek.",
                                "You can edit the time and title in the expense. Tap a reminder to open the linked expense."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (reminders.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                        Column(Modifier.padding(20.dp)) {
                            Text(tr("Brak przypomnień", "No reminders"), style = MaterialTheme.typography.titleMedium)
                            Text(
                                tr(
                                    "Dodaj wydatek z przypomnieniem, aby dostać powiadomienie przed terminem.",
                                    "Add an expense with a reminder to get notified before the due date."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(sorted, key = { it.id }) { reminder ->
                    val entry = entries.firstOrNull { it.id == reminder.entryId }
                    val category = entry?.expense?.category
                    val entryVehicle = vehicles.firstOrNull { it.id == entry?.vehicleId }
                    Card(
                        onClick = {
                            if (entry != null && category != null) onOpenExpense(entry.id, category)
                        },
                        enabled = entry != null && category != null,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painterResource(MotoIcons.Notifications),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(reminder.name, style = MaterialTheme.typography.titleSmall)
                                val isEn = LocalAppLanguage.current == AppLanguage.EN
                                val cycleLabel = entry?.let { RecurrenceSchedule.describe(it, english = isEn) }
                                Text(
                                    (entry?.expense?.name ?: tr("Wydarzenie", "Event")) +
                                        (entryVehicle?.let { " · " + it.plate } ?: "") +
                                        (cycleLabel?.let { " · " + it } ?: "") +
                                        tr(" · dotknij, aby edytować w wydatku", " · tap to edit in expense"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(DateUtils.formatDate(reminder.date), style = MaterialTheme.typography.labelLarge)
                                Text(
                                    reminder.time,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                painterResource(MotoIcons.KeyboardArrowRight),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}
