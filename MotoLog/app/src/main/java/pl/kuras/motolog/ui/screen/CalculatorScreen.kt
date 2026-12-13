package pl.kuras.motolog.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.kuras.motolog.common.DateUtils
import pl.kuras.motolog.data.local.RefuelingPoint
import pl.kuras.motolog.domain.logic.ConsumptionWindow
import pl.kuras.motolog.domain.logic.ConsumptionWindows
import pl.kuras.motolog.domain.logic.RangeEstimator
import pl.kuras.motolog.domain.logic.RangeCalculator
import pl.kuras.motolog.domain.model.Entry
import pl.kuras.motolog.domain.model.FuelKind
import pl.kuras.motolog.ui.AppViewModel
import pl.kuras.motolog.ui.components.GlowSurface
import pl.kuras.motolog.ui.components.LocalWindowWidthClass
import pl.kuras.motolog.ui.components.WindowWidthClass

@Composable
fun CalculatorScreen(vm: AppViewModel, onBack: () -> Unit) {
    val vehicle by vm.activeVehicle.collectAsStateWithLifecycle()
    val entries by vm.entries.collectAsStateWithLifecycle()
    val isExpanded = LocalWindowWidthClass.current == WindowWidthClass.Expanded

    GlowSurface {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isExpanded) 24.dp else 16.dp, vertical = 16.dp)
        ) {
            Text("Kalkulator zasięgu", style = MaterialTheme.typography.headlineMedium)
            Text("Oszacuj zasięg na podstawie ostatniego pełnego tankowania.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))

            if (vehicle == null) {
                Text("Brak pojazdu.")
                return@Column
            }

            var sourceIndex by remember { mutableStateOf(0) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                vehicle!!.sources.forEachIndexed { index, source ->
                    FilterChip(selected = sourceIndex == index, onClick = { sourceIndex = index }, label = { Text(source.kind.label) })
                }
            }
            val source = vehicle!!.sources.getOrNull(sourceIndex)
            if (source == null) {
                Text("Brak źródła zasilania.")
                return@Column
            }

            var window by remember { mutableStateOf(ConsumptionWindow.LAST_THREE) }
            val multiSource = vehicle!!.sources.size > 1
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                ConsumptionWindow.entries.forEachIndexed { index, option ->
                    SegmentedButton(
                        selected = window == option,
                        onClick = { window = option },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = ConsumptionWindow.entries.size),
                        label = { Text(option.label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }
            if (multiSource) {
                Text(
                    "Pojazd ma 2 źródła — referencyjne zużycie jest korygowane o zmianę obserwowanego zużycia w wybranym oknie.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            val stats = remember(entries, source.id, window) {
                ConsumptionWindows.compute(pointsForSource(entries, source.id), window)
            }
            val allStats = remember(entries, source.id) {
                ConsumptionWindows.compute(pointsForSource(entries, source.id), ConsumptionWindow.ALL)
            }
            val lastFull = entries
                .filter { it.refueling?.sourceId == source.id && it.refueling?.full == true && it.odometer != null }
                .maxByOrNull { it.date }
            val maxOdometer = entries.mapNotNull { it.odometer }.maxOrNull() ?: vehicle!!.initialOdometer
            val avg = if (multiSource && stats.average != null && allStats.average != null && allStats.average > 0.0) {
                source.consumption * (stats.average / allStats.average)
            } else {
                stats.average ?: source.consumption
            }
            var odometerText by remember(source.id, maxOdometer) { mutableStateOf(maxOdometer.toString()) }
            var consumptionText by remember(source.id, window, avg) {
                mutableStateOf(String.format(java.util.Locale("pl", "PL"), "%.1f", avg))
            }

            val currentOdometer = DateUtils.parseLong(odometerText)
            val consumption = DateUtils.parseNumber(consumptionText)
            val result = if (lastFull != null && currentOdometer != null && consumption != null) {
                RangeCalculator.compute(source.capacity, consumption, lastFull.odometer ?: 0L, currentOdometer)
            } else null

            val inputsBlock: @Composable () -> Unit = {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Ostatnie pełne tankowanie", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            if (lastFull == null) "Brak danych" else DateUtils.formatDate(lastFull.date) + " · " + DateUtils.formatKm(lastFull.odometer ?: 0),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("Pojemność: " + source.capacity + " " + source.kind.unit, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = odometerText,
                    onValueChange = { odometerText = it },
                    label = { Text("Aktualny przebieg (km)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = consumptionText,
                    onValueChange = { consumptionText = it },
                    label = { Text("Średnie spalanie (" + source.kind.unit + "/100 km)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    when {
                        multiSource -> "Pojazd ma 2 źródła — referencja " +
                            String.format(java.util.Locale("pl", "PL"), "%.1f", avg) + " " + source.kind.unit +
                            "/100 km, skorygowana o wybrane okno historii. Możesz zmienić."
                        stats.average == null -> "Brak pełnych cykli dla tego źródła — wpisz zużycie ręcznie."
                        stats.windowUsed != window -> "Za mało danych dla wybranego okna — użyto całej historii: " + stats.intervalCount + " cykli · " + stats.km + " km"
                        else -> "Na podstawie " + stats.intervalCount + " cykli · " + stats.km + " km" +
                            (stats.from?.let { " · " + DateUtils.formatDate(it) } ?: "") +
                            (stats.to?.let { "–" + DateUtils.formatDate(it) } ?: "")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val resultsBlock: @Composable () -> Unit = {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text("SZACOWANY ZASIĘG", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(
                            if (result == null) "—" else String.format(java.util.Locale("pl", "PL"), "%.0f km", result.rangeKm),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (result != null) {
                            Text(
                                "Zużyte: " + String.format(java.util.Locale("pl", "PL"), "%.1f", result.usedFuel) + " " + source.kind.unit +
                                    " · pozostało: " + String.format(java.util.Locale("pl", "PL"), "%.1f", result.remainingFuel) + " " + source.kind.unit,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        } else {
                            Text(
                                "Uzupełnij przebieg i spalanie (przebieg nie może być mniejszy niż przy ostatnim tankowaniu).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                if (vehicle!!.sources.size > 1) {
                    val summary = remember(entries, vehicle, window) {
                        RangeEstimator.summarize(vehicle!!, entries, window)
                    }
                    Spacer(Modifier.height(12.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(20.dp)) {
                            Text("ZASIĘG RAZEM", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                if (summary.totalKm > 0.0) String.format(java.util.Locale("pl", "PL"), "%.0f km", summary.totalKm) else "—",
                                style = MaterialTheme.typography.headlineLarge
                            )
                            Spacer(Modifier.height(8.dp))
                            summary.perSource.forEach { sourceRange ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        sourceRange.kind.label + " · " + sourceRange.capacity + " " + sourceRange.kind.unit,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        sourceRange.rangeKm?.let { String.format(java.util.Locale("pl", "PL"), "%.0f km", it) } ?: "brak danych",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                            }
                            val electricSource = vehicle!!.sources.firstOrNull { it.kind == FuelKind.ELECTRIC }
                            val petrolSource = vehicle!!.sources.firstOrNull {
                                it.kind == FuelKind.PETROL_95 || it.kind == FuelKind.PETROL_98 || it.kind == FuelKind.DIESEL
                            }
                            if (electricSource != null && petrolSource != null) {
                                val odometers = entries.mapNotNull { it.odometer }
                                val totalKm = if (odometers.isEmpty()) 0L else {
                                    (odometers.maxOrNull()!! - minOf(vehicle!!.initialOdometer, odometers.minOrNull()!!)).coerceAtLeast(0L)
                                }
                                val petrolLiters = entries
                                    .filter { it.refueling?.sourceId == petrolSource.id }
                                    .sumOf { it.refueling?.amount ?: 0.0 }
                                if (totalKm > 0L && petrolLiters > 0.0) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Benzyna w jeździe mieszanej: " + String.format(java.util.Locale("pl", "PL"), "%.1f", petrolLiters / totalKm * 100.0) + " l/100 km",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                summary.perSource.firstOrNull { it.kind == petrolSource.kind }?.average?.let { petrolOnly ->
                                    Text(
                                        "Benzyna bez prądu: " + String.format(java.util.Locale("pl", "PL"), "%.1f", petrolOnly) + " l/100 km",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            summary.alternativeShare?.let { share ->
                                Spacer(Modifier.height(6.dp))
                                val label = when (summary.alternativeKind) {
                                    FuelKind.ELECTRIC -> "prądzie"
                                    FuelKind.LPG -> "LPG"
                                    else -> summary.alternativeKind?.label ?: "alternatywnym źródle"
                                }
                                Text(
                                    "≈ " + (share * 100).toInt() + "% kosztów paliwa na " + label + " w historii",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            val note = when (summary.alternativeKind) {
                                FuelKind.ELECTRIC -> "Bateria zużywa się pierwsza; wynik liczony wg okna \"" + window.label + "\"."
                                FuelKind.LPG -> "LPG zwykle włączane po rozgrzaniu; zasięg łączny = benzyna + LPG (okno: \"" + window.label + "\"). Uwaga: benzyna w historii to często tylko rozruch — sprawdź jej średnie zużycie."
                                else -> "Zasięg łączny = suma źródeł (okno: \"" + window.label + "\")."
                            }
                            Text(
                                note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            if (isExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(Modifier.weight(0.48f)) { inputsBlock() }
                    Column(Modifier.weight(0.52f)) { resultsBlock() }
                }
            } else {
                inputsBlock()
                Spacer(Modifier.height(16.dp))
                resultsBlock()
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun defaultReferenceConsumption(kind: FuelKind): Double = when (kind) {
    FuelKind.ELECTRIC -> 20.0
    FuelKind.LPG -> 11.0
    FuelKind.DIESEL -> 6.0
    FuelKind.PETROL_95, FuelKind.PETROL_98 -> 7.0
}

private fun pointsForSource(entries: List<Entry>, sourceId: Long): List<RefuelingPoint> {
    val points = mutableListOf<RefuelingPoint>()
    entries.sortedBy { it.date }.forEach { entry ->
        val ref = entry.refueling ?: return@forEach
        if (ref.sourceId != sourceId) return@forEach
        val odometer = entry.odometer ?: return@forEach
        points.add(RefuelingPoint(entry.id, entry.date, odometer, ref.amount, ref.full, ref.skippedPrevious))
    }
    return points
}
