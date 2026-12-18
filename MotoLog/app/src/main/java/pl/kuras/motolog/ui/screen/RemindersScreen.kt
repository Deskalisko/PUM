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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.logic.OdometerReminderEvaluator
import pl.kuras.motolog.domain.logic.RecurrenceSchedule
import pl.kuras.motolog.domain.model.ExpenseCategory
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.tutorialTarget
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons
import java.time.LocalDate

@Composable
fun RemindersScreen(
    vm: AppViewModel,
    onOpenExpense: (Long, ExpenseCategory) -> Unit
) {
    val reminders by vm.reminders.collectAsStateWithLifecycle()
    val entries by vm.allEntries.collectAsStateWithLifecycle()
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val sorted = reminders.sortedBy { it.date }
    val todayEpoch = LocalDate.now().toEpochDay()
    val odometerAlerts = remember(vehicles, entries) {
        vehicles.flatMap { veh ->
            val vehEntries = entries.filter { it.vehicleId == veh.id }
            OdometerReminderEvaluator.activeServiceAlerts(veh, vehEntries).map { veh to it }
        }.sortedBy { (_, alert) -> alert.remainingKm }
    }

    GlowSurface {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().tutorialTarget("target_reminders_content"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Spacer(Modifier.height(4.dp))
                Text(tr("Przypomnienia", "Reminders"), style = MaterialTheme.typography.headlineMedium)
                Text(
                    tr("Aktywne: ", "Active: ") + (reminders.size + odometerAlerts.size) +
                        tr(" · dotknij, aby edytować w wydatku", " · tap to edit in expense"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (reminders.isEmpty() && odometerAlerts.isEmpty()) {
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
                if (odometerAlerts.isNotEmpty()) {
                    item {
                        Text(
                            tr("Według przebiegu", "By mileage"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(odometerAlerts, key = { (_, alert) -> "odo-${alert.entry.id}-${alert.targetOdometer}" }) { (veh, alert) ->
                        val isDue = alert.remainingKm <= 0L
                        val isApproaching = alert.remainingKm in 1L..OdometerReminderEvaluator.ODOMETER_LEAD_KM
                        val pillContainer = when {
                            isDue -> MaterialTheme.colorScheme.errorContainer
                            isApproaching -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                        val pillContent = when {
                            isDue -> MaterialTheme.colorScheme.onErrorContainer
                            isApproaching -> MaterialTheme.colorScheme.onSecondaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        val pillText = if (isDue) {
                            tr("osiągnięto", "due")
                        } else {
                            tr("za ${DateUtils.formatKm(alert.remainingKm)}", "in ${DateUtils.formatKm(alert.remainingKm)}")
                        }
                        Card(
                            onClick = { onOpenExpense(alert.entry.id, ExpenseCategory.SERVICE) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(40.dp).background(pillContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painterResource(MotoIcons.Build),
                                        contentDescription = null,
                                        tint = pillContent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        alert.serviceName,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${veh.plate} · ${tr("cel", "target")} ${DateUtils.formatKm(alert.targetOdometer)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(color = pillContainer, shape = CircleShape) {
                                    Text(
                                        pillText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = pillContent,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (sorted.isNotEmpty()) {
                        item {
                            Text(
                                tr("Według daty", "By date"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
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
                                Text(reminder.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val isEn = LocalAppLanguage.current == AppLanguage.EN
                                val cycleLabel = entry?.let { RecurrenceSchedule.describe(it, english = isEn) }
                                Text(
                                    (entry?.expense?.name ?: tr("Wydarzenie", "Event")) +
                                        (entryVehicle?.let { " · " + it.plate } ?: "") +
                                        (cycleLabel?.let { " · " + it } ?: ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            val daysLeft = reminder.date - todayEpoch
                            val daysLabel = when {
                                daysLeft < 0L -> tr("po terminie", "overdue")
                                daysLeft == 0L -> tr("dziś", "today")
                                daysLeft == 1L -> tr("jutro", "tomorrow")
                                else -> tr("za $daysLeft dni", "in $daysLeft d")
                            }
                            val pillContainer = when {
                                daysLeft < 0L -> MaterialTheme.colorScheme.errorContainer
                                daysLeft <= 7L -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                            val pillText = when {
                                daysLeft < 0L -> MaterialTheme.colorScheme.onErrorContainer
                                daysLeft <= 7L -> MaterialTheme.colorScheme.onSecondaryContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(color = pillContainer, shape = CircleShape) {
                                    Text(
                                        daysLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                        color = pillText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    DateUtils.formatDate(reminder.date) + " · " + reminder.time,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
