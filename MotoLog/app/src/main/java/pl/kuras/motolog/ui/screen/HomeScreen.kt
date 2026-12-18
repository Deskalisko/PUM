package pl.kuras.motolog.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.domain.logic.ConsumptionCalculator
import pl.kuras.motolog.domain.logic.FuelLevelEstimator
import pl.kuras.motolog.domain.logic.OdometerReminderEvaluator
import pl.kuras.motolog.domain.logic.UpcomingHomeReminder
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.Vehicle
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.EntryRow
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.VehicleSelector
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.components.tutorialTarget
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.appLocale
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons
import java.time.LocalDate
import java.time.Month
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: AppViewModel,
    onOpenHistory: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenCalculator: () -> Unit,
    onAddVehicle: () -> Unit,
    onEditVehicle: (Long) -> Unit = {},
    onOpenTutorial: () -> Unit,
    onEditEntry: (Entry) -> Unit,
    onAdd: () -> Unit,
    onDeleteEntry: (Long) -> Unit = {}
) {
    val vehicle by vm.activeVehicle.collectAsStateWithLifecycle()
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val entries by vm.entries.collectAsStateWithLifecycle()
    val consumptionMap = remember(entries) { ConsumptionCalculator.consumptionByEntry(entries) }
    var showVehicles by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val isExpanded = LocalWindowWidthClass.current == WindowWidthClass.Expanded
    val isEn = LocalAppLanguage.current == AppLanguage.EN
    val locale = appLocale()
    val todayEpoch = LocalDate.now().toEpochDay()
    val nextReminder = remember(vehicle, entries, todayEpoch) {
        vehicle?.let { OdometerReminderEvaluator.findNextHomeReminder(it, entries, todayEpoch) }
    }

    GlowSurface {
        if (isExpanded && vehicle != null) {
            val v = vehicle!!
            val currentMonth = DateUtils.currentMonthKey()
            val monthCost = entries.filter { DateUtils.monthKey(it.date) == currentMonth }.sumOf { it.cost }
            val maxOdometer = entries.mapNotNull { it.odometer }.maxOrNull() ?: v.initialOdometer
            val monthName = monthLocative(LocalDate.now().month, isEn).uppercase()

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(0.45f).fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        VehicleSelector(
                            vehicles = vehicles,
                            active = v,
                            odometerFor = { veh ->
                                if (veh.id == v.id) entries.mapNotNull { it.odometer }.maxOrNull() else null
                            },
                            onSelect = { vm.selectVehicle(it) },
                            onAddVehicle = onAddVehicle,
                            onEditVehicle = onEditVehicle
                        )
                    }
                    item {
                        HomeHeroRangeCard(v, entries, todayEpoch, onOpenCalculator, isEn, locale)
                    }
                    item {
                        HomeMetricsBlock(
                            monthLabel = tr("Wydatki w ", "Spend in ") + monthName.lowercase(),
                            monthCost = DateUtils.formatMoney(monthCost),
                            odometerText = DateUtils.formatKm(maxOdometer),
                            nextReminder = nextReminder,
                            todayEpoch = todayEpoch,
                            onOpenAnalytics = onOpenAnalytics,
                            onEditReminderEntry = { entry -> onEditEntry(entry) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(0.55f).fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(tr("Ostatnie wpisy", "Recent entries"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            TextButton(onClick = onOpenHistory) { Text(tr("Wszystkie", "Show all")) }
                        }
                    }
                    if (entries.isEmpty()) {
                        item {
                            Text(
                                tr("Brak wpisów. Dodaj pierwsze tankowanie lub wydatek.", "No entries yet. Add your first refueling or expense."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        items(entries.take(10), key = { it.id }) { entry ->
                            EntryRow(
                                entry = entry,
                                sourceLabel = sourceLabelFor(entry, vehicle),
                                onClick = { onEditEntry(entry) },
                                consumption = consumptionMap[entry.id]?.consumption,
                                unit = sourceUnitFor(entry, vehicle),
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (vehicle == null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(20.dp)) {
                                Text(tr("Brak pojazdów", "No vehicles"), style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(tr("Dodaj pierwszy pojazd, aby zacząć.", "Add your first vehicle to get started."), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = onAddVehicle) {
                                        Icon(painterResource(MotoIcons.Add), contentDescription = null)
                                        Text(tr("Dodaj pojazd", "Add vehicle"))
                                    }
                                    TextButton(onClick = onOpenTutorial) { Text(tr("Zobacz instruktora", "Open guide")) }
                                }
                            }
                        }
                    }
                } else {
                    val v = vehicle!!
                    val currentMonth = DateUtils.currentMonthKey()
                    val monthCost = entries.filter { DateUtils.monthKey(it.date) == currentMonth }.sumOf { it.cost }
                    val maxOdometer = entries.mapNotNull { it.odometer }.maxOrNull() ?: v.initialOdometer
                    val monthName = monthLocative(LocalDate.now().month, isEn)

                    item {
                        AnimatedVisibility(entered, enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 8 }) {
                            VehicleSelector(
                                vehicles = vehicles,
                                active = v,
                                odometerFor = { veh ->
                                    if (veh.id == v.id) entries.mapNotNull { it.odometer }.maxOrNull() else null
                                },
                                onSelect = { vm.selectVehicle(it) },
                                onAddVehicle = onAddVehicle,
                                onEditVehicle = onEditVehicle
                            )
                        }
                    }
                    item {
                        AnimatedVisibility(entered, enter = fadeIn(tween(340, delayMillis = 50)) + slideInVertically(tween(340, delayMillis = 50)) { it / 8 }) {
                            HomeHeroRangeCard(v, entries, todayEpoch, onOpenCalculator, isEn, locale)
                        }
                    }
                    item {
                        AnimatedVisibility(entered, enter = fadeIn(tween(340, delayMillis = 110)) + slideInVertically(tween(340, delayMillis = 110)) { it / 8 }) {
                            HomeMetricsBlock(
                                monthLabel = tr("Wydatki w ", "Spend in ") + monthName,
                                monthCost = DateUtils.formatMoney(monthCost),
                                odometerText = DateUtils.formatKm(maxOdometer),
                                nextReminder = nextReminder,
                                todayEpoch = todayEpoch,
                                onOpenAnalytics = onOpenAnalytics,
                                onEditReminderEntry = { entry -> onEditEntry(entry) }
                            )
                        }
                    }
                    item {
                        AnimatedVisibility(entered, enter = fadeIn(tween(320, delayMillis = 160)) + slideInVertically(tween(320, delayMillis = 160)) { it / 8 }) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(tr("Ostatnie wpisy", "Recent entries"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                TextButton(onClick = onOpenHistory) { Text(tr("Wszystkie", "Show all")) }
                            }
                        }
                    }
                    if (entries.isEmpty()) {
                        item {
                            Text(
                                tr("Brak wpisów. Dodaj pierwsze tankowanie lub wydatek.", "No entries yet. Add your first refueling or expense."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    } else {
                        items(entries.take(5), key = { it.id }) { entry ->
                            EntryRow(
                                entry = entry,
                                sourceLabel = sourceLabelFor(entry, vehicle),
                                onClick = { onEditEntry(entry) },
                                consumption = consumptionMap[entry.id]?.consumption,
                                unit = sourceUnitFor(entry, vehicle),
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        }
    }

    if (showVehicles) {
        ModalBottomSheet(onDismissRequest = { showVehicles = false }, sheetState = sheetState) {
            Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
                Text(tr("Wybierz pojazd", "Select vehicle"), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                vehicles.forEach { v ->
                    val active = v.id == vehicle?.id
                    Card(
                        onClick = { vm.selectVehicle(v.id); showVehicles = false },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(v.displayName, style = MaterialTheme.typography.titleMedium)
                                Text(v.plate + " · " + v.sources.joinToString(" + ") { it.kind.label(isEn) }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (active) Text(tr("aktywny", "active"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { showVehicles = false; onAddVehicle() }) {
                    Icon(painterResource(MotoIcons.Add), contentDescription = null)
                    Text(tr("Dodaj pojazd", "Add vehicle"))
                }
            }
        }
    }
}

@Composable
internal fun HomeHeroRangeCard(
    vehicle: Vehicle,
    entries: List<Entry>,
    todayEpoch: Long,
    onOpenCalculator: () -> Unit,
    isEn: Boolean,
    locale: Locale
) {
    val estimate = remember(vehicle.id, entries, todayEpoch) {
        FuelLevelEstimator.estimate(vehicle, entries, todayEpoch)
    }
    val range = estimate.totalRangeKm
    val hasRange = estimate.perSource.isNotEmpty()
    val animatedRange by animateIntAsState(range.toInt(), tween(700, easing = FastOutSlowInEasing), label = "range")
    val animatedGauge by animateFloatAsState(estimate.gauge.coerceIn(0f, 1f), tween(700, easing = FastOutSlowInEasing), label = "gauge")

    Card(
        onClick = onOpenCalculator,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = MaterialTheme.shapes.extraLarge,
        modifier = Modifier.fillMaxWidth().tutorialTarget("target_home_range")
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        tr("PRZEWIDYWANY ZASIĘG", "ESTIMATED RANGE"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            if (hasRange) animatedRange.toString() else "—",
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (hasRange) {
                            Text(
                                "km",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                    }
                }

                if (hasRange) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
                        CircularProgressIndicator(
                            progress = { animatedGauge },
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.16f),
                            strokeWidth = 6.dp,
                            strokeCap = StrokeCap.Round
                        )
                        Text(
                            "${(animatedGauge * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (estimate.perSource.isNotEmpty()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    estimate.perSource.forEach { src ->
                        Surface(
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.08f),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    src.kind.label(isEn),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    String.format(locale, "%.0f km", src.rangeKm),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun HomeMetricsBlock(
    monthLabel: String,
    monthCost: String,
    odometerText: String,
    nextReminder: UpcomingHomeReminder?,
    todayEpoch: Long,
    onOpenAnalytics: () -> Unit,
    onEditReminderEntry: (Entry) -> Unit
) {
    Column(
        modifier = Modifier.tutorialTarget("target_home_metrics"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Card(
                onClick = onOpenAnalytics,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        monthLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        monthCost,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Surface(
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        tr("Aktualny przebieg", "Current odometer"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        odometerText,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (nextReminder != null) {
            val titleText: String
            val subtitleText: String
            val badgeText: String
            val targetEntry: Entry
            val isDue: Boolean
            when (nextReminder) {
                is UpcomingHomeReminder.Timed -> {
                    val reminder = nextReminder.reminder
                    targetEntry = nextReminder.entry
                    val daysLeft = reminder.date - todayEpoch
                    isDue = daysLeft <= 0L
                    titleText = reminder.name
                    subtitleText = DateUtils.formatDate(reminder.date) + " · " + reminder.time
                    badgeText = when {
                        daysLeft <= 0L -> tr("dziś", "today")
                        daysLeft == 1L -> tr("jutro", "tomorrow")
                        else -> tr("za $daysLeft dni", "in $daysLeft days")
                    }
                }
                is UpcomingHomeReminder.ByOdometer -> {
                    val alert = nextReminder.alert
                    targetEntry = alert.entry
                    isDue = alert.remainingKm <= 0L
                    titleText = alert.serviceName
                    subtitleText = tr(
                        "Cel: ${DateUtils.formatKm(alert.targetOdometer)} · teraz ${DateUtils.formatKm(alert.currentOdometer)}",
                        "Target: ${DateUtils.formatKm(alert.targetOdometer)} · now ${DateUtils.formatKm(alert.currentOdometer)}"
                    )
                    badgeText = if (isDue) {
                        tr("osiągnięto", "due")
                    } else {
                        tr("za ${DateUtils.formatKm(alert.remainingKm)}", "in ${DateUtils.formatKm(alert.remainingKm)}")
                    }
                }
            }
            val containerColor = if (isDue && nextReminder is UpcomingHomeReminder.ByOdometer) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            }
            val contentColor = if (isDue && nextReminder is UpcomingHomeReminder.ByOdometer) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            }
            Card(
                onClick = { onEditReminderEntry(targetEntry) },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = containerColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painterResource(MotoIcons.Notifications),
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                titleText,
                                style = MaterialTheme.typography.labelLarge,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                subtitleText,
                                style = MaterialTheme.typography.bodySmall,
                                color = contentColor.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        color = contentColor.copy(alpha = 0.12f),
                        shape = CircleShape
                    ) {
                        Text(
                            badgeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = contentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun monthLocative(month: Month, english: Boolean): String = if (english) {
    when (month) {
        Month.JANUARY -> "January"
        Month.FEBRUARY -> "February"
        Month.MARCH -> "March"
        Month.APRIL -> "April"
        Month.MAY -> "May"
        Month.JUNE -> "June"
        Month.JULY -> "July"
        Month.AUGUST -> "August"
        Month.SEPTEMBER -> "September"
        Month.OCTOBER -> "October"
        Month.NOVEMBER -> "November"
        Month.DECEMBER -> "December"
    }
} else {
    when (month) {
        Month.JANUARY -> "styczniu"
        Month.FEBRUARY -> "lutym"
        Month.MARCH -> "marcu"
        Month.APRIL -> "kwietniu"
        Month.MAY -> "maju"
        Month.JUNE -> "czerwcu"
        Month.JULY -> "lipcu"
        Month.AUGUST -> "sierpniu"
        Month.SEPTEMBER -> "wrześniu"
        Month.OCTOBER -> "październiku"
        Month.NOVEMBER -> "listopadzie"
        Month.DECEMBER -> "grudniu"
    }
}

private fun sourceLabelFor(entry: Entry, vehicle: Vehicle?): String? {
    val sourceId = entry.refueling?.sourceId ?: return null
    return vehicle?.sources?.firstOrNull { it.id == sourceId }?.kind?.shortLabel
}

private fun sourceUnitFor(entry: Entry, vehicle: Vehicle?): String {
    val sourceId = entry.refueling?.sourceId ?: return "l"
    return vehicle?.sources?.firstOrNull { it.id == sourceId }?.kind?.unit ?: "l"
}
