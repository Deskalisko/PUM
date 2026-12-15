package pl.kuras.motolog.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.data.local.RefuelingPoint
import pl.kuras.motolog.domain.logic.ConsumptionCalculator
import pl.kuras.motolog.domain.logic.FuelLevelEstimator
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.Vehicle
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.EntryRow
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.VehiclePill
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.VehicleSelector
import pl.kuras.motolog.ui.components.WindowWidthClass
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons
import java.time.LocalDate
import java.time.Month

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
    var showVehicles by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val isExpanded = LocalWindowWidthClass.current == WindowWidthClass.Expanded

    GlowSurface {
        if (isExpanded && vehicle != null) {
            val v = vehicle!!
            val isEn = LocalAppLanguage.current == AppLanguage.EN
            val sourceSummary = v.sources.joinToString(" + ") { it.kind.label(isEn) }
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
                        RangeCard(v, entries, sourceSummary, onOpenCalculator)
                    }
                    item {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(tr("Podsumowanie", "Summary"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            TextButton(onClick = onOpenAnalytics) { Text(tr("Analizy", "Analytics")) }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                HomeTile(tr("WYDATKI W ", "SPEND IN ") + monthName, DateUtils.formatMoney(monthCost), modifier = Modifier.weight(1f))
                                HomeTile(tr("AKTUALNY PRZEBIEG", "CURRENT ODOMETER"), DateUtils.formatKm(maxOdometer), modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                HomeTile(tr("ŹRÓDŁA ZASILANIA", "POWER SOURCES"), sourceSummary, accent = true, modifier = Modifier.weight(1f))
                                HomeTile(tr("LICZBA WPISÓW", "ENTRIES"), entries.size.toString(), modifier = Modifier.weight(1f))
                            }
                        }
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
                            TextButton(onClick = onOpenHistory) { Text(tr("Pokaż wszystkie", "Show all")) }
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
                                sourceLabel = sourceLabelFor(entry, vehicle, isEn),
                                onClick = { onEditEntry(entry) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        } else {
        val isEn = LocalAppLanguage.current == AppLanguage.EN
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (vehicle == null) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                        Column(Modifier.padding(20.dp)) {
                            Text(tr("Brak pojazdów", "No vehicles"), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(tr("Dodaj pierwszy pojazd, aby zacząć.", "Add your first vehicle to get started."), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            TextButton(onClick = onAddVehicle) { Icon(painterResource(MotoIcons.Add), contentDescription = null); Text(tr("Dodaj pojazd", "Add vehicle")) }
                            TextButton(onClick = onOpenTutorial) { Text(tr("Zobacz instruktora", "Open guide")) }
                        }
                    }
                }
            } else {
                val v = vehicle!!
                val sourceSummary = v.sources.joinToString(" + ") { it.kind.label(isEn) }

                item {
                    AnimatedVisibility(entered, enter = fadeIn(tween(320)) + slideInVertically(tween(320)) { it / 8 }) {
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
                    AnimatedVisibility(entered, enter = fadeIn(tween(360, delayMillis = 60)) + slideInVertically(tween(360, delayMillis = 60)) { it / 8 }) {
                        RangeCard(v, entries, sourceSummary, onOpenCalculator)
                    }
                }
                item {
                    AnimatedVisibility(entered, enter = fadeIn(tween(320, delayMillis = 120)) + slideInVertically(tween(320, delayMillis = 120)) { it / 8 }) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(tr("Podsumowanie", "Summary"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            TextButton(onClick = onOpenAnalytics) { Text(tr("Analizy", "Analytics")) }
                        }
                    }
                }
                item {
                    val currentMonth = DateUtils.currentMonthKey()
                    val monthCost = entries.filter { DateUtils.monthKey(it.date) == currentMonth }.sumOf { it.cost }
                    val maxOdometer = entries.mapNotNull { it.odometer }.maxOrNull() ?: v.initialOdometer
                    val monthName = monthLocative(LocalDate.now().month, isEn).uppercase()
                    AnimatedVisibility(entered, enter = fadeIn(tween(340, delayMillis = 160)) + slideInVertically(tween(340, delayMillis = 160)) { it / 8 }) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                HomeTile(tr("WYDATKI W ", "SPEND IN ") + monthName, DateUtils.formatMoney(monthCost), modifier = Modifier.weight(1f))
                                HomeTile(tr("AKTUALNY PRZEBIEG", "CURRENT ODOMETER"), DateUtils.formatKm(maxOdometer), modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                HomeTile(tr("ŹRÓDŁA ZASILANIA", "POWER SOURCES"), sourceSummary, accent = true, modifier = Modifier.weight(1f))
                                HomeTile(tr("LICZBA WPISÓW", "ENTRIES"), entries.size.toString(), modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                item {
                    AnimatedVisibility(entered, enter = fadeIn(tween(320, delayMillis = 200)) + slideInVertically(tween(320, delayMillis = 200)) { it / 8 }) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(tr("Ostatnie wpisy", "Recent entries"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            TextButton(onClick = onOpenHistory) { Text(tr("Pokaż wszystkie", "Show all")) }
                        }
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
                    items(entries.take(3), key = { it.id }) { entry ->
                        EntryRow(
                            entry = entry,
                            sourceLabel = sourceLabelFor(entry, vehicle, isEn),
                            onClick = { onEditEntry(entry) },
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
                val isEn = LocalAppLanguage.current == AppLanguage.EN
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
private fun RangeCard(
    vehicle: Vehicle,
    entries: List<Entry>,
    sourceSummary: String,
    onOpenCalculator: () -> Unit
) {
    val todayEpoch = LocalDate.now().toEpochDay()
    
    
    val estimate = remember(vehicle.id, entries, todayEpoch) {
        FuelLevelEstimator.estimate(vehicle, entries, todayEpoch)
    }
    val range = estimate.totalRangeKm
    val hasRange = estimate.perSource.isNotEmpty()
    val animatedRange by animateIntAsState(range.toInt(), tween(900, easing = FastOutSlowInEasing), label = "range")
    val gauge = estimate.gauge
    val animatedGauge by animateFloatAsState(gauge, tween(900, easing = FastOutSlowInEasing), label = "gauge")
    val lastEntryDate = entries.maxByOrNull { it.date }?.date

    val heroInk = MaterialTheme.colorScheme.onPrimary
    val heroMuted = heroInk.copy(alpha = 0.72f)
    Card(colors = CardDefaults.cardColors(containerColor = Color.Transparent), shape = MaterialTheme.shapes.large) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.onPrimaryContainer, MaterialTheme.colorScheme.primary)))
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("PRZEWIDYWANY ZASIĘG", "ESTIMATED RANGE"), style = MaterialTheme.typography.labelSmall, color = heroMuted)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(if (hasRange) animatedRange.toString() else "—", style = MaterialTheme.typography.displaySmall, color = heroInk)
                            Text(" km", style = MaterialTheme.typography.titleMedium, color = heroInk)
                        }
                    }
                    Button(
                        onClick = onOpenCalculator,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = heroInk.copy(alpha = 0.15f), contentColor = heroInk),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(tr("Sprawdź teraz", "Check now"), style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { animatedGauge.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = heroInk,
                    trackColor = heroInk.copy(alpha = 0.18f),
                    strokeCap = StrokeCap.Round,
                    drawStopIndicator = {}
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        tr("Ostatnio: ", "Last: ") + (lastEntryDate?.let { DateUtils.formatDate(it) } ?: tr("brak wpisów", "no entries")),
                        style = MaterialTheme.typography.labelSmall,
                        color = heroMuted
                    )
                    Text(sourceSummary, style = MaterialTheme.typography.labelSmall, color = heroMuted)
                }
            }
        }
    }
}

@Composable
private fun HomeTile(label: String, value: String, accent: Boolean = false, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (accent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (accent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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

private fun sourceLabelFor(entry: Entry, vehicle: Vehicle?, english: Boolean): String? {
    val sourceId = entry.refueling?.sourceId ?: return null
    return vehicle?.sources?.firstOrNull { it.id == sourceId }?.kind?.label(english)
}
